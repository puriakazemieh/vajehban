package com.kazemieh.vajehban.feature.settings.ui

import com.kazemieh.vajehban.domain.usecase.exportWordCsv
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.generated.resources.Res
import com.kazemieh.vajehban.designsystem.generated.resources.settings_sync_requires_session
import com.kazemieh.vajehban.domain.repository.WordRepository
import com.kazemieh.vajehban.network.SyncSnapshotRequest
import com.kazemieh.vajehban.network.VajehbanApiClient
import com.kazemieh.vajehban.preferences.ThemeMode
import com.kazemieh.vajehban.preferences.UserSettingsSnapshot
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

data class SettingsState(
    val settings: UserSettingsSnapshot = UserSettingsSnapshot(),
    val preview: ThemeMode = settings.themeMode,
    val night: com.kazemieh.vajehban.preferences.NightSchedule = settings.night,
    val solarNight: Boolean = false,
    val latitude: String = "",
    val longitude: String = "",
    val goal: Int = settings.dailyGoal,
    val customGoal: String? = null,
    val scale: Float = settings.fontScale,
    val highContrast: Boolean = settings.highContrast,
    val reducedMotion: Boolean = settings.reducedMotion,
    val videoTranslation: Boolean = settings.videoTranslation,
    val speakPlacementOptions: Boolean = settings.speakPlacementOptions,
    val nameDraft: String = settings.userName,
    val alarm: Boolean = settings.notificationsEnabled && settings.reminderConfigured,
    val remindLessons: Boolean = settings.remindLessons,
    val remindStreak: Boolean = settings.remindStreak,
    val minute: Int = settings.reminderMinute,
    val days: Int = settings.reminderDays,
    val noteCount: Int? = null,
    val coins: Int? = null,
    val streak: Int? = null,
    val wordCount: Int? = null,
    val consent: Boolean = false,
    val exporting: Boolean = false,
    val exportFailed: Boolean = false,
    val syncing: Boolean = false,
    val lastSyncStatus: String? = null,
    val lastOtaVersion: String? = null,
)

sealed interface SettingsIntent {
    data class UpdateName(val name: String) : SettingsIntent
    data class SetDailyGoal(val goal: Int) : SettingsIntent
    data class CustomGoal(val input: String) : SettingsIntent
    data object ResetGoalDraft : SettingsIntent
    data class SetSrsAlgorithm(val algo: SrsAlgorithm) : SettingsIntent
    data object ResetAppearanceDraft : SettingsIntent
    data object OpenAppearance : SettingsIntent
    data object OpenAccessibility : SettingsIntent
    data object OpenDailyGoal : SettingsIntent
    data object SaveGoal : SettingsIntent
    data object SaveAccessibility : SettingsIntent
    data object ToggleVideoTranslation : SettingsIntent
    data object TogglePlacementSpeech : SettingsIntent
    data object ResetAccessDraft : SettingsIntent
    data object ToggleMotion : SettingsIntent
    data object ToggleContrast : SettingsIntent
    data class Preview(val mode: ThemeMode) : SettingsIntent
    data object ToggleNight : SettingsIntent
    data object ToggleSolarNight : SettingsIntent
    data class SetCoordinate(val latitude: Boolean, val value: String) : SettingsIntent
    data class ShiftNight(val start: Boolean, val minutes: Int) : SettingsIntent
    data object SaveAppearance : SettingsIntent
    data class SetFontScale(val scale: Float) : SettingsIntent
    data object ToggleSound : SettingsIntent
    data object ToggleNotifications : SettingsIntent
    data object ToggleLessonReminder : SettingsIntent
    data object ToggleStreakReminder : SettingsIntent
    data object ToggleHearts : SettingsIntent
    data object ExportBackupJson : SettingsIntent
    data object ExportCsv : SettingsIntent
    data object ExportAnkiTsv : SettingsIntent
    data object SyncNow : SettingsIntent
    data object CheckOtaUpdates : SettingsIntent
    data class OpenSection(val key: String) : SettingsIntent
    data class SaveScrollPosition(val section: String?, val position: Int) : SettingsIntent
    data object SaveName : SettingsIntent
    data object SaveAlarm : SettingsIntent
    data object EnterSection : SettingsIntent
    data object Consent : SettingsIntent
    data object Permissions : SettingsIntent
    data object Stats : SettingsIntent
    data class ToggleDay(val index: Int) : SettingsIntent
    data class AdjustTime(val delta: Int) : SettingsIntent
    data object OpenOnboarding : SettingsIntent
    data object Close : SettingsIntent
}

sealed interface SettingsEffect {
    data class ShowToast(val message: String) : SettingsEffect
    data object NavigateToOnboarding : SettingsEffect
    data object NavigateToAppearance : SettingsEffect
    data object NavigateToAccessibility : SettingsEffect
    data object NavigateToGoal : SettingsEffect
    data object NavigateBack : SettingsEffect
    data object Permissions : SettingsEffect
    data object Stats : SettingsEffect
    data class Section(val key: String) : SettingsEffect
    data class Schedule(val active: Boolean, val minute: Int, val days: Int) : SettingsEffect
    data class Export(val name: String, val body: String) : SettingsEffect
}

class SettingsViewModel(
    private val preferences: VajehbanPreferences,
    private val wordRepository: WordRepository,
    private val apiClient: VajehbanApiClient,
    private val noteRepository: com.kazemieh.vajehban.domain.repository.NoteRepository,
    private val stats: com.kazemieh.vajehban.domain.repository.StatsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState(settings = preferences.snapshot.value))
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _effect = Channel<SettingsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            noteRepository.observeNotes().collect { notes ->
                _state.update { it.copy(noteCount = notes.count { note -> note.deletedAt == null && "vajehban:reader:v2" !in note.tags }) }
            }
        }
        viewModelScope.launch {
            stats.observeGamification().collect { profile -> _state.update { it.copy(coins = profile.coins) } }
        }
        viewModelScope.launch {
            stats.observeStreak().collect { streak -> _state.update { it.copy(streak = streak.current) } }
        }
        viewModelScope.launch {
            wordRepository.observeActiveWords().collect { words -> _state.update { it.copy(wordCount = words.size) } }
        }
        viewModelScope.launch {
            preferences.snapshot.collect { snap ->
                _state.update { it.copy(settings = snap) }
            }
        }
    }

    fun scrollPosition(section: String?): Int = preferences.settingsScrollPosition(section)

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.UpdateName -> _state.update { it.copy(nameDraft = intent.name.take(64)) }
            SettingsIntent.SaveName -> {
                val name = state.value.nameDraft.trim()
                if (name.isNotEmpty()) {
                    preferences.update { it.copy(userName = name) }
                    _effect.trySend(SettingsEffect.NavigateBack)
                }
            }
            SettingsIntent.Permissions -> _effect.trySend(SettingsEffect.Permissions)
            SettingsIntent.Stats -> _effect.trySend(SettingsEffect.Stats)
            is SettingsIntent.OpenSection -> _effect.trySend(SettingsEffect.Section(intent.key))
            is SettingsIntent.SaveScrollPosition -> preferences.saveSettingsScrollPosition(intent.section, intent.position)
            SettingsIntent.EnterSection -> {
                val saved = preferences.snapshot.value
                _state.update { it.copy(
                    nameDraft = saved.userName, alarm = saved.notificationsEnabled && saved.reminderConfigured,
                    minute = saved.reminderMinute, days = saved.reminderDays, consent = false, exportFailed = false,
                    remindLessons = saved.remindLessons, remindStreak = saved.remindStreak,
                ) }
            }
            is SettingsIntent.AdjustTime -> _state.update { it.copy(minute = (it.minute + intent.delta).mod(1440)) }
            is SettingsIntent.ToggleDay -> if (intent.index in 0..6) {
                _state.update { it.copy(days = it.days xor (1 shl intent.index)) }
            }
            SettingsIntent.ToggleLessonReminder -> _state.update { it.copy(remindLessons = !it.remindLessons) }
            SettingsIntent.ToggleStreakReminder -> _state.update { it.copy(remindStreak = !it.remindStreak) }
            SettingsIntent.SaveAlarm -> {
                val draft = state.value
                if (draft.days == 0 && draft.alarm) return
                val days = draft.days.takeIf { it != 0 } ?: draft.settings.reminderDays
                preferences.update { it.copy(
                    notificationsEnabled = draft.alarm, reminderMinute = draft.minute,
                    reminderDays = days, reminderConfigured = true,
                    remindLessons = draft.remindLessons, remindStreak = draft.remindStreak,
                ) }
                _effect.trySend(SettingsEffect.Schedule(draft.alarm, draft.minute, days))
                _effect.trySend(SettingsEffect.NavigateBack)
            }
            SettingsIntent.Consent -> _state.update { it.copy(consent = !it.consent) }
            is SettingsIntent.SetDailyGoal -> if (intent.goal > 0) _state.update { it.copy(goal = intent.goal, customGoal = null) }
            is SettingsIntent.CustomGoal -> _state.update {
                it.copy(customGoal = intent.input, goal = intent.input.trim().toIntOrNull()?.takeIf { n -> n > 0 } ?: 0)
            }
            SettingsIntent.ResetGoalDraft -> _state.update { it.copy(goal = preferences.snapshot.value.dailyGoal, customGoal = null) }
            SettingsIntent.OpenDailyGoal -> {
                _state.update { it.copy(goal = preferences.snapshot.value.dailyGoal, customGoal = null) }
                _effect.trySend(SettingsEffect.NavigateToGoal)
            }
            SettingsIntent.OpenAccessibility, SettingsIntent.ResetAccessDraft -> {
                val prefs = preferences.snapshot.value
                _state.update { it.copy(scale = prefs.fontScale, highContrast = prefs.highContrast, reducedMotion = prefs.reducedMotion, videoTranslation = prefs.videoTranslation,
                    speakPlacementOptions = prefs.speakPlacementOptions) }
                if (intent == SettingsIntent.OpenAccessibility) _effect.trySend(SettingsEffect.NavigateToAccessibility)
            }
            SettingsIntent.TogglePlacementSpeech -> _state.update { it.copy(speakPlacementOptions = !it.speakPlacementOptions) }
            SettingsIntent.ToggleVideoTranslation -> _state.update { it.copy(videoTranslation = !it.videoTranslation) }
            SettingsIntent.ToggleMotion -> _state.update { it.copy(reducedMotion = !it.reducedMotion) }
            SettingsIntent.ToggleContrast -> _state.update { it.copy(highContrast = !it.highContrast) }
            SettingsIntent.SaveGoal -> {
                val target = state.value.goal
                if (target <= 0) return
                preferences.update { it.copy(dailyGoal = target) }
                _effect.trySend(SettingsEffect.NavigateBack)
            }
            SettingsIntent.SaveAccessibility -> {
                val draft = _state.value
                preferences.update {
                    it.copy(fontScale = draft.scale, highContrast = draft.highContrast, reducedMotion = draft.reducedMotion, videoTranslation = draft.videoTranslation,
                        speakPlacementOptions = draft.speakPlacementOptions)
                }
                _effect.trySend(SettingsEffect.NavigateBack)
            }
            is SettingsIntent.SetSrsAlgorithm -> preferences.update { it.copy(srsAlgorithm = intent.algo) }
            SettingsIntent.ResetAppearanceDraft, SettingsIntent.OpenAppearance -> {
                val saved = preferences.snapshot.value
                val coordinates = saved.night.solarCoordinates
                _state.update {
                    it.copy(preview = saved.themeMode, night = saved.night, solarNight = coordinates != null,
                        latitude = coordinates?.latitude?.toString().orEmpty(), longitude = coordinates?.longitude?.toString().orEmpty())
                }
                if (intent == SettingsIntent.OpenAppearance) _effect.trySend(SettingsEffect.NavigateToAppearance)
            }
            is SettingsIntent.Preview -> _state.update { it.copy(preview = intent.mode, night = it.night.copy(enabled = false)) }
            SettingsIntent.ToggleNight -> _state.update { it.copy(night = it.night.copy(enabled = !it.night.enabled)) }
            SettingsIntent.ToggleSolarNight -> _state.update { state ->
                state.copy(solarNight = !state.solarNight, night = state.night.copy(
                    solarCoordinates = if (state.solarNight) null else parseCoordinates(state.latitude, state.longitude)))
            }
            is SettingsIntent.SetCoordinate -> _state.update { state ->
                val draft = if (intent.latitude) state.copy(latitude = intent.value.take(16))
                    else state.copy(longitude = intent.value.take(16))
                draft.copy(night = draft.night.copy(solarCoordinates = parseCoordinates(draft.latitude, draft.longitude)))
            }
            is SettingsIntent.ShiftNight -> _state.update { state ->
                val n = state.night
                val changed = if (intent.start) n.copy(start = (n.start + intent.minutes).mod(1440))
                    else n.copy(end = (n.end + intent.minutes).mod(1440))
                if (changed.valid) state.copy(night = changed) else state
            }
            SettingsIntent.SaveAppearance -> {
                val draft = _state.value
                if (draft.night.enabled && draft.solarNight && draft.night.solarCoordinates == null) return
                preferences.update { it.copy(themeMode = draft.preview, night = draft.night) }
                _effect.trySend(SettingsEffect.NavigateBack)
            }
            is SettingsIntent.SetFontScale -> _state.update { it.copy(scale = intent.scale) }
            SettingsIntent.ToggleSound -> preferences.update { it.copy(soundEnabled = !it.soundEnabled) }
            SettingsIntent.ToggleNotifications -> _state.update { it.copy(alarm = !it.alarm) }
            SettingsIntent.ToggleHearts -> preferences.update { it.copy(heartsEnabled = !it.heartsEnabled) }
            SettingsIntent.ExportBackupJson -> exportBackup(asAnki = false)
            SettingsIntent.ExportCsv -> exportBackup(asAnki = false, csv = true)
            SettingsIntent.ExportAnkiTsv -> exportBackup(asAnki = true)
            SettingsIntent.SyncNow -> syncNow()
            SettingsIntent.CheckOtaUpdates -> checkOta()
            SettingsIntent.OpenOnboarding -> viewModelScope.launch { _effect.send(SettingsEffect.NavigateToOnboarding) }
            SettingsIntent.Close -> viewModelScope.launch { _effect.send(SettingsEffect.NavigateBack) }
        }
    }

    private fun parseCoordinates(latitude: String, longitude: String) =
        com.kazemieh.vajehban.common.model.SolarCoordinates.parse(latitude, longitude)

    private fun exportBackup(asAnki: Boolean, csv: Boolean = false) {
        if (state.value.exporting) return
        _state.update { it.copy(exporting = true, exportFailed = false) }
        viewModelScope.launch {
            try {
                val words = wordRepository.observeActiveWords().first()
                val (fileName, content) = if (csv) {
                    "vajehban_words.csv" to exportWordCsv(words)
                } else if (asAnki) {
                    "vajehban_anki_export.tsv" to words.joinToString("\n") { w ->
                        val front = listOfNotNull(w.article, w.de).joinToString(" ")
                        listOf(front, w.fa, w.exampleDe.orEmpty()).joinToString("\t") {
                            it.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
                        }
                    }
                } else {
                    "vajehban_backup.json" to Json.encodeToString(words)
                }
                _effect.send(SettingsEffect.Export(fileName, content))
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(exportFailed = true) }
            } finally {
                _state.update { it.copy(exporting = false) }
            }
        }
    }

    private fun syncNow() {
        val snapshot = state.value
        if (!snapshot.consent || snapshot.syncing || snapshot.settings.userEmail.isBlank()) return
        _state.update { it.copy(consent = false, syncing = true) }
        viewModelScope.launch {
            try {
                if (!apiClient.hasSessionCredential()) {
                    val message = getString(Res.string.settings_sync_requires_session)
                    _state.update { it.copy(lastSyncStatus = message) }
                    return@launch
                }
                val account = apiClient.fetchSession().getOrThrow()
                val words = wordRepository.observeActiveWords().first()
                val payload = Json.encodeToString(words)
                val res = apiClient.pushSync(
                    SyncSnapshotRequest(
                        userId = account.userId,
                        clientTimestamp = Clock.System.now().toEpochMilliseconds(),
                        wordCount = words.size,
                        payloadJson = payload,
                    )
                )
                if (res.isSuccess) {
                    val ack = res.getOrThrow()
                    _state.update { it.copy(lastSyncStatus = "همگام شد (${ack.syncedWordCount.toFa()} واژه)") }
                    _effect.send(SettingsEffect.ShowToast("همگام‌سازی با سرور انجام شد ✓"))
                } else {
                    _state.update { it.copy(lastSyncStatus = "سرور در دسترس نیست — داده‌ها به‌صورت محلی امن هستند") }
                    _effect.send(SettingsEffect.ShowToast("حالت آفلاین فعال است؛ داده‌ها محلی ذخیره شدند"))
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(lastSyncStatus = null) }
            } finally {
                _state.update { it.copy(syncing = false) }
            }
        }
    }

    private fun checkOta() {
        viewModelScope.launch {
            val res = apiClient.fetchOtaManifest()
            if (res.isSuccess) {
                val m = res.getOrThrow()
                _state.update { it.copy(lastOtaVersion = "نسخه‌ی محتوا ${m.version}") }
                _effect.send(SettingsEffect.ShowToast("کاتالوگ محتوا به‌روز است (${m.version})"))
            } else {
                _effect.send(SettingsEffect.ShowToast("بسته‌ی آفلاین فعلی آماده استفاده است"))
            }
        }
    }
}
