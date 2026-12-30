package com.kazemieh.vajehban.feature.notes.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class NoteCardsTest {
    @Test
    fun keepsBothFormatsAndRemovesExactDuplicates() {
        val actual = previewCards("Straße :: خیابان\nReise (سفر)\nStraße :: خیابان")
        assertEquals(listOf("Straße" to "خیابان", "Reise" to "سفر"), actual)
        assertEquals(emptyList(), previewCards("Eine Notiz."))
    }
}
