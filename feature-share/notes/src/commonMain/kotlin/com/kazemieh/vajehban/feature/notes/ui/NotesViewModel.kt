package com.kazemieh.vajehban.feature.notes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.NoteRepository
import com.kazemieh.vajehban.domain.usecase.LeitnerUseCaseGroup
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class NotesState(
    val preview: UserNote? = null,
    val candidates: List<Pair<String, String>> = emptyList(),
    val chosen: Set<Int> = emptySet(),
    val converting: Boolean = false,
    val conversionFailed: Boolean = false,
    val deleteTarget: Long? = null,
    val notes: List<UserNote> = emptyList(),
    val isEditing: Boolean = false,
    val titleInput: String = "",
    val bodyInput: String = "",
    val searchQuery: String = "",
) {
    val filteredNotes: List<UserNote>
        get() = if (searchQuery.isBlank()) notes else notes.filter {
            it.title.contains(searchQuery, true) || it.body.contains(searchQuery, true)
        }
}

sealed interface NotesIntent {
    data class PickCard(val index: Int) : NotesIntent
    data object CancelCards : NotesIntent
    data object SaveCards : NotesIntent
    data class ConfirmDelete(val id: Long?) : NotesIntent
    data object StartNew : NotesIntent
    data object CancelEdit : NotesIntent
    data class TitleChanged(val value: String) : NotesIntent
    data class BodyChanged(val value: String) : NotesIntent
    data class SearchChanged(val value: String) : NotesIntent
    data object SaveNote : NotesIntent
    data class DeleteNote(val id: Long) : NotesIntent
    data class ConvertNoteToFlashcards(val note: UserNote) : NotesIntent
    data object Close : NotesIntent
}

sealed interface NotesEffect {
    data class ShowToast(val message: String) : NotesEffect
    data object NavigateBack : NotesEffect
}

class NotesViewModel(
    private val noteRepository: NoteRepository,
    private val leitnerUseCases: LeitnerUseCaseGroup,
) : ViewModel() {

    private val _state = MutableStateFlow(NotesState())
    val state: StateFlow<NotesState> = _state.asStateFlow()

    private val _effect = Channel<NotesEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            noteRepository.observeNotes().collect { list ->
                _state.update { it.copy(notes = list) }
            }
        }
    }

    fun onIntent(intent: NotesIntent) {
        when (intent) {
            NotesIntent.StartNew -> _state.update { it.copy(isEditing = true, titleInput = "", bodyInput = "") }
            NotesIntent.CancelEdit -> _state.update { it.copy(isEditing = false) }
            is NotesIntent.TitleChanged -> _state.update { it.copy(titleInput = intent.value) }
            is NotesIntent.BodyChanged -> _state.update { it.copy(bodyInput = intent.value) }
            is NotesIntent.SearchChanged -> _state.update { it.copy(searchQuery = intent.value) }
            NotesIntent.SaveNote -> saveNote()
            is NotesIntent.ConfirmDelete -> _state.update { it.copy(deleteTarget = intent.id) }
            is NotesIntent.DeleteNote -> viewModelScope.launch {
                if (state.value.deleteTarget != intent.id) return@launch
                _state.update { it.copy(deleteTarget = null) }
                noteRepository.deleteNote(intent.id, Clock.System.now().toEpochMilliseconds())
                _effect.send(NotesEffect.ShowToast("یادداشت حذف شد"))
            }
            is NotesIntent.ConvertNoteToFlashcards -> {
                val words = previewCards(intent.note.body)
                _state.update { it.copy(preview = intent.note, candidates = words,
                    chosen = words.indices.toSet(), conversionFailed = false) }
            }
            is NotesIntent.PickCard -> _state.update {
                if (it.converting) it else it.copy(chosen = if (intent.index in it.chosen)
                    it.chosen - intent.index else it.chosen + intent.index)
            }
            NotesIntent.CancelCards -> _state.update { if (it.converting) it else it.copy(preview = null) }
            NotesIntent.SaveCards -> convertToCards()
            NotesIntent.Close -> viewModelScope.launch { _effect.send(NotesEffect.NavigateBack) }
        }
    }

    private fun saveNote() {
        val s = _state.value
        if (s.titleInput.isBlank() || s.bodyInput.isBlank()) return
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            noteRepository.saveNote(UserNote(title = s.titleInput.trim(), body = s.bodyInput.trim(), createdAt = now, updatedAt = now))
            _state.update { it.copy(isEditing = false, titleInput = "", bodyInput = "") }
            _effect.send(NotesEffect.ShowToast("یادداشت ذخیره شد"))
        }
    }

    private fun convertToCards() {
        val current = state.value
        val note = current.preview ?: return
        if (current.converting || current.chosen.isEmpty()) return
        _state.update { it.copy(converting = true, conversionFailed = false) }
        viewModelScope.launch {
            try {
                for (index in current.chosen) {
                    val (de, fa) = current.candidates[index]
                    leitnerUseCases.addWord(Word(de = de, fa = fa, tags = listOf("یادداشت", note.title)),
                        toBag = false, nowMillis = Clock.System.now().toEpochMilliseconds())
                    _state.update { it.copy(chosen = it.chosen - index) }
                }
                _state.update { it.copy(preview = null) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(conversionFailed = true) }
            } finally {
                _state.update { it.copy(converting = false) }
            }
        }
    }
}

internal fun previewCards(body: String): List<Pair<String, String>> {
    val regex = Regex("([A-Za-zÄÖÜäöüß ]{2,})\\s*(?:::|\\()\\s*([^)،\\n]+)")
    return regex.findAll(body).map { it.groupValues[1].trim() to it.groupValues[2].trim() }
        .filter { it.first.isNotEmpty() && it.second.isNotEmpty() }.distinct().toList()
}
