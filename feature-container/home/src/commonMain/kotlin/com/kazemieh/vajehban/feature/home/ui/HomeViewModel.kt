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
import com.kazemieh.vajehban.domain.usecase.observeTimedCards

data class WeeklyBarUi(val label: String, val heightFraction: Float, val isToday: Boolean = false)
data class LeagueRowUi(val rank: Int, val name: String, val xp: Int, val isMe: Boolean = false)
data class BadgeUi(val title: String, val desc: String, val unlocked: Boolean)

data class HomeState(
    val isLoading: Boolean = true,
    val userName: String = "زبان‌آموز",
    val userLevel: String = "A2",
    val streak: Int = 0,
    val streakFreezeCount: Int = 0,
    val hearts: Int = 0,
    val heartsEnabled: Boolean = true,
    val coins: Int = 0,
    val dailyXp: Int = 0,
    val dailyGoal: Int = 50,
    val weeklyXp: Int = 0,
    val dueToday: Int = 0,
    val totalWords: Int = 0,
    val bagWordCount: Int = 0,
    val accuracyPercent: Int = 0,
    val weeklyBars: List<WeeklyBarUi> = emptyList(),
    val dailyWord: com.kazemieh.vajehban.common.model.Word? = null,
    val leaderboard: List<LeagueRowUi> = emptyList(),
    val badges: List<BadgeUi> = emptyList(),
) {
    val dailyProgress: Float
        get() = if (dailyGoal <= 0) 0f else (dailyXp.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    val userInitial: String
        get() = userName.trim().firstOrNull()?.toString() ?: "و"
}

sealed interface HomeIntent {
    data object SpeakWord : HomeIntent
    data object OpenExplore : HomeIntent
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
    data class Speak(val text: String) : HomeEffect
    data object NavigateToExplore : HomeEffect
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
    private val dailyWord: com.kazemieh.vajehban.domain.usecase.DailyWordUseCase,
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val coreFlow = combine(
                leitnerRepository.observeTimedCards { Clock.System.now().toEpochMilliseconds() },
                wordBagRepository.observeBagWords(),
                statsRepository.observeStreak(),
                statsRepository.observeGamification(),
                leitnerRepository.observeAccuracyPercent(),
            ) { cards, bag, streak, gam, accuracy ->
                HomeDbSnapshot(cards.cards, cards.summary.totalDue, bag.size, streak, gam, accuracy)
            }
            combine(coreFlow, preferences.snapshot, statsRepository.observeRecentDailyStats(7)) { dbSnap, prefs, recent ->
                val week = com.kazemieh.vajehban.domain.usecase.activityWindow(recent, 7)
                val peak = week.maxOf { it.xp }.coerceAtLeast(1)
                _state.value.copy(
                    isLoading = false,
                    userName = prefs.userName,
                    userLevel = prefs.userLevel,
                    streak = dbSnap.streak.current,
                    streakFreezeCount = dbSnap.streak.freezeCount,
                    hearts = dbSnap.gam.hearts,
                    heartsEnabled = prefs.heartsEnabled,
                    coins = dbSnap.gam.coins,
                    dailyXp = dbSnap.gam.dailyXp,
                    dailyGoal = prefs.dailyGoal,
                    weeklyXp = week.sumOf { it.xp },
                    weeklyBars = week.map { day ->
                        WeeklyBarUi(day.date.takeLast(2).toFa(), day.xp.toFloat() / peak, day == week.last())
                    },
                    dueToday = dbSnap.totalDue,
                    totalWords = dbSnap.cards.size,
                    dailyWord = dailyWord(dbSnap.cards.map { it.word }),
                    bagWordCount = dbSnap.bagCount,
                    accuracyPercent = dbSnap.accuracy,
                    badges = badgesFor(dbSnap),

                )
            }.collect { updated ->
                _state.value = updated
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                HomeIntent.SpeakWord -> state.value.dailyWord?.let {
                    _effect.send(HomeEffect.Speak(listOfNotNull(it.article, it.de).joinToString(" ")))
                }
                HomeIntent.OpenExplore -> _effect.send(HomeEffect.NavigateToExplore)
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

private data class HomeDbSnapshot(
    val cards: List<com.kazemieh.vajehban.common.model.WordWithCard>,
    val totalDue: Int,
    val bagCount: Int,
    val streak: com.kazemieh.vajehban.common.model.StreakInfo,
    val gam: com.kazemieh.vajehban.common.model.GamificationProfile,
    val accuracy: Int,
)

private fun badgesFor(snapshot: HomeDbSnapshot) = listOf(
    BadgeUi("شروع قدرتمند", "۷ روز پیاپی مطالعه", snapshot.streak.longest >= 7),
    BadgeUi("واژه‌ساز", "۱۵ لغت در لایتنر", snapshot.cards.size >= 15),
    BadgeUi("تک‌تیرانداز", "دقت بالای ۹۰٪ در مرور", snapshot.accuracy > 90),
    BadgeUi("قهرمان جعبه ۵", "۲۰ لغت تثبیت‌شده", snapshot.cards.count { it.card.box == 5 } >= 20),
)
