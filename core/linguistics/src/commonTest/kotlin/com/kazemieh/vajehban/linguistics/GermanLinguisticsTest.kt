package com.kazemieh.vajehban.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GermanLinguisticsTest {
    @Test
    fun expandsKnownCompoundHeadAndKeepsItsArticle() {
        val split = assertNotNull(GermanLinguistics.splitCompound("Hauptbahnhof"))
        assertEquals(listOf("Haupt", "Bahn", "Hof"), split.parts.map { it.text })
        assertEquals("der", split.inferredArticle)
    }


    @Test
    fun normalizesPersianAndGermanUmlauts() {
        assertEquals("کتاب فارسی", GermanLinguistics.normalizePersian("كتاب فارسي"))
        assertEquals("schoen", GermanLinguistics.foldGermanUmlauts("Schön"))
        assertEquals("strasse", GermanLinguistics.foldGermanUmlauts("Straße"))
        assertEquals("uebung", GermanLinguistics.foldGermanUmlauts("Übung"))
    }

    @Test
    fun infersGenderRulesBySuffix() {
        assertEquals("die", GermanLinguistics.inferGenderRule("Zeitung")?.article)
        assertEquals("die", GermanLinguistics.inferGenderRule("Freiheit")?.article)
        assertEquals("das", GermanLinguistics.inferGenderRule("Mädchen")?.article)
        assertEquals("der", GermanLinguistics.inferGenderRule("Tourismus")?.article)
    }

    @Test
    fun splitsGermanCompoundNounsAndInfersLastArticle() {
        val kh = GermanLinguistics.splitCompound("Krankenhaus")
        assertNotNull(kh)
        assertEquals(2, kh.parts.size)
        assertEquals("das", kh.inferredArticle)

        val ap = GermanLinguistics.splitCompound("Arbeitsplatz")
        assertNotNull(ap)
        assertEquals("der", ap.inferredArticle)

        val wb = GermanLinguistics.splitCompound("Wörterbuch")
        assertNotNull(wb)
        assertEquals("das", wb.inferredArticle)

        val fl = GermanLinguistics.splitCompound("Flughafen")
        assertNotNull(fl)
        assertEquals("der", fl.inferredArticle)

        // Additional compounds with linking morphemes & multi-part checks
        val moreCompounds = listOf(
            "Krankenhaus" to "das",
            "Arbeitsplatz" to "der",
            "Wörterbuch" to "das",
            "Flughafen" to "der",
        )
        moreCompounds.forEach { (word, expectedArticle) ->
            val res = GermanLinguistics.splitCompound(word)
            assertNotNull(res, "Expected compound split for $word")
            assertEquals(expectedArticle, res.inferredArticle)
            assertTrue(res.parts.size >= 2)
        }
    }

    @Test
    fun offlineGrammarCheckerDetectsCommonErrors() {
        val issues = GermanLinguistics.checkGermanTextOffline("ich bleibe zu Hause, weil ich bin krank.")
        assertTrue(issues.any { it.issueType == "CAPITALIZATION" })
        assertTrue(issues.any { it.issueType == "VERB_ORDER" })

        val dativIssues = GermanLinguistics.checkGermanTextOffline("Ich fahre mit der Zug.")
        assertTrue(dativIssues.any { it.issueType == "DATIV_CASE" })
    }
}
