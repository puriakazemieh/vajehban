package com.kazemieh.vajehban.feature.notes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazemieh.vajehban.common.model.UserNote
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.domain.repository.NoteRepository
import com.kazemieh.vajehban.domain.usecase.AddNoteCardUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class NotesState(
    val editingNote: UserNote? = null,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val preview: UserNote? = null,
    val candidates: List<Pair<String, String>> = emptyList(),
    val chosen: Set<Int> = emptySet(),
    val linkCards: Boolean = true,
    val toBag: Boolean = false,
    val converting: Boolean = false,
    val conversionFailed: Boolean = false,
    val deleteFailed: Boolean = false,
    val deleteTarget: UserNote? = null,
    val editConflict: Boolean = false,
    val deleteConflict: Boolean = false,
    val notes: List<UserNote> = emptyList(),
    val isEditing: Boolean = false,
    val titleInput: String = "",
    val bodyInput: String = "",
    val searchQuery: String = "",
) {
    val filteredNotes: List<UserNote>
        get() = if (searchQuery.isBlank()) notes else notes.filter {
            it.title.contains(searchQuery.trim(), true) || it.body.contains(searchQuery.trim(), true)
        }
}

sealed interface NotesIntent {
    data class PickCard(val index: Int) : NotesIntent
    data object ToggleLink : NotesIntent
    data object ToggleBag : NotesIntent
    data object CancelCards : NotesIntent
    data object SaveCards : NotesIntent
    data class ConfirmDelete(val id: Long?) : NotesIntent
    data class Edit(val note: UserNote) : NotesIntent
    data object StartNew : NotesIntent
    data object CancelEdit : NotesIntent
    data class TitleChanged(val value: String) : NotesIntent
    data class BodyChanged(val value: String) : NotesIntent
    data class SearchChanged(val value: String) : NotesIntent
    data object SaveNote : NotesIntent
    data object SaveCopy : NotesIntent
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
    private val addNoteCard: AddNoteCardUseCase,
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
            NotesIntent.StartNew -> _state.update { it.copy(isEditing = true, editingNote = null, editConflict = false, saveFailed = false, titleInput = "", bodyInput = "") }
            is NotesIntent.Edit -> _state.update { it.copy(isEditing = true, editingNote = intent.note, editConflict = false,
                saveFailed = false, titleInput = intent.note.title, bodyInput = intent.note.body) }
            NotesIntent.CancelEdit -> _state.update { if (it.saving) it else it.copy(isEditing = false, editingNote = null) }
            is NotesIntent.TitleChanged -> _state.update { it.copy(titleInput = intent.value) }
            is NotesIntent.BodyChanged -> _state.update { it.copy(bodyInput = intent.value) }
            is NotesIntent.SearchChanged -> _state.update { it.copy(searchQuery = intent.value) }
            NotesIntent.SaveNote -> saveNote()
            NotesIntent.SaveCopy -> saveNote(asCopy = true)
            is NotesIntent.ConfirmDelete -> _state.update { current ->
                current.copy(deleteTarget = current.notes.firstOrNull { it.id == intent.id }, deleteFailed = false, deleteConflict = false)
            }
            is NotesIntent.DeleteNote -> viewModelScope.launch {
                val original = state.value.deleteTarget?.takeIf { it.id == intent.id } ?: return@launch
                _state.update { it.copy(deleteTarget = null) }
                try {
                    if (!noteRepository.deleteNoteIfUnchanged(original, Clock.System.now().toEpochMilliseconds())) {
                        _state.update { it.copy(deleteConflict = true) }
                        return@launch
                    }
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    _state.update { it.copy(deleteFailed = true) }
                    return@launch
                }
                _effect.send(NotesEffect.ShowToast("یادداشت حذف شد"))
            }
            is NotesIntent.ConvertNoteToFlashcards -> {
                val words = previewCards(intent.note.body)
                _state.update { it.copy(linkCards = true, toBag = false, preview = intent.note, candidates = words,
                    chosen = words.indices.toSet(), conversionFailed = false) }
            }
            is NotesIntent.PickCard -> _state.update {
                if (it.converting || intent.index !in it.candidates.indices) it else it.copy(chosen = if (intent.index in it.chosen)
                    it.chosen - intent.index else it.chosen + intent.index)
            }
            NotesIntent.ToggleLink -> _state.update { if (it.converting) it else it.copy(linkCards = !it.linkCards) }
            NotesIntent.ToggleBag -> _state.update { if (it.converting) it else it.copy(toBag = !it.toBag) }
            NotesIntent.CancelCards -> _state.update { if (it.converting) it else it.copy(preview = null) }
            NotesIntent.SaveCards -> convertToCards()
            NotesIntent.Close -> viewModelScope.launch { _effect.send(NotesEffect.NavigateBack) }
        }
    }

    private fun saveNote(asCopy: Boolean = false) {
        val s = _state.value
        if (asCopy != s.editConflict || s.saving || !s.isEditing || s.titleInput.isBlank() || s.bodyInput.isBlank()) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toEpochMilliseconds()
                val original = if (asCopy) null else s.editingNote
                val draft = s.copy(editingNote = original).noteForSave(now)
                val id = if (original == null) noteRepository.saveNote(draft) else {
                    if (!noteRepository.updateNoteIfUnchanged(original, draft)) {
                        _state.update { it.copy(saving = false, editConflict = true) }
                        return@launch
                    }
                    original.id
                }
                check(id > 0)
                _state.update { current ->
                    if (current.titleInput != s.titleInput || current.bodyInput != s.bodyInput) {
                        current.copy(saving = false, editConflict = false, editingNote = draft.copy(id = id))
                    } else current.copy(isEditing = false, saving = false, editingNote = null, editConflict = false,
                        titleInput = "", bodyInput = "", searchQuery = "")
                }
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                _state.update { it.copy(saving = false, saveFailed = true) }
            }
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
                    addNoteCard(note, de, fa, current.toBag, current.linkCards,
                        nowMillis = Clock.System.now().toEpochMilliseconds())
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
    val pair = Regex("""([A-Za-zÄÖÜäöüßẞ][A-Za-zÄÖÜäöüßẞ ’'–-]*)\s*(?:::|\()\s*([^)،]+)""")
    return body.lineSequence().flatMap { pair.findAll(it) }
        .map { it.groupValues[1].trim() to it.groupValues[2].trim() }
        .filter { it.first.isNotEmpty() && it.second.isNotEmpty() }.distinct().toList()
}

internal fun NotesState.noteForSave(now: Long): UserNote =
    (editingNote ?: UserNote(title = "", body = "", createdAt = now)).copy(
        title = titleInput.trim(), body = bodyInput.trim(), updatedAt = now,
    )
