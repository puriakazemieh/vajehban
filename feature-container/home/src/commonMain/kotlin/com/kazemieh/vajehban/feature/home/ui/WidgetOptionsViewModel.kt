package com.kazemieh.vajehban.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.domain.usecase.DailyWordUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WidgetState(
    val kind: String = "daily",
    val previewSize: Int = 1,
    val showMeaning: Boolean = false,
    val word: Word? = null,
    val isLoading: Boolean = false,
)

sealed interface WidgetIntent {
    data class Preview(val size: Int) : WidgetIntent
    data object Load : WidgetIntent
    data class Select(val kind: String) : WidgetIntent
    data class Meaning(val value: Boolean) : WidgetIntent
    data object Pin : WidgetIntent
    data object Back : WidgetIntent
}

sealed interface WidgetEffect {
    data class Request(val kind: String, val meaning: Boolean) : WidgetEffect
    data object Back : WidgetEffect
}

class WidgetOptionsViewModel(private val daily: DailyWordUseCase) : ViewModel() {
    private val _state = MutableStateFlow(WidgetState())
    val state = _state.asStateFlow()
    private val _effect = Channel<WidgetEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: WidgetIntent) {
        when (intent) {
            WidgetIntent.Load -> if (!_state.value.isLoading) {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    val word = try {
                        daily()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        null
                    }
                    _state.update { it.copy(word = word, isLoading = false) }
                }
            }
            is WidgetIntent.Preview -> _state.update { it.copy(previewSize = intent.size.coerceIn(0, 2)) }
            is WidgetIntent.Select -> _state.update { it.copy(kind = intent.kind) }
            is WidgetIntent.Meaning -> _state.update { it.copy(showMeaning = intent.value) }
            WidgetIntent.Back -> _effect.trySend(WidgetEffect.Back)
            WidgetIntent.Pin -> with(state.value) {
                _effect.trySend(WidgetEffect.Request(kind, kind == "daily" && showMeaning))
            }
        }
    }
}
