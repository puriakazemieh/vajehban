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
    val password: String = "",
) {
    val canSubmitSignup: Boolean get() = name.isNotBlank() && email.isNotBlank()
    val canSubmitLogin: Boolean get() = email.isNotBlank() && password.length >= 4
}

sealed interface OnboardingIntent {
    data class GoTo(val step: OnboardingStep) : OnboardingIntent
    data class NameChanged(val value: String) : OnboardingIntent
    data class EmailChanged(val value: String) : OnboardingIntent
    data class PasswordChanged(val value: String) : OnboardingIntent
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
            is OnboardingIntent.PasswordChanged -> _state.update { it.copy(password = intent.value) }
            OnboardingIntent.SubmitAuth -> {
                val s = _state.value
                val finalName = s.name.trim().ifBlank { s.email.substringBefore("@").ifBlank { "علی" } }
                val finalEmail = s.email.trim().ifBlank { "user@vajehban.ir" }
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
                    modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp)).background(colors.brand),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("و", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("واژه‌بان", color = colors.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "آلمانی یاد بگیر با واژگان، دستور زبان، متن، شنیدن، هوش مصنوعی — به‌همراه جعبه لایتنر و دیکشنری آفلاین کامل",
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 23.sp,
                    )
                    Spacer(Modifier.height(28.dp))
                    VajehbanPrimaryButton(
                        text = "ساخت حساب کاربری (رایگان)",
                        onClick = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.SIGNUP)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    VajehbanSecondaryButton(
                        text = "ادامه بدون ثبت‌نام (آفلاین)",
                        onClick = { viewModel.onIntent(OnboardingIntent.ContinueAsGuest) },
                        height = 48.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "قبلاً حساب داری؟ وارد شو",
                        color = colors.brand,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.LOGIN)) },
                    )
                }
            }

            OnboardingStep.LOGIN -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar("ورود به حساب", onClose = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.WELCOME)) }, closeIcon = "→")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("خوش برگشتی 👋", color = colors.textSecondary, fontSize = 14.sp)
                        VajehbanTextField(state.email, { viewModel.onIntent(OnboardingIntent.EmailChanged(it)) }, "ایمیل یا شماره موبایل")
                        VajehbanTextField(state.password, { viewModel.onIntent(OnboardingIntent.PasswordChanged(it)) }, "رمز عبور")
                        Spacer(Modifier.height(6.dp))
                        VajehbanPrimaryButton(
                            text = "ورود",
                            onClick = { viewModel.onIntent(OnboardingIntent.SubmitAuth) },
                            enabled = state.canSubmitLogin,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        SocialLoginButton("ورود با گوگل") { viewModel.onIntent(OnboardingIntent.SubmitAuth) }
                        SocialLoginButton("ورود با اپل") { viewModel.onIntent(OnboardingIntent.SubmitAuth) }
                    }
                }
            }

            OnboardingStep.SIGNUP -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    OverlayTopBar("ساخت حساب", onClose = { viewModel.onIntent(OnboardingIntent.GoTo(OnboardingStep.WELCOME)) }, closeIcon = "→")
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("یادگیری آلمانی رو رایگان شروع کن", color = colors.textSecondary, fontSize = 14.sp)
                        VajehbanTextField(state.name, { viewModel.onIntent(OnboardingIntent.NameChanged(it)) }, "نام (مثلاً علی)")
                        VajehbanTextField(state.email, { viewModel.onIntent(OnboardingIntent.EmailChanged(it)) }, "ایمیل (you@example.com)")
                        VajehbanTextField(state.password, { viewModel.onIntent(OnboardingIntent.PasswordChanged(it)) }, "رمز عبور (حداقل ۶ کاراکتر)")
                        Spacer(Modifier.height(6.dp))
                        VajehbanPrimaryButton(
                            text = "ادامه",
                            onClick = { viewModel.onIntent(OnboardingIntent.SubmitAuth) },
                            enabled = state.canSubmitSignup,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLoginButton(label: String, onClick: () -> Unit) {
    val colors = VajehbanTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

val onboardingPresentationModule = module {
    viewModel { OnboardingViewModel(get()) }
}
