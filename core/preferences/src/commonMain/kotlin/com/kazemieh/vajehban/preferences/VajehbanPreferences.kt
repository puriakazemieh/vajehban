package com.kazemieh.vajehban.preferences

import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.dsl.module

data class UserSettingsSnapshot(
    val userName: String = "علی",
    val userEmail: String = "ali@example.com",
    val userLevel: String = "A2",
    val dailyGoal: Int = 50,
    val srsAlgorithm: SrsAlgorithm = SrsAlgorithm.LEITNER_5_BOX,
    val darkTheme: Boolean = false,
    val fontScale: Float = 1.0f,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val heartsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = true,
    val isProSubscriber: Boolean = false,
)

class VajehbanPreferences(
    private val settings: Settings = Settings(),
) {
    private val _snapshot = MutableStateFlow(readSnapshot())
    val snapshot: StateFlow<UserSettingsSnapshot> = _snapshot.asStateFlow()

    private fun readSnapshot() = UserSettingsSnapshot(
        userName = settings.getString("user_name", "علی"),
        userEmail = settings.getString("user_email", "ali@example.com"),
        userLevel = settings.getString("user_level", "A2"),
        dailyGoal = settings.getInt("daily_goal", 50),
        srsAlgorithm = runCatching {
            SrsAlgorithm.valueOf(settings.getString("srs_algorithm", SrsAlgorithm.LEITNER_5_BOX.name))
        }.getOrDefault(SrsAlgorithm.LEITNER_5_BOX),
        darkTheme = settings.getBoolean("dark_theme", false),
        fontScale = settings.getFloat("font_scale", 1.0f),
        soundEnabled = settings.getBoolean("sound_enabled", true),
        notificationsEnabled = settings.getBoolean("notif_enabled", true),
        heartsEnabled = settings.getBoolean("hearts_enabled", true),
        onboardingCompleted = settings.getBoolean("onboarding_done", true),
        isProSubscriber = settings.getBoolean("pro_subscriber", false),
    )

    fun update(transform: (UserSettingsSnapshot) -> UserSettingsSnapshot) {
        val next = transform(_snapshot.value)
        settings.putString("user_name", next.userName)
        settings.putString("user_email", next.userEmail)
        settings.putString("user_level", next.userLevel)
        settings.putInt("daily_goal", next.dailyGoal)
        settings.putString("srs_algorithm", next.srsAlgorithm.name)
        settings.putBoolean("dark_theme", next.darkTheme)
        settings.putFloat("font_scale", next.fontScale)
        settings.putBoolean("sound_enabled", next.soundEnabled)
        settings.putBoolean("notif_enabled", next.notificationsEnabled)
        settings.putBoolean("hearts_enabled", next.heartsEnabled)
        settings.putBoolean("onboarding_done", next.onboardingCompleted)
        settings.putBoolean("pro_subscriber", next.isProSubscriber)
        _snapshot.value = next
    }
}

val preferencesModule = module {
    single { VajehbanPreferences() }
}
