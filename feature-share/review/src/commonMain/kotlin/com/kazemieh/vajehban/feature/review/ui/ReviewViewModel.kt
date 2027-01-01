package com.kazemieh.vajehban.feature.review.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.ReviewDirection
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.model.WordWithCard
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class ReviewState(
    val isSaving: Boolean = false,
    val writeFailed: Boolean = false,
    val loadFailed: Boolean = false,
    val optionsOpen: Boolean = false,
    val movedUp: Int = 0,
    val movedBack: Int = 0,
    val unchanged: Int = 0,
    val isLoading: Boolean = true,
    val mode: String = "leitner",
    val queue: List<WordWithCard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val direction: ReviewDirection = ReviewDirection.DE_TO_FA,
    val promotedCount: Int = 0,
    val againCount: Int = 0,
    val isDone: Boolean = false,
    val handsFreePlaying: Boolean = false,
    val nightRemainingSeconds: Int? = null,
    val nightExpired: Boolean = false,
    val automaticGrade: Boolean = false,
    val speed: Int = 1,
    val reversePool: List<WordWithCard> = emptyList(),
    val reverseChoice: String? = null,
    val reverseChecked: Boolean = false,
) {
    val currentItem: WordWithCard? get() = queue.getOrNull(currentIndex)
    // Display-only fallback. Never mix half of a learner's example with a dictionary sentence.
    val currentExample: Pair<String?, String?>?
        get() {
            if (!isFlipped) return null
            val word = currentItem?.word ?: return null
            if (!word.exampleDe.isNullOrBlank() || !word.exampleFa.isNullOrBlank()) {
                return word.exampleDe to word.exampleFa
            }
            val match = com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine.entries.firstOrNull { entry ->
                entry.lemma == word.de && entry.article == word.article &&
                    entry.meaningsFa.any { meaning -> meaning.split('،').any { it.trim() == word.fa.trim() } }
            }
            return match?.examples?.firstOrNull()?.let { it.de to it.fa }
        }

    val progress: Float
        get() = if (queue.isEmpty()) 1f else (currentIndex + 1).coerceIn(0, queue.size).toFloat() / queue.size
}

sealed interface ReviewIntent {
    data object ToggleOptions : ReviewIntent
    data class Load(
        val mode: String, val boxNum: Int?, val reverse: Boolean, val selectedIds: List<Long>, val timedNight: Boolean = false,
    ) : ReviewIntent
    data class Foreground(val active: Boolean) : ReviewIntent
    data class Move(val delta: Int) : ReviewIntent
    data class Speed(val speed: Int) : ReviewIntent
    data object ToggleGrade : ReviewIntent
    data class Guess(val german: String) : ReviewIntent
    data object Check : ReviewIntent
    data object Flip : ReviewIntent
    data class Grade(val rating: ReviewRating) : ReviewIntent
    data class SetDirection(val direction: ReviewDirection) : ReviewIntent
    data object StopPlayback : ReviewIntent
    data object ToggleHandsFree : ReviewIntent
    data object SpeakCurrent : ReviewIntent
    data object Close : ReviewIntent
}

sealed interface ReviewEffect {
    data class SpeakGerman(val text: String) : ReviewEffect
    data object NavigateBack : ReviewEffect
}

class ReviewViewModel(
    private val leitnerUseCases: LeitnerUseCaseGroup,
    private val wordBagRepository: WordBagRepository,
    private val repository: com.kazemieh.vajehban.domain.repository.LeitnerRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewState())
    val state: StateFlow<ReviewState> = _state.asStateFlow()

    private val _effect = Channel<ReviewEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var handsFreeJob: Job? = null
    private var nightTimer: Job? = null
    private var foreground = true

    fun onIntent(intent: ReviewIntent) {
        when (intent) {
            ReviewIntent.ToggleOptions -> _state.update { it.copy(optionsOpen = !it.optionsOpen) }
            is ReviewIntent.Load -> loadQueue(intent)
            is ReviewIntent.Foreground -> {
                foreground = intent.active
                if (!foreground) {
                    handsFreeJob?.cancel()
                    _state.update { it.copy(handsFreePlaying = false) }
                }
            }
            is ReviewIntent.Move -> {
                if (state.value.isSaving) return
                val index = state.value.currentIndex + intent.delta
                if (index !in state.value.queue.indices) return
                _state.update { it.copy(currentIndex = index, isFlipped = false) }
                if (state.value.handsFreePlaying) runHandsFreeLoop()
            }
            is ReviewIntent.Speed -> _state.update { it.copy(speed = intent.speed.coerceIn(0, 2)) }
            ReviewIntent.ToggleGrade -> _state.update { it.copy(automaticGrade = !it.automaticGrade) }
            is ReviewIntent.Guess -> _state.update { if (it.reverseChecked) it else it.copy(reverseChoice = intent.german) }
            ReviewIntent.Check -> _state.update { if (it.reverseChoice == null) it else it.copy(reverseChecked = true, isFlipped = true) }
            ReviewIntent.Flip -> _state.update {
                if (it.isSaving || it.writeFailed || it.currentItem == null) it else it.copy(isFlipped = !it.isFlipped)
            }
            is ReviewIntent.Grade -> gradeCurrent(intent.rating)
            is ReviewIntent.SetDirection -> _state.update { it.copy(direction = intent.direction, isFlipped = false, optionsOpen = false) }
            ReviewIntent.StopPlayback -> {
                loading?.cancel()
                handsFreeJob?.cancel()
                nightTimer?.cancel()
                _state.update { it.copy(handsFreePlaying = false) }
            }
            ReviewIntent.ToggleHandsFree -> toggleHandsFree()
            ReviewIntent.SpeakCurrent -> {
                val de = _state.value.currentItem?.word?.de ?: return
                viewModelScope.launch { _effect.send(ReviewEffect.SpeakGerman(de)) }
            }
            ReviewIntent.Close -> {
                handsFreeJob?.cancel()
                viewModelScope.launch { _effect.send(ReviewEffect.NavigateBack) }
            }
        }
    }

    fun intervals(item: WordWithCard) = leitnerUseCases.gradeCard.preview(item.card)

    private var loading: Job? = null

    private fun loadQueue(intent: ReviewIntent.Load) {
        val mode = intent.mode
        val boxNum = intent.boxNum
        loading?.cancel()
        handsFreeJob?.cancel()
        nightTimer?.cancel()
        loading = viewModelScope.launch {
            _state.value = ReviewState(isLoading = true, mode = mode)
            val now = Clock.System.now().toEpochMilliseconds()
            var reversePool = emptyList<WordWithCard>()
            val queue = try {
                when (mode) {
                    "bag" -> wordBagRepository.observeBagWords().first().map { b ->
                        WordWithCard(b.word, com.kazemieh.vajehban.common.model.LeitnerCardSnapshot(wordId = b.word.id))
                    }
                    "manage" -> {
                        val ids = intent.selectedIds.toSet()
                        repository.observeAllCards().first().filter { it.word.id in ids }
                    }
                    "reverse" -> leitnerUseCases.buildTodayQueue(nowMillis = now).also { due ->
                        if (due.isNotEmpty()) reversePool = repository.observeAllCards().first()
                    }
                    "night" -> leitnerUseCases.buildTodayQueue(nowMillis = now, nightModeLimit = 5)
                    "box" -> leitnerUseCases.buildTodayQueue(nowMillis = now, boxNum = boxNum)
                    else -> leitnerUseCases.buildTodayQueue(nowMillis = now)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(isLoading = false, loadFailed = true) }
                return@launch
            }
            val startHandsFree = mode == "handsfree" && queue.isNotEmpty() && foreground
            _state.value = ReviewState(
                isLoading = false,
                mode = mode,
                queue = queue,
                reversePool = reversePool,
                currentIndex = 0,
                isFlipped = false,
                direction = when (mode) {
                    "handsfree" -> ReviewDirection.AUDIO_ONLY
                    "reverse" -> ReviewDirection.FA_TO_DE
                    else -> if (intent.reverse) ReviewDirection.FA_TO_DE else ReviewDirection.DE_TO_FA
                },
                isDone = queue.isEmpty(),
                handsFreePlaying = startHandsFree,
            )
            if (startHandsFree) runHandsFreeLoop()
            if (mode == "night" && intent.timedNight && queue.isNotEmpty()) startNightTimer()
        }
    }

    private fun gradeCurrent(rating: ReviewRating) {
        val s = _state.value
        val item = s.currentItem ?: return
        if (s.isDone || !s.isFlipped || s.isSaving || s.writeFailed) return
        _state.value = s.copy(isSaving = true)
        viewModelScope.launch {
            val now = Clock.System.now()
            val updated = try {
                if (s.mode != "bag") {
                    leitnerUseCases.gradeCard(
                        item = item,
                        rating = rating,
                        direction = s.direction,
                        nowMillis = now.toEpochMilliseconds(),
                        todayDate = now.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString(),
                    )
                } else null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A repository may already have written the log. Never repeat the write automatically.
                handsFreeJob?.cancel()
                if (_state.value.queue !== s.queue) return@launch
                _state.update { it.copy(isSaving = false, writeFailed = true, handsFreePlaying = false) }
                return@launch
            }
            if (_state.value.queue !== s.queue) return@launch
            val nextIndex = s.currentIndex + 1
            val isCorrect = rating != ReviewRating.AGAIN
            _state.update {
                it.countMove(item.card.box, updated?.box).copy(
                    isSaving = false, optionsOpen = false,
                    currentIndex = nextIndex,
                    reverseChoice = null, reverseChecked = false,
                    isFlipped = false,
                    promotedCount = it.promotedCount + if (isCorrect) 1 else 0,
                    againCount = it.againCount + if (!isCorrect) 1 else 0,
                    isDone = it.isDone || nextIndex >= it.queue.size,
                )
            }
        }
    }

    private fun startNightTimer() {
        nightTimer = viewModelScope.launch {
            val start = kotlin.time.TimeSource.Monotonic.markNow()
            while (!state.value.isDone) {
                val elapsed = start.elapsedNow().inWholeSeconds
                _state.update { it.countDownNight(elapsed) }
                if (state.value.isDone) break
                delay(250)
            }
        }
    }

    private fun toggleHandsFree() {
        if (!foreground) return
        val next = !_state.value.handsFreePlaying
        _state.update { it.copy(handsFreePlaying = next) }
        if (next) runHandsFreeLoop() else handsFreeJob?.cancel()
    }

    private fun runHandsFreeLoop() {
        handsFreeJob?.cancel()
        handsFreeJob = viewModelScope.launch {
            while (_state.value.handsFreePlaying && !_state.value.isDone) {
                val current = _state.value.currentItem ?: break
                _effect.send(ReviewEffect.SpeakGerman(current.word.de))
                delay(listOf(4200L, 2800L, 1800L)[state.value.speed])
                if (!_state.value.handsFreePlaying) break
                _state.update { it.copy(isFlipped = true) }
                delay(listOf(3600L, 2400L, 1500L)[state.value.speed])
                if (!_state.value.handsFreePlaying) break
                if (state.value.automaticGrade) {
                    gradeCurrent(ReviewRating.GOOD)
                    state.first { !it.isSaving }
                } else {
                    _state.update { it.advancePlayback() }
                }
            }
        }
    }

    override fun onCleared() {
        handsFreeJob?.cancel()
        nightTimer?.cancel()
        super.onCleared()
    }
}

internal fun ReviewState.countDownNight(elapsedSeconds: Long): ReviewState {
    if (isDone || mode != "night") return this
    val remaining = (300 - elapsedSeconds.coerceIn(0, 300)).toInt()
    return copy(nightRemainingSeconds = remaining, nightExpired = remaining == 0, isDone = remaining == 0)
}

internal fun ReviewState.advancePlayback(): ReviewState {
    val next = currentIndex + 1
    val done = next >= queue.size
    return copy(currentIndex = next, isFlipped = false, isDone = done, handsFreePlaying = !done)
}

internal fun ReviewState.countMove(from: Int, to: Int?): ReviewState = when {
    to == null -> this
    to > from -> copy(movedUp = movedUp + 1)
    to < from -> copy(movedBack = movedBack + 1)
    else -> copy(unchanged = unchanged + 1)
}

internal fun ReviewState.reverseAlternatives(): List<String> {
    val prompt = currentItem?.word ?: return emptyList()
    return reversePool.asSequence().map { it.word }
        .filter { it.deletedAt == null && it.de.isNotBlank() &&
            !it.fa.trim().equals(prompt.fa.trim(), true) && !it.de.trim().equals(prompt.de.trim(), true) }
        .map { it.de.trim() }.distinctBy { it.lowercase() }.toList()
}
