package com.kazemieh.vajehban.feature.aichat.ui

import com.kazemieh.vajehban.common.model.Word
import kotlin.test.Test
import kotlin.test.assertEquals

class CoachToolsTest {
    @Test fun formalLetterHasOneGreetingAndClosing() {
        val result = writingSuggestion("Ich komme morgen.", true, WritingKind.Letter)
        assertEquals("Sehr geehrte Damen und Herren,\n\nich komme morgen.\n\nMit freundlichen Grüßen", result)
        assertEquals(result, writingSuggestion(result, true, WritingKind.Letter))
    }

    @Test fun otherGenresKeepTheirFormat() {
        for (kind in listOf(WritingKind.Essay, WritingKind.Message)) {
            assertEquals("Hallo!", writingSuggestion(" hallo! ", true, kind))
        }
        assertEquals("Hallo!", writingSuggestion("hallo!", false, WritingKind.Letter))
    }

    @Test fun mnemonicPreservesExistingDataAndAvoidsRepeats() {
        val word = Word(id = 4, de = "Zug", fa = "قطار", mnemonic = "Bahn", tags = listOf("A1"))
        val changed = appendMemory(word, " Gleis ", 42)
        assertEquals(word.copy(mnemonic = "Bahn\nGleis", updatedAt = 42), changed)
        assertEquals(changed, appendMemory(changed, "Gleis", 43))
        assertEquals(word, appendMemory(word, " ", 42))
    }
}
