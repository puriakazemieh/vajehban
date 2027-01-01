package com.kazemieh.vajehban.preferences

import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.common.model.SolarCoordinates
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.dsl.module

enum class ThemeMode {
    Light, Dark, System;

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        Light -> false
        Dark -> true
        System -> systemDark
    }
}

data class UserSettingsSnapshot(
    val userName: String = "زبان‌آموز",
    val userEmail: String = "",
    val userLevel: String = "A2",
    val dailyGoal: Int = 50,
    val srsAlgorithm: SrsAlgorithm = SrsAlgorithm.LEITNER_5_BOX,
    val themeMode: ThemeMode = ThemeMode.System,
    val fontScale: Float = 1.0f,
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,
    val videoTranslation: Boolean = true,
    val speakPlacementOptions: Boolean = false,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val reminderMinute: Int = 20 * 60,
    val reminderDays: Int = 127,
    val reminderConfigured: Boolean = false,
    val remindLessons: Boolean = false,
    val remindStreak: Boolean = false,
    val weeklyReportNotification: Boolean = false,
    val appLock: Boolean = false,
    val heartsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = true,
    val isProSubscriber: Boolean = false,
    val night: NightSchedule = NightSchedule(),
)

data class NightSchedule(
    val enabled: Boolean = false,
    val start: Int = 1080,
    val end: Int = 420,
    val solarCoordinates: SolarCoordinates? = null,
) {
    val valid get() = start in 0..1439 && end in 0..1439 && start != end

    fun darkAt(minute: Int, fallback: Boolean): Boolean {
        if (!enabled || !valid) return fallback
        return if (start < end) minute in start until end else minute >= start || minute < end
    }
}

enum class BagTask { TRANSLATION, SPELLING, LISTENING, GENDER }

data class AnswerCount(val correct: Int, val total: Int) {
    init { require(total > 0 && correct in 0..total) }
}

data class ReviewBehavior(
    val speak: Boolean = false,
    val reverse: Boolean = false,
    val dimNight: Boolean = true,
    val untimedNight: Boolean = true,
)

data class ManagedCardSelection(
    val query: String = "",
    val filter: String = "All",
    val boxes: Set<Int> = emptySet(),
    val wordIds: Set<Long> = emptySet(),
)

class VajehbanPreferences(
    private val settings: Settings = Settings(),
) {
    private val _snapshot = MutableStateFlow(readSnapshot())
    val snapshot: StateFlow<UserSettingsSnapshot> = _snapshot.asStateFlow()

    var lastWeeklyReport: String?
        get() = settings.getStringOrNull("last_weekly_report")
        set(value) {
            if (value == null) settings.remove("last_weekly_report")
            else settings.putString("last_weekly_report", value)
        }

    // Numeric positions and outcomes only. No prompts, answers or typed drafts.
    var correctionCheckpoint: String?
        get() = settings.getStringOrNull("bag_correction_v1")
        set(value) {
            if (value == null) settings.remove("bag_correction_v1")
            else settings.putString("bag_correction_v1", value)
        }

    // Store only aggregate counts, never prompts or user answers.
    private val _bagResult = MutableStateFlow(readBagResult())
    val bagResult = _bagResult.asStateFlow()

    private fun readBagResult(): Map<BagTask, AnswerCount> = buildMap {
        for (part in settings.getString("bag_result_v1", "").split(';')) {
            val fields = part.split(':')
            if (fields.size != 3) continue
            val task = BagTask.entries.firstOrNull { it.name == fields[0] } ?: continue
            val correct = fields[1].toIntOrNull() ?: continue
            val total = fields[2].toIntOrNull() ?: continue
            if (total > 0 && correct in 0..total) put(task, AnswerCount(correct, total))
        }
    }

    fun saveBagResult(result: Map<BagTask, AnswerCount>) {
        settings.putString("bag_result_v1", result.entries.joinToString(";") { (task, count) ->
            "${task.name}:${count.correct}:${count.total}"
        })
        _bagResult.value = result.toMap()
    }

    private val _placementReading = MutableStateFlow(readPlacementReading())
    val placementReading = _placementReading.asStateFlow()

    private fun readPlacementReading(): AnswerCount? {
        val parts = settings.getString("placement_reading", "").split('/')
        if (parts.size != 2) return null
        val correct = parts[0].toIntOrNull() ?: return null
        val total = parts[1].toIntOrNull() ?: return null
        return if (total > 0 && correct in 0..total) AnswerCount(correct, total) else null
    }

    fun savePlacementReading(result: AnswerCount) {
        settings.putString("placement_reading", "${result.correct}/${result.total}")
        _placementReading.value = result
    }

    fun savedCourseIds(): Set<String> = settings.getString("saved_courses", "")
        .split(',').filter { it.isNotBlank() }.toSet()

    fun toggleSavedCourse(id: String): Set<String> {
        require(id.isNotBlank() && ',' !in id)
        val current = savedCourseIds()
        val updated = if (id in current) current - id else current + id
        settings.putString("saved_courses", updated.joinToString(","))
        return updated
    }

    fun savedLessonIds(): Set<Long> = readIds("saved_lessons").toSet()

    fun toggleSavedLesson(id: Long): Set<Long> {
        val existing = savedLessonIds()
        val updated = if (id in existing) existing - id else existing + id
        settings.putString("saved_lessons", updated.joinToString(","))
        return updated
    }

    fun completedLessons(): Set<Long> = readIds("completed_lessons").toSet()

    val lastLessonDate: String? get() = settings.getStringOrNull("last_lesson_date")

    fun markLessonComplete(id: Long, localDate: String? = null) {
        settings.putString("completed_lessons", (completedLessons() + id).joinToString(","))
        if (localDate != null) settings.putString("last_lesson_date", localDate)
    }

    var lastChapterId: String?
        get() = settings.getStringOrNull("last_chapter")
        set(value) {
            if (value == null) settings.remove("last_chapter") else settings.putString("last_chapter", value)
        }

    var learningGoal: String?
        get() = settings.getStringOrNull("learning_goal")
        set(value) {
            if (value.isNullOrBlank()) settings.remove("learning_goal")
            else settings.putString("learning_goal", value)
        }

    fun planCompletions(goal: String, day: Int, drill: String): Map<String, String> =
        settings.getString("week_plan_${goal}_${day}_$drill", "").split(',')
            .mapNotNull { entry ->
                val dates = entry.split('=')
                if (dates.size == 2 && dates.all { it.length == 10 }) dates[0] to dates[1] else null
            }.toMap()

    fun setPlanCompletion(goal: String, day: Int, drill: String, plannedDate: String, completionDate: String?) {
        val history = planCompletions(goal, day, drill)
        val updated = if (completionDate == null) history - plannedDate else history + (plannedDate to completionDate)
        settings.putString("week_plan_${goal}_${day}_$drill", updated.entries.joinToString(",") { "${it.key}=${it.value}" })
    }

    var passedPlacement: Boolean
        get() = settings.getBoolean("passed_placement", false)
        set(value) = settings.putBoolean("passed_placement", value)

    fun chapterProgress(id: String) = settings.getInt("chapter_progress_$id", chapterIndex(id)).coerceAtLeast(0)

    fun saveChapterProgress(id: String, words: Int) = settings.putInt("chapter_progress_$id", words.coerceAtLeast(0))

    fun chapterIndex(id: String) = settings.getInt("chapter_index_$id", 0).coerceAtLeast(0)

    fun saveChapterIndex(id: String, index: Int) = settings.putInt("chapter_index_$id", index.coerceAtLeast(0))

    fun readerChapter(id: Long) = settings.getInt("reader_chapter_$id", 0).coerceAtLeast(0)
    fun saveReaderChapter(id: Long, chapter: Int) = settings.putInt("reader_chapter_$id", chapter.coerceAtLeast(0))

    fun readerChapterPosition(id: Long, chapter: Int) =
        settings.getInt("reader_chapter_position_${id}_$chapter", 0).coerceAtLeast(0)

    fun saveReaderChapterPosition(id: Long, chapter: Int, position: Int) =
        settings.putInt("reader_chapter_position_${id}_$chapter", position.coerceAtLeast(0))

    fun readerSection(id: Long) = settings.getInt("reader_section_$id", 0).coerceAtLeast(0)
    fun saveReaderSection(id: Long, section: Int) = settings.putInt("reader_section_$id", section.coerceAtLeast(0))
    fun readerPosition(id: Long) = settings.getInt("reader_$id", 0).coerceAtLeast(0)

    fun saveReaderPosition(id: Long, position: Int) = settings.putInt("reader_$id", position.coerceAtLeast(0))

    fun reviewBehavior(kind: String): ReviewBehavior = ReviewBehavior(
        speak = settings.getBoolean("review_${kind}_speak", false),
        reverse = settings.getBoolean("review_${kind}_reverse", false),
        dimNight = settings.getBoolean("review_${kind}_dim", true),
        untimedNight = settings.getBoolean("review_${kind}_untimed", true),
    )

    fun saveReviewBehavior(kind: String, behavior: ReviewBehavior) {
        settings.putBoolean("review_${kind}_speak", behavior.speak)
        settings.putBoolean("review_${kind}_reverse", behavior.reverse)
        settings.putBoolean("review_${kind}_dim", behavior.dimNight)
        settings.putBoolean("review_${kind}_untimed", behavior.untimedNight)
    }

    fun managedCardSelection(): ManagedCardSelection = ManagedCardSelection(
        query = settings.getString("manage_query", ""),
        filter = settings.getString("manage_filter", "All"),
        boxes = readIds("manage_boxes").filter { it in 1..5 }.map { it.toInt() }.toSet(),
        wordIds = readIds("manage_word_ids").filter { it > 0 }.toSet(),
    )

    fun saveManagedCardSelection(selection: ManagedCardSelection) {
        settings.putString("manage_query", selection.query)
        settings.putString("manage_filter", selection.filter)
        settings.putString("manage_boxes", selection.boxes.joinToString(","))
        settings.putString("manage_word_ids", selection.wordIds.joinToString(","))
    }

    fun settingsScrollPosition(section: String?) =
        settings.getInt("settings_scroll_${section.orEmpty()}", 0).coerceAtLeast(0)

    fun saveSettingsScrollPosition(section: String?, position: Int) =
        settings.putInt("settings_scroll_${section.orEmpty()}", position.coerceAtLeast(0))

    fun recentEntryIds(): List<Long> = readIds("dictionary_recent").take(6)

    fun bookmarkedEntryIds(): Set<Long> = readIds("dictionary_books").toSet()

    private fun readIds(key: String) = settings.getString(key, "").split(',')
        .mapNotNull { it.toLongOrNull() }.distinct()

    fun recordEntry(id: Long): List<Long> {
        val history = (listOf(id) + recentEntryIds()).distinct().take(6)
        settings.putString("dictionary_recent", history.joinToString(","))
        return history
    }

    fun clearHistory() = settings.remove("dictionary_recent")

    fun toggleBookmark(id: Long): Set<Long> {
        val ids = bookmarkedEntryIds()
        val updated = if (id in ids) ids - id else ids + id
        settings.putString("dictionary_books", updated.joinToString(","))
        return updated
    }

    private fun readThemeMode(): ThemeMode {
        val saved = settings.getStringOrNull("theme_mode")
        if (saved != null) return ThemeMode.entries.find { it.name == saved } ?: ThemeMode.System
        val legacy = settings.getBooleanOrNull("dark_theme") ?: return ThemeMode.System
        val mode = if (legacy) ThemeMode.Dark else ThemeMode.Light
        settings.putString("theme_mode", mode.name)
        return mode
    }

    private fun readSnapshot() = UserSettingsSnapshot(
        userName = settings.getString("user_name", "زبان‌آموز"),
        userEmail = settings.getString("user_email", ""),
        userLevel = settings.getString("user_level", "A2"),
        dailyGoal = settings.getInt("daily_goal", 50),
        srsAlgorithm = runCatching {
            SrsAlgorithm.valueOf(settings.getString("srs_algorithm", SrsAlgorithm.LEITNER_5_BOX.name))
        }.getOrDefault(SrsAlgorithm.LEITNER_5_BOX),
        themeMode = readThemeMode(),
        night = NightSchedule(
            settings.getBoolean("night_enabled", false),
            settings.getInt("night_start", 1080),
            settings.getInt("night_end", 420),
            SolarCoordinates.parse(settings.getString("night_latitude", ""), settings.getString("night_longitude", "")),
        ).takeIf { it.valid } ?: NightSchedule(),
        highContrast = settings.getBoolean("high_contrast", false),
        reducedMotion = settings.getBoolean("reduced_motion", false),
        videoTranslation = settings.getBoolean("video_translation", true),
        speakPlacementOptions = settings.getBoolean("speak_placement_options", false),
        fontScale = settings.getFloat("font_scale", 1.0f),
        soundEnabled = settings.getBoolean("sound_enabled", true),
        reminderMinute = settings.getInt("reminder_minute", 1200).coerceIn(0, 1439),
        reminderDays = settings.getInt("reminder_days", 127).coerceIn(1, 127),
        reminderConfigured = settings.getBoolean("reminder_configured", false),
        remindLessons = settings.getBoolean("remind_lessons", false),
        remindStreak = settings.getBoolean("remind_streak", false),
        weeklyReportNotification = settings.getBoolean("weekly_report_notification", false),
        appLock = settings.getBoolean("app_lock", false),
        notificationsEnabled = settings.getBoolean("notif_enabled", true),
        heartsEnabled = settings.getBoolean("hearts_enabled", true),
        onboardingCompleted = settings.getBoolean("onboarding_done", true),
        isProSubscriber = settings.getBoolean("pro_subscriber", false),
    )

    fun update(transform: (UserSettingsSnapshot) -> UserSettingsSnapshot) {
        val next = transform(_snapshot.value)
        if (next.userEmail != _snapshot.value.userEmail) correctionCheckpoint = null
        settings.putString("user_name", next.userName)
        settings.putString("user_email", next.userEmail)
        settings.putString("user_level", next.userLevel)
        settings.putInt("daily_goal", next.dailyGoal)
        settings.putString("srs_algorithm", next.srsAlgorithm.name)
        settings.putString("theme_mode", next.themeMode.name)
        settings.putBoolean("night_enabled", next.night.enabled)
        settings.putInt("night_start", next.night.start)
        settings.putInt("night_end", next.night.end)
        settings.putString("night_latitude", next.night.solarCoordinates?.latitude?.toString().orEmpty())
        settings.putString("night_longitude", next.night.solarCoordinates?.longitude?.toString().orEmpty())
        settings.putFloat("font_scale", next.fontScale)
        settings.putBoolean("high_contrast", next.highContrast)
        settings.putBoolean("reduced_motion", next.reducedMotion)
        settings.putBoolean("video_translation", next.videoTranslation)
        settings.putBoolean("speak_placement_options", next.speakPlacementOptions)
        settings.putBoolean("sound_enabled", next.soundEnabled)
        settings.putInt("reminder_minute", next.reminderMinute)
        settings.putInt("reminder_days", next.reminderDays)
        settings.putBoolean("reminder_configured", next.reminderConfigured)
        settings.putBoolean("remind_lessons", next.remindLessons)
        settings.putBoolean("remind_streak", next.remindStreak)
        settings.putBoolean("weekly_report_notification", next.weeklyReportNotification)
        settings.putBoolean("app_lock", next.appLock)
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
