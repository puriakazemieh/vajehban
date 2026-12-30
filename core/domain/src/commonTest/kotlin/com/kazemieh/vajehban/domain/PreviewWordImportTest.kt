package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.domain.usecase.PreviewWordImportUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class PreviewWordImportTest {
    @Test
    fun keepsFirstTranslationAndReportsOriginalLineNumbers() {
        val preview = PreviewWordImportUseCase()("der Zug,قطار، قطار مسافری\n\nZug،ترن\nlaufen\tدویدن\n,ناقص\nبدون جداکننده")
        assertEquals(listOf("Zug", "laufen"), preview.words.map { it.de })
        assertEquals("der", preview.words.first().article)
        assertEquals("قطار، قطار مسافری", preview.words.first().fa)
        assertEquals(listOf(3), preview.duplicateLines)
        assertEquals(listOf(5, 6), preview.invalidLines)
    }
}
