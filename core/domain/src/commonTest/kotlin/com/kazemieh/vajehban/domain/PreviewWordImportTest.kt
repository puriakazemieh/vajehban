package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.domain.usecase.PreviewWordImportUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class PreviewWordImportTest {
    @Test
    fun acceptsExportedTsvWithExampleAndRejectsEmptyFront() {
        val preview = PreviewWordImportUseCase()("\uFEFF#separator:tab\n#html:false\ndas Haus\tخانه، منزل\tDas Haus ist alt.\n\tناقص\tExample")
        val item = preview.words.single()
        assertEquals("Haus", item.de)
        assertEquals("خانه، منزل", item.fa)
        assertEquals("Das Haus ist alt.", item.exampleDe)
        assertEquals(listOf(4), preview.invalidLines)
    }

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
