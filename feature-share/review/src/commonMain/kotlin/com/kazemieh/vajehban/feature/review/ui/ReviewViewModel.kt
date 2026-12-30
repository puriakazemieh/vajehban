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
) {
    val currentItem: WordWithCard? get() = queue.getOrNull(currentIndex)
    val progress: Float
        get() = if (queue.isEmpty()) 1f else currentIndex.toFloat() / queue.size.toFloat()
}

sealed interface ReviewIntent {
    data class Load(val mode: String, val boxNum: Int?) : ReviewIntent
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
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewState())
    val state: StateFlow<ReviewState> = _state.asStateFlow()

    private val _effect = Channel<ReviewEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var handsFreeJob: Job? = null

    fun onIntent(intent: ReviewIntent) {
        when (intent) {
            is ReviewIntent.Load -> loadQueue(intent.mode, intent.boxNum)
            ReviewIntent.Flip -> _state.update { it.copy(isFlipped = !it.isFlipped) }
            is ReviewIntent.Grade -> gradeCurrent(intent.rating)
            is ReviewIntent.SetDirection -> _state.update { it.copy(direction = intent.direction, isFlipped = false) }
            ReviewIntent.StopPlayback -> {
                handsFreeJob?.cancel()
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

    private fun loadQueue(mode: String, boxNum: Int?) {
        handsFreeJob?.cancel()
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, mode = mode) }
            val now = Clock.System.now().toEpochMilliseconds()
            val queue = when (mode) {
                "bag" -> wordBagRepository.observeBagWords().first().map { b ->
                    WordWithCard(b.word, com.kazemieh.vajehban.common.model.LeitnerCardSnapshot(wordId = b.word.id))
                }
                "night" -> leitnerUseCases.buildTodayQueue(nowMillis = now, nightModeLimit = 5)
                "box" -> leitnerUseCases.buildTodayQueue(nowMillis = now, boxNum = boxNum)
                else -> leitnerUseCases.buildTodayQueue(nowMillis = now)
            }
            val startHandsFree = mode == "handsfree" && queue.isNotEmpty()
            _state.value = ReviewState(
                isLoading = false,
                mode = mode,
                queue = queue,
                currentIndex = 0,
                isFlipped = false,
                direction = when (mode) {
                    "handsfree" -> ReviewDirection.AUDIO_ONLY
                    "reverse" -> ReviewDirection.FA_TO_DE
                    else -> ReviewDirection.DE_TO_FA
                },
                isDone = queue.isEmpty(),
                handsFreePlaying = startHandsFree,
            )
            if (startHandsFree) runHandsFreeLoop()
        }
    }

    private fun gradeCurrent(rating: ReviewRating) {
        val s = _state.value
        val item = s.currentItem ?: return
        if (!s.isFlipped || s.isSaving || s.writeFailed) return
        _state.value = s.copy(isSaving = true)
        viewModelScope.launch {
            val now = Clock.System.now()
            try {
                if (s.mode != "bag") {
                    leitnerUseCases.gradeCard(
                        item = item,
                        rating = rating,
                        direction = s.direction,
                        nowMillis = now.toEpochMilliseconds(),
                        todayDate = now.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString(),
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A repository may already have written the log. Never repeat the write automatically.
                handsFreeJob?.cancel()
                _state.update { it.copy(isSaving = false, writeFailed = true, handsFreePlaying = false) }
                return@launch
            }
            val nextIndex = s.currentIndex + 1
            val isCorrect = rating != ReviewRating.AGAIN
            _state.update {
                it.copy(
                    isSaving = false,
                    currentIndex = nextIndex,
                    isFlipped = false,
                    promotedCount = it.promotedCount + if (isCorrect) 1 else 0,
                    againCount = it.againCount + if (!isCorrect) 1 else 0,
                    isDone = nextIndex >= it.queue.size,
                )
            }
        }
    }

    private fun toggleHandsFree() {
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
                delay(2800)
                if (!_state.value.handsFreePlaying) break
                _state.update { it.copy(isFlipped = true) }
                delay(2400)
                if (!_state.value.handsFreePlaying) break
                gradeCurrent(ReviewRating.GOOD)
                delay(400)
            }
        }
    }

    override fun onCleared() {
        handsFreeJob?.cancel()
        super.onCleared()
    }
}
