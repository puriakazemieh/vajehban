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
    val streak: StreakInfo = StreakInfo(current = 12, longest = 14, freezeCount = 1),
    val gamification: GamificationProfile = GamificationProfile(),
    val skills: SkillProfile = SkillProfile(),
    val totalWords: Int = 0,
    val knownLexemesCount: Int = 0,
    val heatmapLevels: List<Int> = listOf(1, 2, 3, 2, 0, 3, 2, 1, 3, 3, 2, 1, 2, 3, 2, 3, 1, 0, 2, 3, 3, 2, 3, 2, 3, 2, 3, 1),
    val quests: List<DailyQuestUi> = listOf(
        DailyQuestUi("کسب ۵۰ امتیاز XP امروز", 25, 50, 20),
        DailyQuestUi("مرور ۱۰ کارت لایتنر", 7, 10, 15),
        DailyQuestUi("تکمیل ۱ آزمون چهارمهارته", 0, 1, 30),
    ),
    val communityPosts: List<PeerPostUi> = listOf(
        PeerPostUi(1, "سارا (A2)", "Ich gehe zu Hause, weil ich bin müde.", "Ich gehe nach Hause, weil ich müde bin.", "برای رفتن به خانه «nach Hause» و پس از weil فعل در آخر جمله می‌آید.", 14),
        PeerPostUi(2, "مهدی (B1)", "Ich warte für den Bus seit 10 Minuten.", "Ich warte seit 10 Minuten auf den Bus.", "فعل warten با حرف اضافه‌ی auf + Akkusativ می‌آید.", 9),
    ),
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
            }.collect { _state.value = it }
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
            noteFa = "در صف بررسی همتایان و مربیان — نکته‌ی خودکار: حرف اول جمله بررسی شد.",
            likes = 1,
        )
        _state.update { it.copy(communityPosts = listOf(next) + it.communityPosts, newPostInput = "") }
        viewModelScope.launch { _effect.send(StatsEffect.ShowToast("جمله برای تصحیح در تالار ثبت شد")) }
    }
}
