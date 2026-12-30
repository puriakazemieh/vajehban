package com.kazemieh.vajehban.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

enum class OnboardingStep { WELCOME, LOGIN, SIGNUP }

data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val name: String = "",
    val email: String = "",
) {
    val canSubmitSignup: Boolean get() = name.isNotBlank() && email.isNotBlank()
    val canSubmitLogin: Boolean get() = email.isNotBlank()
}

sealed interface OnboardingIntent {
    data class GoTo(val step: OnboardingStep) : OnboardingIntent
    data class NameChanged(val value: String) : OnboardingIntent
    data class EmailChanged(val value: String) : OnboardingIntent
    data object SubmitAuth : OnboardingIntent
    data object ContinueAsGuest : OnboardingIntent
    data object Close : OnboardingIntent
}

sealed interface OnboardingEffect {
    data class ShowToast(val message: String) : OnboardingEffect
    data object Done : OnboardingEffect
}

class OnboardingViewModel(
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _effect = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.GoTo -> _state.update { it.copy(step = intent.step) }
            is OnboardingIntent.NameChanged -> _state.update { it.copy(name = intent.value) }
            is OnboardingIntent.EmailChanged -> _state.update { it.copy(email = intent.value) }
            OnboardingIntent.SubmitAuth -> {
                val s = _state.value
                val finalName = s.name.trim().ifBlank { s.email.substringBefore("@").ifBlank { "زبان‌آموز" } }
                val finalEmail = s.email.trim()
                preferences.update { it.copy(userName = finalName, userEmail = finalEmail, onboardingCompleted = true) }
                viewModelScope.launch {
                    _effect.send(OnboardingEffect.ShowToast("خوش آمدی $finalName! 👋"))
                    _effect.send(OnboardingEffect.Done)
                }
            }
            OnboardingIntent.ContinueAsGuest -> {
                preferences.update { it.copy(onboardingCompleted = true) }
                viewModelScope.launch {
                    _effect.send(OnboardingEffect.ShowToast("حالت مهمان آفلاین فعال شد"))
                    _effect.send(OnboardingEffect.Done)
                }
            }
            OnboardingIntent.Close -> viewModelScope.launch { _effect.send(OnboardingEffect.Done) }
        }
    }
}

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is OnboardingEffect.ShowToast -> onShowToast(eff.message)
                OnboardingEffect.Done -> onFinished()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when (state.step) {
            OnboardingStep.WELCOME -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(stringResource(Res.string.app_name), color = colors.brand, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(20.dp))
                    SceneImage(Res.drawable.vb_scene_06, 276.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.app_tagline),
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 23.sp,
                    )
                    Spacer(Modifier.height(28.dp))
                    VajehbanPrimaryButton(
                        text = stringResource(Res.string.welcome_register),
                        onClick = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.SIGNUP)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    VajehbanSecondaryButton(
                        text = stringResource(Res.string.guest_start),
                        onClick = { viewModel.onIntent(OnboardingIntent.ContinueAsGuest) },
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(Res.string.welcome_login),
                        color = colors.brand,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.LOGIN)) },
                    )
                }
            }

            OnboardingStep.LOGIN, OnboardingStep.SIGNUP -> {
                Column(Modifier.fillMaxSize()) {
                    OverlayTopBar(
                        stringResource(Res.string.profile_local_title),
                        onClose = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.WELCOME)) },
                        closeIcon = "›",
                    )
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SceneImage(Res.drawable.vb_scene_01, 174.dp)
                        Text(stringResource(Res.string.auth_local), color = colors.muted)
                        VajehbanTextField(state.name, { viewModel.onIntent(OnboardingIntent.NameChanged(it)) }, stringResource(Res.string.profile_name))
                        VajehbanTextField(
                            state.email, { viewModel.onIntent(OnboardingIntent.EmailChanged(it)) },
                            stringResource(Res.string.profile_email),
                            inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                        )
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.profile_local),
                            onClick = { viewModel.onIntent(OnboardingIntent.SubmitAuth) },
                            enabled = if (state.step == OnboardingStep.LOGIN) state.canSubmitLogin else state.canSubmitSignup,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

val onboardingPresentationModule = module {
    viewModel { OnboardingViewModel(get()) }
}
