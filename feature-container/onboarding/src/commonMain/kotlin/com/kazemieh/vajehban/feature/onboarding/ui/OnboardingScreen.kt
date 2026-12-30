package com.kazemieh.vajehban.feature.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.imePadding
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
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

enum class OnboardingStep { WELCOME, LOGIN, SIGNUP, RECOVERY }

data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val name: String = "",
    val email: String = "",
) {
    val canSubmitSignup: Boolean get() = name.isNotBlank() && canSubmitLogin
    val canSubmitLogin: Boolean get() {
        val value = email.trim()
        if (value.count { it == '@' } != 1 || value.any { it.isWhitespace() || it.isISOControl() }) return false
        val local = value.substringBefore('@')
        val host = value.substringAfter('@')
        return local.isNotEmpty() && !local.startsWith('.') && !local.endsWith('.') &&
            ".." !in local && host.split('.').all { label ->
                label.isNotEmpty() && !label.startsWith('-') && !label.endsWith('-') &&
                    label.all { it.isLetterOrDigit() || it == '-' }
            }
    }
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
                if (s.step == OnboardingStep.WELCOME || s.step == OnboardingStep.RECOVERY || !s.canSubmitLogin ||
                    (s.step == OnboardingStep.SIGNUP && !s.canSubmitSignup)) return
                val finalEmail = s.email.trim()
                val finalName = if (s.step == OnboardingStep.SIGNUP) s.name.trim()
                    else preferences.snapshot.value.userName.takeIf {
                        it.isNotBlank() && preferences.snapshot.value.userEmail.equals(finalEmail, true)
                    } ?: finalEmail.substringBefore("@")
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
    initialStep: OnboardingStep = OnboardingStep.WELCOME,
    onShowToast: (String) -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors

    LaunchedEffect(initialStep) { viewModel.onIntent(OnboardingIntent.GoTo(initialStep)) }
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
                    Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                        val illustrationHeight = (maxHeight - 230.dp * scale).coerceIn(128.dp, 288.dp)
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(stringResource(Res.string.app_name), color = colors.brand, fontSize = 36.sp, lineHeight = 50.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(20.dp))
                            SceneImage(Res.drawable.vb_scene_06, illustrationHeight)
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(Res.string.o55_title), color = colors.ink, fontSize = 21.sp, lineHeight = 31.sp,
                                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(Res.string.o55_intro),
                                color = colors.textSecondary,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 25.sp,
                            )
                        }
                    }
                    VajehbanPrimaryButton(
                        text = stringResource(Res.string.welcome_register),
                        onClick = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.SIGNUP)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    VajehbanSecondaryButton(
                        text = stringResource(Res.string.welcome_login),
                        onClick = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.LOGIN)) },
                        height = 54.dp, modifier = Modifier.fillMaxWidth())
                    androidx.compose.material3.TextButton({ viewModel.onIntent(OnboardingIntent.ContinueAsGuest) }) {
                        Text(stringResource(Res.string.guest_start), color = colors.muted)
                    }
                }
            }

            OnboardingStep.RECOVERY -> {
                val back = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.LOGIN)) }
                Column(Modifier.fillMaxSize()) {
                    DetailHeading(stringResource(Res.string.z129_recovery), back)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SceneImage(Res.drawable.vb_scene_01, 176.dp)
                        Text(stringResource(Res.string.z129_lost), color = colors.ink, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.z129_recovery_note), color = colors.muted)
                    }
                    VajehbanPrimaryButton(stringResource(Res.string.z129_return), back, Modifier.fillMaxWidth().padding(18.dp))
                }
            }
            OnboardingStep.LOGIN, OnboardingStep.SIGNUP -> {
                val signup = state.step == OnboardingStep.SIGNUP
                Column(Modifier.fillMaxSize().imePadding()) {
                    DetailHeading(stringResource(if (signup) Res.string.o55_signup else Res.string.o55_login),
                        { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.WELCOME)) })
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SceneImage(Res.drawable.vb_scene_01, 175.dp)
                        if (signup) {
                            Text(stringResource(Res.string.profile_name), color = colors.ink, fontWeight = FontWeight.Bold)
                            VajehbanTextField(state.name, { viewModel.onIntent(OnboardingIntent.NameChanged(it)) },
                                stringResource(Res.string.profile_name), fieldIcon = VajehbanIcons.Profile)
                        }
                        Text(stringResource(Res.string.profile_email), color = colors.ink, fontWeight = FontWeight.Bold)
                        VajehbanTextField(state.email, { viewModel.onIntent(OnboardingIntent.EmailChanged(it)) },
                            stringResource(Res.string.profile_email), fieldIcon = VajehbanIcons.Mail, inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
                        if (state.email.isNotBlank() && !state.canSubmitLogin) {
                            Text(stringResource(Res.string.o55_invalid), color = colors.error)
                        }
                        Text(stringResource(Res.string.auth_local), color = colors.muted)
                        if (!signup) VajehbanSecondaryButton(stringResource(Res.string.z129_recovery),
                            { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.RECOVERY)) }, Modifier.fillMaxWidth())
                    }
                    VajehbanPrimaryButton(stringResource(Res.string.profile_local),
                        { viewModel.onIntent(OnboardingIntent.SubmitAuth) }, Modifier.fillMaxWidth().padding(18.dp),
                        enabled = if (signup) state.canSubmitSignup else state.canSubmitLogin)
                }
            }
        }
    }
}

val onboardingPresentationModule = module {
    viewModel { OnboardingViewModel(get()) }
}
