package com.kazemieh.vajehban.feature.home.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

enum class ExploreTarget { Tools, Scanner, Downloads, Appearance, Exams, Media, Situations, League, Access, Lessons, Practice, Coach, Stats, Leitner, Library, Notes, Settings, Widget, Quick, Anki, Welcome }

data class ExploreState(val query: String = "", val toolsVisible: Boolean = false) {
    fun matches(title: String, detail: String): Boolean {
        fun String.normalize() = replace('ي', 'ی').replace('ك', 'ک').replace('‌', ' ')
        val tokens = query.normalize().split(' ', '\t', '\n', '\r').filter(String::isNotBlank)
        val text = (title + " " + detail).normalize().filterNot(Char::isWhitespace)
        return tokens.all { text.contains(it, ignoreCase = true) }
    }
}

sealed interface ExploreIntent {
    data class Search(val query: String) : ExploreIntent
    data class Open(val target: ExploreTarget) : ExploreIntent
    data object CloseTools : ExploreIntent
    data object Back : ExploreIntent
}

sealed interface ExploreEffect {
    data class Navigate(val target: ExploreTarget) : ExploreEffect
    data object Back : ExploreEffect
}

class ExploreViewModel : ViewModel() {
    private val _state = MutableStateFlow(ExploreState())
    val state = _state.asStateFlow()
    private val _effect = Channel<ExploreEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: ExploreIntent) {
        when (intent) {
            is ExploreIntent.Search -> _state.value = ExploreState(intent.query)
            ExploreIntent.CloseTools -> _state.value = _state.value.copy(toolsVisible = false)
            is ExploreIntent.Open -> {
                _state.value = _state.value.copy(toolsVisible = intent.target == ExploreTarget.Tools)
                if (intent.target != ExploreTarget.Tools) _effect.trySend(ExploreEffect.Navigate(intent.target))
            }
            ExploreIntent.Back -> _effect.trySend(ExploreEffect.Back)
        }
    }
}
