package com.kazemieh.vajehban.feature.leitner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class LeitnerState(
    val optionsOpen: Boolean = false,
    val isLoading: Boolean = true,
    val boxCounts: Map<Int, Int> = (1..5).associateWith { 0 },
    val dueCounts: Map<Int, Int> = (1..5).associateWith { 0 },
    val totalWords: Int = 0,
    val totalDue: Int = 0,
    val box5Count: Int = 0,
    val srsAlgorithm: SrsAlgorithm = SrsAlgorithm.LEITNER_5_BOX,
)

sealed interface LeitnerIntent {
    data object ToggleOptions : LeitnerIntent
    data object StartTodayReview : LeitnerIntent
    data object StartNightReview : LeitnerIntent
    data object StartHandsFreeReview : LeitnerIntent
    data class ReviewBox(val boxNum: Int) : LeitnerIntent
    data object OpenAddWord : LeitnerIntent
    data object ToggleAlgorithm : LeitnerIntent
    data object Close : LeitnerIntent
}

sealed interface LeitnerEffect {
    data class NavigateToReview(val mode: String, val boxNum: Int? = null) : LeitnerEffect
    data object NavigateToAddWord : LeitnerEffect
    data object NavigateBack : LeitnerEffect
    data class ShowToast(val message: String) : LeitnerEffect
}

class LeitnerViewModel(
    private val useCases: LeitnerUseCaseGroup,
    private val preferences: VajehbanPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(LeitnerState())
    val state: StateFlow<LeitnerState> = _state.asStateFlow()

    private val _effect = Channel<LeitnerEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                useCases.observeBoxes { Clock.System.now().toEpochMilliseconds() },
                preferences.snapshot,
            ) { summary, prefs ->
                LeitnerState(
                    isLoading = false,
                    boxCounts = summary.boxCounts,
                    dueCounts = summary.dueCounts,
                    totalWords = summary.totalWords,
                    totalDue = summary.totalDue,
                    box5Count = summary.box5Count,
                    srsAlgorithm = prefs.srsAlgorithm,
                )
            }.collect { _state.value = it.copy(optionsOpen = _state.value.optionsOpen) }
        }
    }

    fun onIntent(intent: LeitnerIntent) {
        viewModelScope.launch {
            when (intent) {
                LeitnerIntent.ToggleOptions -> _state.value = _state.value.copy(optionsOpen = !_state.value.optionsOpen)
                LeitnerIntent.StartTodayReview -> _effect.send(LeitnerEffect.NavigateToReview("leitner"))
                LeitnerIntent.StartNightReview -> _effect.send(LeitnerEffect.NavigateToReview("night"))
                LeitnerIntent.StartHandsFreeReview -> _effect.send(LeitnerEffect.NavigateToReview("handsfree"))
                is LeitnerIntent.ReviewBox -> _effect.send(LeitnerEffect.NavigateToReview("box", intent.boxNum))
                LeitnerIntent.OpenAddWord -> _effect.send(LeitnerEffect.NavigateToAddWord)
                LeitnerIntent.ToggleAlgorithm -> {
                    val next = if (_state.value.srsAlgorithm == SrsAlgorithm.LEITNER_5_BOX) {
                        SrsAlgorithm.FSRS_V5
                    } else {
                        SrsAlgorithm.LEITNER_5_BOX
                    }
                    preferences.update { it.copy(srsAlgorithm = next) }
                    val label = if (next == SrsAlgorithm.FSRS_V5) "الگوریتم هوشمند FSRS فعال شد" else "حالت لایتنر ۵ خانه فعال شد"
                    _effect.send(LeitnerEffect.ShowToast(label))
                }
                LeitnerIntent.Close -> _effect.send(LeitnerEffect.NavigateBack)
            }
        }
    }
}
