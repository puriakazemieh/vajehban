package com.kazemieh.vajehban.feature.aichat.ui

import com.kazemieh.vajehban.common.model.Word
import kotlin.test.Test
import kotlin.test.assertEquals

class CoachToolsTest {
    @Test fun correctionIsLimitedToRecognizedRequests() {
        val fix = com.kazemieh.vajehban.linguistics.correctRequest("Ich mochte ein Termin vereinbaren.")
        assertEquals("Ich möchte einen Termin vereinbaren.", fix?.revised)
        assertEquals("einen Tisch reservieren", com.kazemieh.vajehban.linguistics.correctRequest("Ich will ein Tisch reservieren!")?.phrase)
        for (sentence in listOf("Ich mochte ein Lied.", "Ich möchte ein Glas kaufen.", "Ich möchte einen Kaffee bestellen.")) {
            assertEquals(null, com.kazemieh.vajehban.linguistics.correctRequest(sentence))
        }
    }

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
