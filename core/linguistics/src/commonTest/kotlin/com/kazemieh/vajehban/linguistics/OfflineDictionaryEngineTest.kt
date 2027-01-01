package com.kazemieh.vajehban.linguistics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OfflineDictionaryEngineTest {
    @Test
    fun distinctSensesAndPersianSearch() {
        val engine = OfflineDictionaryEngine
        assertEquals(setOf("بانک", "نیمکت"), engine.search("Bank")
            .filter { it.entry.lemma == "Bank" }.map { it.entry.meaningsFa.first() }.toSet())
        assertEquals(null, engine.lookupExactOrInflected("Bank"))
        assertEquals(2, engine.lookupCandidates("Schlösser").size)
        assertEquals(10002L, engine.search("نيم‌كت").first().entry.id)
        assertEquals(10002L, engine.search("Baenke").first().entry.id)
        assertEquals(10001L, engine.search("Banken").first().entry.id)
        assertEquals("Straße", engine.search("Strasse").first().entry.lemma)
        assertEquals("fahren", engine.search("fährt").first().entry.lemma)
        assertEquals(setOf("der", "die"), engine.search("See")
            .filter { it.entry.lemma == "See" }.map { it.entry.article }.toSet())
        assertTrue(engine.search("َ").isEmpty())
    }

    @Test
    fun cafeNounsResolveFromSubtitlesAndPluralForms() {
        val engine = OfflineDictionaryEngine
        for (entry in cafeEntries) {
            assertEquals(entry.id, engine.lookupExactOrInflected(entry.lemma + "?")?.entry?.id)
            entry.plural?.let { assertEquals(entry.id, engine.lookupExactOrInflected(it.removePrefix("die "))?.entry?.id) }
            assertEquals(entry.relatedLemmas, engine.relatedTo(entry).map { it.lemma })
            assertTrue(entry.examples.isNotEmpty())
        }
        assertEquals("Stuhl", engine.lookupExactOrInflected("Stuehle")?.entry?.lemma)
        assertEquals("Zitrone", engine.search("لیموترش").first().entry.lemma)
    }

    @Test
    fun railwayTicketIsSearchableInBothLanguagesAndRespectsLevel() {
        val engine = OfflineDictionaryEngine
        assertEquals(listOf("Bahn", "Bahnhof", "Bahnsteig", "Bahnkarte"),
            engine.search("Bahn").take(4).map { it.entry.lemma })
        assertEquals("Bahnkarte", engine.search("بلیط قطار", "A2").first().entry.lemma)
        assertTrue(engine.search("Bahn", "A1").none { it.entry.lemma == "Bahnkarte" })
    }

    @Test
    fun transportEntriesHaveUniqueIdsAndResolvableLinks() {
        val engine = OfflineDictionaryEngine
        assertEquals(engine.entries.size, engine.entries.distinctBy { it.id }.size)
        for (entry in transportEntries) {
            assertEquals(entry.relatedLemmas, engine.relatedTo(entry).map { it.lemma })
            val plural = entry.plural!!.substringAfter(' ')
            assertEquals(entry.id, engine.lookupExactOrInflected(plural)?.entry?.id)
        }
        val station = engine.lookupExactOrInflected("Bahnhof")!!.entry
        assertEquals(listOf("Zug", "Gleis"), engine.relatedTo(station).map { it.lemma })
        assertEquals("Bahn", engine.search("Bahn").first().entry.lemma)
        assertEquals("Zug", engine.lookupExactOrInflected("Zuege")?.entry?.lemma)
    }


    @Test
    fun bidirectionalUmlautAndReverseInflectionSearchWork() {
        // German without umlaut: schoen -> schön
        val umlautHits = OfflineDictionaryEngine.search("schoen")
        assertTrue(umlautHits.any { it.entry.lemma == "schön" })

        // Reverse inflection: ging -> gehen, gegessen -> essen, aepfel -> Apfel
        val gingHit = OfflineDictionaryEngine.search("ging").firstOrNull()
        assertNotNull(gingHit)
        assertEquals("gehen", gingHit.entry.lemma)
        assertNotNull(gingHit.matchedInflectionTag)

        val gegessenHit = OfflineDictionaryEngine.lookupExactOrInflected("gegessen?")
        assertNotNull(gegessenHit)
        assertEquals("essen", gegessenHit.entry.lemma)

        // Persian normalized search (Arabic Kaf/Yeh -> Persian)
        val persianHits = OfflineDictionaryEngine.search("كتابخانه")
        assertTrue(persianHits.any { it.entry.lemma == "Bibliothek" })

        // Parallel sentences search
        val examples = OfflineDictionaryEngine.searchParallelExamples("Entscheidung")
        assertTrue(examples.isNotEmpty())
    }

    @Test
    fun allInitialSeededLeitnerAndBagWordsExistOffline() {
        val seededWords = listOf(
            "Haus", "Wasser", "Freund", "Zeit", "gehen",
            "Buch", "Tag", "lernen", "Arbeit", "kommen",
            "sagen", "schön", "groß", "klein", "gut",
            "Bibliothek", "Reise", "wichtig", "sprechen",
        )
        for (word in seededWords) {
            assertNotNull(
                OfflineDictionaryEngine.lookupExactOrInflected(word),
                "Seeded word '$word' must be available in OfflineDictionaryEngine",
            )
        }
        assertTrue(OfflineDictionaryEngine.entries.size >= 65)
    }
}
