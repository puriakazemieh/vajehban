package com.kazemieh.vajehban.feature.addword.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class QuickSelectionTest {
    @Test fun keepsHyphenatedGermanWords() {
        assertEquals(listOf("die", "U-Bahn", "fährt"), quickWords("die U‑Bahn fährt. U-Bahn!"))
        assertEquals("U-Bahn", quickTerm("die U-Bahn"))
        assertEquals("Grüße", quickTerm("„Grüße!“"))
    }

    @Test fun neverPrefillsAWholeSentence() {
        assertEquals("", quickTerm("Wir treffen uns am Bahnhof."))
        assertEquals("", quickTerm("Ich fahre mit der U-Bahn. ".repeat(80)))
        assertEquals("", quickTerm("   "))
    }
}
