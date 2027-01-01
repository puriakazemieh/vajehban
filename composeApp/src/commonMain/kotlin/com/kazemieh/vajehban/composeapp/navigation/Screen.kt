package com.kazemieh.vajehban.composeapp.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    // Onboarding & Auth
    @Serializable data object Welcome : Screen()
    @Serializable data object Login : Screen()
    @Serializable data object Register : Screen()
    @Serializable data object PlacementTest : Screen()

    // 5 Bottom Tabs (matching design handoff)
    @Serializable data object Home : Screen()
    @Serializable data object Lessons : Screen()
    @Serializable data object Library : Screen()
    @Serializable data object Courses : Screen()
    @Serializable data object Dictionary : Screen()

    // Full-screen Overlays (hide Bottom Bar)
    @Serializable data object LeitnerHome : Screen()
    @Serializable data object WordBag : Screen()
    @Serializable data class ReviewOptions(val kind: String) : Screen()
    @Serializable data class ReviewSession(
        val mode: String = "leitner",
        val boxNum: Int? = null,
        val autoSpeak: Boolean = false,
        val reverse: Boolean = false,
        val selectedIds: List<Long> = emptyList(),
        val dimNight: Boolean = false,
        val timedNight: Boolean = false,
    ) : Screen()
    @Serializable data object BagExam : Screen()
    @Serializable data object PracticeHub : Screen()
    @Serializable data class Drill(val type: String, val poolKey: String? = null, val pronunciationSample: String? = null) : Screen()
    @Serializable data object WidgetOptions : Screen()
    @Serializable data class QuickWord(val text: String = "") : Screen()
    @Serializable data class AddWord(val dest: String = "leitner", val initialMode: String = "manual") : Screen()
    @Serializable data class LessonExercise(val lessonId: Long) : Screen()
    @Serializable data object AlphabetFoundations : Screen()
    @Serializable data class OfficialExamSimulator(val examType: String, val level: String) : Screen()
    @Serializable data class GrammarDetail(val topicId: Long) : Screen()
    @Serializable data class ReadingDetail(val textId: Long, val bilingual: Boolean = false) : Screen()
    @Serializable data class PodcastDetail(val episodeId: Long) : Screen()
    @Serializable data class SongDetail(val songId: Long, val lyricsGame: Boolean = false) : Screen()
    @Serializable data class BookDetail(val bookId: Long) : Screen()
    @Serializable data class VideoPlayer(val videoId: Long) : Screen()
    @Serializable data class CourseDetail(val courseId: Long) : Screen()
    @Serializable data class Checkout(val courseId: Long) : Screen()
    @Serializable data class AiStudio(val mode: String = "menu", val scenarioId: String? = null) : Screen()
    @Serializable data object AiWritingCoach : Screen()
    @Serializable data object AiScanner : Screen()
    @Serializable data object Notes : Screen()
    @Serializable data object Settings : Screen()
    @Serializable data class SettingsDetail(val key: String) : Screen()
    @Serializable data object Explore : Screen()
    @Serializable data object Accessibility : Screen()
    @Serializable data object DailyGoal : Screen()
    @Serializable data object Appearance : Screen()
    @Serializable data object CommunityHub : Screen()
    @Serializable data class StatsDetail(val section: String, val draftId: Long? = null) : Screen()
    @Serializable data object StatsDashboard : Screen()
    @Serializable data object WordOfDay : Screen()
    @Serializable data object Families : Screen()
    @Serializable data object Situations : Screen()
    @Serializable data object SkillMap : Screen()
    @Serializable data object MistakesClinic : Screen()
}

enum class MainTab(val route: Screen) {
    HOME(Screen.Home),
    LESSONS(Screen.Lessons),
    LIBRARY(Screen.Library),
    COURSES(Screen.Courses),
    DICTIONARY(Screen.Dictionary),
}
