package com.kazemieh.vajehban.feature.stats.ui

import com.kazemieh.vajehban.common.model.WalletItem
import com.kazemieh.vajehban.domain.usecase.WalletUseCase
import com.kazemieh.vajehban.domain.usecase.activityDate
import com.kazemieh.vajehban.domain.usecase.ActivityPeriod
import com.kazemieh.vajehban.common.model.WalletResult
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
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatsTab { OVERVIEW, SKILLS, LEAGUE, QUESTS, SHOP, CALENDAR, WEEK, COMMUNITY, CHALLENGE }

data class PeerPostUi(
    val id: Long,
    val originalDe: String,
    val correctedDe: String,
    val noteFa: String,
    val liked: Boolean = false,
)

data class ChallengeDraft(val name: String = "", val goal: String = "", val days: Int = 7) {
    val valid get() = name.isNotBlank() && goal.toIntOrNull() in 1..9999 && days in listOf(3, 7, 14)
}

data class StatsDashboardState(
    val bagResult: Map<com.kazemieh.vajehban.preferences.BagTask, com.kazemieh.vajehban.preferences.AnswerCount> = emptyMap(),
    val placementReading: com.kazemieh.vajehban.preferences.AnswerCount? = null,
    val challenge: ChallengeDraft? = null,
    val editing: ChallengeDraft? = null,
    val correction: String = "",
    val explanation: String = "",
    val postQuery: String = "",
    val bestRun: Int = 0,
    val dailyLessons: Int = 0,
    val claimed: Set<WalletItem> = emptySet(),
    val processing: Boolean = false,
    val shopItem: WalletItem = WalletItem.Freeze,
    val walletResult: WalletResult? = null,
    val period: ActivityPeriod = ActivityPeriod.Week,
    val selectedDay: String? = null,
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
    data class Challenge(val value: ChallengeDraft?) : StatsIntent
    data object SaveChallenge : StatsIntent
    data class Correction(val value: String) : StatsIntent
    data class Explain(val value: String) : StatsIntent
    data class Search(val value: String) : StatsIntent
    data class Period(val value: ActivityPeriod) : StatsIntent
    data class SelectTab(val tab: StatsTab) : StatsIntent
    data class SelectOffer(val item: WalletItem) : StatsIntent
    data class Wallet(val item: WalletItem) : StatsIntent
    data class Day(val date: String) : StatsIntent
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
    private val preferences: com.kazemieh.vajehban.preferences.VajehbanPreferences,
    private val statsRepository: StatsRepository,
    private val leitnerRepository: LeitnerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(StatsDashboardState())
    val state: StateFlow<StatsDashboardState> = _state.asStateFlow()

    private val _effect = Channel<StatsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            preferences.bagResult.collect { result -> _state.update { it.copy(bagResult = result) } }
        }
        viewModelScope.launch {
            preferences.placementReading.collect { result -> _state.update { it.copy(placementReading = result) } }
        }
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
            val dates = flow {
                while (true) {
                    emit(activityDate())
                    delay(60_000L)
                }
            }.distinctUntilChanged()
            combine(statsRepository.observeRecentDailyStats(366), dates) { rows, date -> rows to date }
                .collect { (rows, date) ->
                val history = com.kazemieh.vajehban.domain.usecase.activityWindow(rows, 366, date)
                val claims = statsRepository.claimedRewards(date.toString())
                val run = statsRepository.bestDailyRun(date.toString())
                val dailyLessons = statsRepository.dailyLessonCount(date.toString())
                _state.update { it.copy(history = history, claimed = claims, bestRun = run, dailyLessons = dailyLessons) }
            }
        }
    }

    fun onIntent(intent: StatsIntent) {
        when (intent) {
            is StatsIntent.Challenge -> _state.update { it.copy(editing = intent.value) }
            StatsIntent.SaveChallenge -> _state.update {
                if (it.editing?.valid == true) it.copy(challenge = it.editing, editing = null) else it
            }
            is StatsIntent.Correction -> _state.update { it.copy(correction = intent.value) }
            is StatsIntent.Explain -> _state.update { it.copy(explanation = intent.value) }
            is StatsIntent.Search -> _state.update { it.copy(postQuery = intent.value) }
            is StatsIntent.Period -> _state.update { it.copy(period = intent.value) }
            is StatsIntent.SelectTab -> _state.update { it.copy(activeTab = intent.tab, walletResult = null) }
            is StatsIntent.SelectOffer -> if (intent.item == WalletItem.Freeze || intent.item == WalletItem.Refill) {
                _state.update { if (it.processing) it else it.copy(shopItem = intent.item, walletResult = null) }
            }
            is StatsIntent.Wallet -> changeWallet(intent.item)
            is StatsIntent.Day -> _state.update { it.copy(selectedDay = intent.date) }
            is StatsIntent.NewPostChanged -> _state.update { it.copy(newPostInput = intent.value) }
            StatsIntent.SubmitCommunityPost -> submitPost()
            is StatsIntent.LikePost -> _state.update { s ->
                s.copy(communityPosts = s.communityPosts.map { if (it.id == intent.id) it.copy(liked = !it.liked) else it })
            }
            StatsIntent.Close -> viewModelScope.launch { _effect.send(StatsEffect.NavigateBack) }
        }
    }

    private val wallet = WalletUseCase(statsRepository)

    private fun changeWallet(item: WalletItem) {
        if (state.value.processing) return
        _state.update { it.copy(processing = true, walletResult = null) }
        viewModelScope.launch {
            try {
                val result = wallet(item)
                val claimed = statsRepository.claimedRewards(activityDate().toString())
                _state.update { it.copy(walletResult = result, claimed = claimed) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(walletResult = WalletResult.Unavailable) }
            } finally {
                _state.update { it.copy(processing = false) }
            }
        }
    }

    private fun submitPost() {
        val text = _state.value.newPostInput.trim()
        if (text.isEmpty()) return
        val next = PeerPostUi(
            id = 100L + _state.value.communityPosts.size,
            originalDe = text,
            correctedDe = state.value.correction.trim().ifEmpty { text },
            noteFa = state.value.explanation.trim(),
        )
        _state.update { it.copy(communityPosts = listOf(next) + it.communityPosts, newPostInput = "", correction = "", explanation = "", postQuery = "") }

    }
}
