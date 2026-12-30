package com.kazemieh.vajehban.feature.wordbag.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.BagWordItem
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.WordBagRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class WordBagState(
    val editing: Boolean = false,
    val showAll: Boolean = false,
    val busy: Boolean = false,
    val failed: Boolean = false,
    val isLoading: Boolean = true,
    val items: List<BagWordItem> = emptyList(),
    val isStudying: Boolean = false,
    val studyIndex: Int = 0,
    val studyFlipped: Boolean = false,
) {
    val studyItem: BagWordItem? get() = items.getOrNull(studyIndex)
}

sealed interface WordBagIntent {
    data object ToggleEdit : WordBagIntent
    data object ToggleAll : WordBagIntent
    data class Pronounce(val text: String) : WordBagIntent
    data object OpenAddToBag : WordBagIntent
    data object StartExam : WordBagIntent
    data object StartReview : WordBagIntent
    data object StartFreeStudy : WordBagIntent
    data object FlipStudyCard : WordBagIntent
    data object NextStudyCard : WordBagIntent
    data object ExitFreeStudy : WordBagIntent
    data object OpenPracticeHub : WordBagIntent
    data object MoveAllToLeitner : WordBagIntent
    data class RemoveWord(val wordId: Long) : WordBagIntent
    data object Close : WordBagIntent
}

sealed interface WordBagEffect {
    data class Speak(val text: String) : WordBagEffect
    data object NavigateToAddBagWord : WordBagEffect
    data object NavigateToExam : WordBagEffect
    data object NavigateToBagReview : WordBagEffect
    data object NavigateToPracticeHub : WordBagEffect
    data object NavigateBack : WordBagEffect
    data class ShowToast(val message: String) : WordBagEffect
}

class WordBagViewModel(
    private val wordBagRepository: WordBagRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(WordBagState())
    val state: StateFlow<WordBagState> = _state.asStateFlow()

    private val _effect = Channel<WordBagEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            wordBagRepository.observeBagWords().collect { list ->
                _state.update { it.copy(isLoading = false, items = list.sortedByDescending { row -> row.addedAt },
                    editing = it.editing && list.isNotEmpty(), isStudying = it.isStudying && it.studyIndex in list.indices) }
            }
        }
    }

    fun onIntent(intent: WordBagIntent) {
        viewModelScope.launch {
            when (intent) {
                WordBagIntent.ToggleEdit -> _state.update { it.copy(editing = !it.editing) }
                WordBagIntent.ToggleAll -> _state.update { it.copy(showAll = !it.showAll) }
                is WordBagIntent.Pronounce -> _effect.send(WordBagEffect.Speak(intent.text))
                WordBagIntent.OpenAddToBag -> _effect.send(WordBagEffect.NavigateToAddBagWord)
                WordBagIntent.StartExam -> _effect.send(WordBagEffect.NavigateToExam)
                WordBagIntent.StartReview -> _effect.send(WordBagEffect.NavigateToBagReview)
                WordBagIntent.StartFreeStudy -> {
                    if (_state.value.items.isEmpty()) {
                        _effect.send(WordBagEffect.ShowToast("کیف لغت خالی است؛ ابتدا لغت اضافه کن"))
                    } else {
                        _state.update { it.copy(isStudying = true, studyIndex = 0, studyFlipped = false) }
                    }
                }
                WordBagIntent.FlipStudyCard -> _state.update { it.copy(studyFlipped = !it.studyFlipped) }
                WordBagIntent.NextStudyCard -> _state.update { s ->
                    val next = s.studyIndex + 1
                    if (next < s.items.size) s.copy(studyIndex = next, studyFlipped = false)
                    else s.copy(isStudying = false, studyIndex = 0, studyFlipped = false)
                }
                WordBagIntent.ExitFreeStudy -> _state.update { it.copy(isStudying = false) }
                WordBagIntent.OpenPracticeHub -> _effect.send(WordBagEffect.NavigateToPracticeHub)
                WordBagIntent.MoveAllToLeitner -> mutate {
                    if (_state.value.items.isEmpty()) {
                        _effect.send(WordBagEffect.ShowToast("لغتی برای انتقال وجود ندارد"))
                    } else {
                        val moved = wordBagRepository.moveAllToLeitner(Clock.System.now().toEpochMilliseconds())
                        _effect.send(WordBagEffect.ShowToast("${moved.toFa()} لغت به جعبه ۱ لایتنر منتقل شد"))
                    }
                }
                is WordBagIntent.RemoveWord -> mutate {
                    wordBagRepository.removeFromBag(intent.wordId)
                    _effect.send(WordBagEffect.ShowToast("لغت از کیف حذف شد"))
                }
                WordBagIntent.Close -> _effect.send(WordBagEffect.NavigateBack)
            }
        }
    }

    private suspend fun mutate(operation: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, failed = false) }
        try {
            operation()
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            _state.update { it.copy(failed = true) }
        } finally {
            _state.update { it.copy(busy = false) }
        }
    }
}
