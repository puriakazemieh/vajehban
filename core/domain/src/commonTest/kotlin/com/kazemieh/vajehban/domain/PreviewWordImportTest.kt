package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.domain.usecase.PreviewWordImportUseCase
import com.kazemieh.vajehban.domain.usecase.splitGermanNoun
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PreviewWordImportTest {
    @Test
    fun restoresOnlyActiveWordsAndDropsDeviceLocalReferences() {
        val preview = PreviewWordImportUseCase()(
            """
            [
              {"id":17,"de":"Zug","fa":"قطار","article":"der","exampleDe":"Der Zug kommt.",
               "sourceRef":"dict-sense:7","audioUri":"file:///old/voice","createdAt":12,"updatedAt":15},
              {"de":"Zug","fa":"تکرار","sourceRef":"dict-sense:7"},
              {"de":"Haus","fa":"خانه","deletedAt":10},
              {"de":"Buch","fa":"کتاب","sourceRef":"file:///old/attachment"},
              {"de":"leer","fa":""}
            ]
            """.trimIndent()
        )
        assertTrue(preview.isWordBackup)
        assertEquals(listOf(2), preview.duplicateLines)
        assertEquals(listOf(3, 5), preview.invalidLines)
        val (train, book) = preview.words
        assertEquals(0L, train.id)
        assertEquals(0L, train.createdAt)
        assertEquals(0L, train.updatedAt)
        assertEquals("der", train.article)
        assertEquals("Der Zug kommt.", train.exampleDe)
        assertEquals("dict-sense:7", train.sourceRef)
        assertEquals(null, train.audioUri)
        assertEquals(null, book.sourceRef)
    }

    @Test
    fun rejectsBrokenAndOversizedWordBackups() {
        val preview = PreviewWordImportUseCase()
        for (text in listOf("[{", "[" + "ش".repeat(600_000) + "]")) {
            val result = preview(text)
            assertTrue(result.isWordBackup)
            assertTrue(result.words.isEmpty())
            assertEquals(listOf(1), result.invalidLines)
        }
    }


    @Test
    fun additionalFieldsCanBeMappedBeforeRetrying() {
        val preview = PreviewWordImportUseCase()
        val mapping = com.kazemieh.vajehban.domain.usecase.ImportColumns().assign(0, 3).assign(2, 4)
        val text = "#separator:tab\n42\tقطار\tDE\tder Zug\tDer Zug kommt.\n43\tخانه\tDE"
        val result = preview(text, mapping)
        assertEquals(5, result.columnCount)
        assertEquals(listOf(3), result.invalidLines)
        assertEquals("Zug", result.words.single().de)
        assertEquals("Der Zug kommt.", result.words.single().exampleDe)
        assertEquals(result.words, preview(result.sourceRows.single(), mapping).words)
        assertEquals(mapping, mapping.assign(1, 512))
        assertEquals(3, mapping.assign(0, 4).example)
    }

    @Test
    fun mappedAnkiRowsKeepRawTextForRetryAndRejectMissingRequiredFields() {
        val preview = PreviewWordImportUseCase()
        val default = com.kazemieh.vajehban.domain.usecase.ImportColumns()
        val swapped = default.assign(0, 1)
        assertEquals(default, swapped.assign(1, 1))
        val text = "خانه\tdas Haus\tDas ist ein Haus.\nقطار\tder Zug"
        val imported = preview(text, swapped)
        assertEquals(listOf("Haus", "Zug"), imported.words.map { it.de })
        assertEquals("خانه", imported.words.first().fa)
        assertEquals("Das ist ein Haus.", imported.words.first().exampleDe)
        assertEquals("der", imported.words.last().article)
        assertEquals(imported.words.last(), preview(imported.sourceRows.last(), swapped).words.single())
        assertEquals(listOf(2), preview(text, swapped.assign(0, 2)).invalidLines)
    }

    @Test
    fun parsesLeadingArticlesWithoutChangingSentences() {
        assertEquals("der" to "Bahnhof", splitGermanNoun(" Der   Bahnhof "))
        assertEquals(null to "Das ist schön.", splitGermanNoun("Das ist schön."))
        assertEquals(null to "das", splitGermanNoun("das"))
        assertEquals("die" to "Deutsche Bahn", splitGermanNoun("die Deutsche Bahn", allowExplicitPhrase = true))
    }

    @kotlin.test.Test
    fun vocabularyExportCanBeReadBackWithQuotesAndCommas() {
        val words = listOf(
            com.kazemieh.vajehban.common.model.Word(de = "Zug", article = "der", fa = "قطار، حرکت", exampleDe = "Sie sagt: \"Zug\"."),
            com.kazemieh.vajehban.common.model.Word(de = "gehen", fa = "رفتن"),
        )
        val csv = com.kazemieh.vajehban.domain.usecase.exportWordCsv(words)
        val parsed = com.kazemieh.vajehban.domain.usecase.PreviewWordImportUseCase()(csv)
        kotlin.test.assertEquals(words, parsed.words)
        val odd = words.last().copy(de = "=1+2", fa = "A\nB")
        kotlin.test.assertEquals("\"'=1+2\",\"A B\",\"\"", com.kazemieh.vajehban.domain.usecase.exportWordCsv(listOf(odd)))
    }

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

    @Test
    fun acceptsQuotedFieldsAndPreservesRetryPayload() {
        val parse = PreviewWordImportUseCase()
        val second = "\"die Bahn\",\"راه‌آهن، قطار\",\"Sie sagt: \"\"Hallo, Max!\"\"\""
        val preview = parse("der Zug,قطار\nZug,ترن\n$second\r\nHaus\tخانه\tEin Haus.")
        assertEquals(listOf(2), preview.duplicateLines)
        assertEquals("راه‌آهن، قطار", preview.words[1].fa)
        assertEquals("Sie sagt: \"Hallo, Max!\"", preview.words[1].exampleDe)
        val retry = parse(preview.sourceRows.drop(1).joinToString("\n"))
        assertEquals(preview.words.drop(1), retry.words)
        assertEquals(second, retry.sourceRows.first())
    }

    @Test
    fun mapsWideTsvAndKeepsQuotedNewlines() {
        val parse = PreviewWordImportUseCase()
        val row = (listOf("der Bahnhof", "ایستگاه") + List(33) { "" } +
            "\"Er wartet.\nDer Zug kommt.\"").joinToString("\t")
        val mapping = com.kazemieh.vajehban.domain.usecase.ImportColumns(example = 35)
        val preview = parse("$row\r\nHaus\tخانه", mapping)
        assertEquals(36, preview.columnCount)
        assertEquals("Er wartet.\nDer Zug kommt.", preview.words.first().exampleDe)
        assertEquals(preview.words.first(), parse(preview.sourceRows.first(), mapping).words.single())
        assertEquals(listOf("Bahnhof", "Haus"), preview.words.map { it.de })
    }

    @Test
    fun malformedQuotesDoNotConsumeTheNextRow() {
        val preview = PreviewWordImportUseCase()("\"Haus,خانه\nBuch,\"کتاب\"junk\n\"das Gleis\"\t\"خط\tراه‌آهن\"")
        assertEquals(listOf(1, 2), preview.invalidLines)
        assertEquals("Gleis", preview.words.single().de)
        assertEquals("خط\tراه‌آهن", preview.words.single().fa)
    }
}
