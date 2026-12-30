package com.kazemieh.vajehban.feature.notes.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class NoteCardsTest {
    @Test
    fun cardEntriesStayOnTheirOwnLines() {
        assertEquals(listOf("U-Bahn" to "مترو", "E-Mail" to "رایانامه"),
            previewCards("Leer ::\nU-Bahn :: مترو\nE-Mail (رایانامه)"))
        val note = NotesState(titleInput = "Bahn", bodyInput = "U-Bahn").noteForSave(1L)
        assertEquals(listOf(note), NotesState(notes = listOf(note), searchQuery = " bahn ").filteredNotes)
    }

    @kotlin.test.Test
    fun editingPreservesIdentityLinksAndTags() {
        val original = com.kazemieh.vajehban.common.model.UserNote(
            id = 42L, title = "vorher", body = "first", createdAt = 10L,
            tags = listOf("video:3"), linkedWordIds = listOf(17L))
        val draft = NotesState(editingNote = original, titleInput = " neu ", bodyInput = "next")
        kotlin.test.assertEquals(original.copy(title = "neu", body = "next", updatedAt = 20L), draft.noteForSave(20L))
    }

    @kotlin.test.Test
    fun aFreshNoteUsesTheCurrentTimestamp() {
        val draft = NotesState(titleInput = "Test", bodyInput = "Haus")
        val note = draft.noteForSave(23L)
        kotlin.test.assertEquals(0L, note.id)
        kotlin.test.assertEquals(23L, note.createdAt)
        kotlin.test.assertEquals(23L, note.updatedAt)
    }

    @Test
    fun keepsBothFormatsAndRemovesExactDuplicates() {
        val actual = previewCards("Straße :: خیابان\nReise (سفر)\nStraße :: خیابان")
        assertEquals(listOf("Straße" to "خیابان", "Reise" to "سفر"), actual)
        assertEquals(emptyList(), previewCards("Eine Notiz."))
    }
}
