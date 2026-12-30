package com.kazemieh.vajehban.feature.stats.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.GamificationProfile
import com.kazemieh.vajehban.common.model.SkillProfile
import com.kazemieh.vajehban.common.model.StreakInfo
import com.kazemieh.vajehban.domain.repository.LeitnerRepository
import com.kazemieh.vajehban.domain.repository.StatsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatsTab(val labelFa: String) {
    OVERVIEW("آمار و مهارت"),
    QUESTS("مأموریت و فروشگاه"),
    COMMUNITY("تالار تصحیح"),
}

data class DailyQuestUi(val title: String, val current: Int, val target: Int, val rewardCoins: Int)

data class PeerPostUi(
    val id: Long,
    val author: String,
    val originalDe: String,
    val correctedDe: String,
    val noteFa: String,
    val likes: Int,
)

data class StatsDashboardState(
    val activeTab: StatsTab = StatsTab.OVERVIEW,
    val streak: StreakInfo = StreakInfo(),
    val gamification: GamificationProfile = GamificationProfile(),
    val skills: SkillProfile = SkillProfile(),
    val totalWords: Int = 0,
    val knownLexemesCount: Int = 0,
    val history: List<com.kazemieh.vajehban.common.model.DailyStats> = emptyList(),
    val communityPosts: List<PeerPostUi> = emptyList(),
    val newPostInput: String = "",
)

sealed interface StatsIntent {
    data class SelectTab(val tab: StatsTab) : StatsIntent
    data object BuyStreakFreeze : StatsIntent
    data object RefillHearts : StatsIntent
    data class NewPostChanged(val value: String) : StatsIntent
    data object SubmitCommunityPost : StatsIntent
    data class LikePost(val id: Long) : StatsIntent
    data object Close : StatsIntent
}

sealed interface StatsEffect {
    data class ShowToast(val message: String) : StatsEffect
    data object NavigateBack : StatsEffect
}

class StatsViewModel(
    private val statsRepository: StatsRepository,
    private val leitnerRepository: LeitnerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(StatsDashboardState())
    val state: StateFlow<StatsDashboardState> = _state.asStateFlow()

    private val _effect = Channel<StatsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                statsRepository.observeStreak(),
                statsRepository.observeGamification(),
                statsRepository.observeSkillProfile(),
                leitnerRepository.observeAllCards(),
                statsRepository.observeKnownLexemes(),
            ) { streak, gam, skills, cards, lexemes ->
                _state.value.copy(
                    streak = streak,
                    gamification = gam,
                    skills = skills,
                    totalWords = cards.size,
                    knownLexemesCount = lexemes.size,
                )
            }.collect { snapshot ->
                _state.update { current ->
                    current.copy(
                        streak = snapshot.streak, gamification = snapshot.gamification, skills = snapshot.skills,
                        totalWords = snapshot.totalWords, knownLexemesCount = snapshot.knownLexemesCount,
                    )
                }
            }
        }
        viewModelScope.launch {
            statsRepository.observeRecentDailyStats(28).collect { rows ->
                val history = com.kazemieh.vajehban.domain.usecase.activityWindow(rows, 28)
                _state.update { it.copy(history = history) }
            }
        }
    }

    fun onIntent(intent: StatsIntent) {
        when (intent) {
            is StatsIntent.SelectTab -> _state.update { it.copy(activeTab = intent.tab) }
            StatsIntent.BuyStreakFreeze -> buyFreeze()
            StatsIntent.RefillHearts -> refillHearts()
            is StatsIntent.NewPostChanged -> _state.update { it.copy(newPostInput = intent.value) }
            StatsIntent.SubmitCommunityPost -> submitPost()
            is StatsIntent.LikePost -> _state.update { s ->
                s.copy(communityPosts = s.communityPosts.map { if (it.id == intent.id) it.copy(likes = it.likes + 1) else it })
            }
            StatsIntent.Close -> viewModelScope.launch { _effect.send(StatsEffect.NavigateBack) }
        }
    }

    private fun buyFreeze() {
        viewModelScope.launch {
            val gam = statsRepository.observeGamification().first()
            if (gam.coins < 80) {
                _effect.send(StatsEffect.ShowToast("سکه کافی نیست (نیاز به ۸۰ سکه)"))
                return@launch
            }
            val streak = statsRepository.observeStreak().first()
            statsRepository.saveGamification(gam.copy(coins = gam.coins - 80))
            statsRepository.saveStreak(streak.copy(freezeCount = streak.freezeCount + 1))
            _effect.send(StatsEffect.ShowToast("❄ یخ‌شکن استریک خریداری شد!"))
        }
    }

    private fun refillHearts() {
        viewModelScope.launch {
            val gam = statsRepository.observeGamification().first()
            if (gam.coins < 50) {
                _effect.send(StatsEffect.ShowToast("سکه کافی نیست (نیاز به ۵۰ سکه)"))
                return@launch
            }
            statsRepository.saveGamification(gam.copy(coins = gam.coins - 50, hearts = gam.maxHearts))
            _effect.send(StatsEffect.ShowToast("♥ قلب‌ها کامل پر شدند!"))
        }
    }

    private fun submitPost() {
        val text = _state.value.newPostInput.trim()
        if (text.isEmpty()) return
        val next = PeerPostUi(
            id = 100L + _state.value.communityPosts.size,
            author = "شما",
            originalDe = text,
            correctedDe = text.replaceFirstChar { it.uppercaseChar() },
            noteFa = "پیش‌نویس محلی",
            likes = 0,
        )
        _state.update { it.copy(communityPosts = listOf(next) + it.communityPosts, newPostInput = "") }

    }
}
