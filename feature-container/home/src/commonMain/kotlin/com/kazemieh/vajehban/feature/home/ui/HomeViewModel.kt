package com.kazemieh.vajehban.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class WeeklyBarUi(val label: String, val heightFraction: Float, val isToday: Boolean = false)
data class LeagueRowUi(val rank: Int, val name: String, val xp: Int, val isMe: Boolean = false)
data class BadgeUi(val title: String, val desc: String, val unlocked: Boolean)
data class QuickPracticeChipUi(val id: String, val title: String, val sub: String, val colorIndex: Int)

data class HomeState(
    val isLoading: Boolean = true,
    val userName: String = "زبان‌آموز",
    val userLevel: String = "A2",
    val streak: Int = 12,
    val streakFreezeCount: Int = 1,
    val hearts: Int = 5,
    val coins: Int = 340,
    val dailyXp: Int = 25,
    val dailyGoal: Int = 50,
    val weeklyXp: Int = 210,
    val dueToday: Int = 0,
    val totalWords: Int = 0,
    val bagWordCount: Int = 0,
    val accuracyPercent: Int = 92,
    val currentLessonTitle: String = "واحد ۱ · سلام و معرفی",
    val weeklyBars: List<WeeklyBarUi> = defaultWeeklyBars(),
    val quickPractices: List<QuickPracticeChipUi> = defaultQuickPractices(),
    val leaderboard: List<LeagueRowUi> = defaultLeaderboard("زبان‌آموز", 210),
    val badges: List<BadgeUi> = defaultBadges(),
) {
    val dailyProgress: Float
        get() = if (dailyGoal <= 0) 0f else (dailyXp.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    val userInitial: String
        get() = userName.trim().firstOrNull()?.toString() ?: "و"
}

sealed interface HomeIntent {
    data object OpenLeitner : HomeIntent
    data object OpenWordBag : HomeIntent
    data object StartReviewFromHome : HomeIntent
    data object OpenCurrentLesson : HomeIntent
    data object OpenPracticeHub : HomeIntent
    data class OpenQuickPractice(val id: String) : HomeIntent
    data object OpenSettings : HomeIntent
    data object OpenStats : HomeIntent
    data object Logout : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToLeitner : HomeEffect
    data object NavigateToWordBag : HomeEffect
    data object NavigateToReview : HomeEffect
    data object NavigateToLessons : HomeEffect
    data object NavigateToPracticeHub : HomeEffect
    data class NavigateToDrill(val id: String) : HomeEffect
    data object NavigateToSettings : HomeEffect
    data object NavigateToStats : HomeEffect
    data class ShowToast(val message: String) : HomeEffect
}

class HomeViewModel(
    private val leitnerRepository: LeitnerRepository,
    private val wordBagRepository: WordBagRepository,
    private val statsRepository: StatsRepository,
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val coreFlow = combine(
                leitnerRepository.observeAllCards(),
                wordBagRepository.observeBagWords(),
                statsRepository.observeStreak(),
                statsRepository.observeGamification(),
                leitnerRepository.observeAccuracyPercent(),
            ) { cards, bag, streak, gam, accuracy ->
                HomeDbSnapshot(cards, bag.size, streak, gam, accuracy)
            }
            combine(coreFlow, preferences.snapshot) { dbSnap, prefs ->
                val now = Clock.System.now().toEpochMilliseconds()
                val dueCount = dbSnap.cards.count { it.card.dueAtMillis <= now }
                _state.value.copy(
                    isLoading = false,
                    userName = prefs.userName,
                    userLevel = prefs.userLevel,
                    streak = dbSnap.streak.current,
                    streakFreezeCount = dbSnap.streak.freezeCount,
                    hearts = dbSnap.gam.hearts,
                    coins = dbSnap.gam.coins,
                    dailyXp = dbSnap.gam.dailyXp,
                    dailyGoal = prefs.dailyGoal,
                    weeklyXp = dbSnap.gam.weeklyXp,
                    dueToday = dueCount,
                    totalWords = dbSnap.cards.size,
                    bagWordCount = dbSnap.bagCount,
                    accuracyPercent = dbSnap.accuracy,
                    leaderboard = defaultLeaderboard(prefs.userName, dbSnap.gam.weeklyXp),
                )
            }.collect { updated ->
                _state.value = updated
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                HomeIntent.OpenLeitner -> _effect.send(HomeEffect.NavigateToLeitner)
                HomeIntent.OpenWordBag -> _effect.send(HomeEffect.NavigateToWordBag)
                HomeIntent.StartReviewFromHome -> _effect.send(HomeEffect.NavigateToReview)
                HomeIntent.OpenCurrentLesson -> _effect.send(HomeEffect.NavigateToLessons)
                HomeIntent.OpenPracticeHub -> _effect.send(HomeEffect.NavigateToPracticeHub)
                is HomeIntent.OpenQuickPractice -> _effect.send(HomeEffect.NavigateToDrill(intent.id))
                HomeIntent.OpenSettings -> _effect.send(HomeEffect.NavigateToSettings)
                HomeIntent.OpenStats -> _effect.send(HomeEffect.NavigateToStats)
                HomeIntent.Logout -> _effect.send(HomeEffect.ShowToast("حالت آفلاین فعال است (${_state.value.userName})"))
            }
        }
    }
}

private fun defaultWeeklyBars() = listOf(
    WeeklyBarUi("ش", 0.55f),
    WeeklyBarUi("ی", 0.80f),
    WeeklyBarUi("د", 0.45f),
    WeeklyBarUi("س", 0.90f),
    WeeklyBarUi("چ", 0.70f),
    WeeklyBarUi("پ", 0.65f),
    WeeklyBarUi("ج", 0.35f, isToday = true),
)

private fun defaultQuickPractices() = listOf(
    QuickPracticeChipUi("gender", "جنسیت اسم‌ها", "der / die / das", 0),
    QuickPracticeChipUi("cloze", "خالی‌جای‌پرکن", "در بافت جمله", 1),
    QuickPracticeChipUi("speed", "سرعت ۶۰ ثانیه", "رکورد بزن", 2),
    QuickPracticeChipUi("prep", "حروف اضافه", "کاربرد واقعی", 3),
    QuickPracticeChipUi("mistakes", "نقاط ضعف", "مرور خطاها", 4),
)

private data class HomeDbSnapshot(
    val cards: List<com.kazemieh.vajehban.common.model.WordWithCard>,
    val bagCount: Int,
    val streak: com.kazemieh.vajehban.common.model.StreakInfo,
    val gam: com.kazemieh.vajehban.common.model.GamificationProfile,
    val accuracy: Int,
)

private fun defaultLeaderboard(userName: String, myWeeklyXp: Int) = listOf(
    LeagueRowUi(1, "سارا", 420),
    LeagueRowUi(2, "مهدی", 365),
    LeagueRowUi(3, "$userName (شما)", myWeeklyXp, isMe = true),
    LeagueRowUi(4, "نگار", 180),
    LeagueRowUi(5, "رضا", 145),
).sortedByDescending { it.xp }.mapIndexed { idx, row -> row.copy(rank = idx + 1) }

private fun defaultBadges() = listOf(
    BadgeUi("شروع قدرتمند", "۷ روز پیاپی مطالعه", true),
    BadgeUi("واژه‌ساز", "۱۵ لغت در لایتنر", true),
    BadgeUi("تک‌تیرانداز", "دقت بالای ۹۰٪ در آزمون", false),
    BadgeUi("قهرمان جعبه ۵", "۲۰ لغت تثبیت‌شده", false),
)
