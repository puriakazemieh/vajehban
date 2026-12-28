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
            is NotesIntent.DeleteNote -> viewModelScope.launch {
                noteRepository.deleteNote(intent.id, Clock.System.now().toEpochMilliseconds())
                _effect.send(NotesEffect.ShowToast("یادداشت حذف شد"))
            }
            is NotesIntent.ConvertNoteToFlashcards -> convertToCards(intent.note)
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

    /**
     * RemNote-inspired conversion: parses `German :: Persian` or `German (Persian)` pairs in note body into Leitner Box 1.
     */
    private fun convertToCards(note: UserNote) {
        viewModelScope.launch {
            val now = Clock.System.now().toEpochMilliseconds()
            val regex = Regex("([A-Za-zÄÖÜäöüß ]{2,})\\s*(?:::|\\()\\s*([^)،\\n]+)")
            val matches = regex.findAll(note.body).toList()
            if (matches.isEmpty()) {
                _effect.send(NotesEffect.ShowToast("برای تبدیل به کارت از الگوی «آلمانی :: فارسی» یا «آلمانی (فارسی)» استفاده کن"))
                return@launch
            }
            matches.forEach { m ->
                val de = m.groupValues[1].trim()
                val fa = m.groupValues[2].trim()
                leitnerUseCases.addWord(Word(de = de, fa = fa, tags = listOf("یادداشت", note.title)), toBag = false, nowMillis = now)
            }
            _effect.send(NotesEffect.ShowToast("${matches.size.toFa()} فلش‌کارت از یادداشت به جعبه ۱ اضافه شد"))
        }
    }
}
