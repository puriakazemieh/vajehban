package com.kazemieh.vajehban.composeapp

import com.kazemieh.vajehban.feature.dictionary.ui.BundledDictionary
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class BundledDictionaryTest {
    @Test
    fun loadsExpandedDictionaryFromPackagedResources() = runBlocking {
        val bundle = BundledDictionary()
        val dictionary = bundle.load()
        val entries = dictionary.search("").map { it.entry }
        assertEquals(27_127, entries.map { it.lemma.lowercase() }.toSet().size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
        assertEquals(OfflineDictionaryEngine.entries, OfflineDictionaryEngine.entries.map { dictionary[it.id] })
        assertSame(dictionary, bundle.load())

        val additions = entries.filter { it.isImported }
        assertEquals(26_963, additions.size)
        assertTrue(additions.all { it.meaningsFa.isNotEmpty() && it.cefrLevel.isEmpty() })
        for (entry in additions) {
            assertTrue(dictionary.lookupCandidates(entry.lemma).any { it.entry.id == entry.id }, entry.lemma)
        }
        val sunflower = assertNotNull(dictionary.lookupExactOrInflected("Sonnenblume")).entry
        assertTrue(sunflower.isImported)
        assertEquals("die", sunflower.article)
        assertEquals(sunflower.id, dictionary.search("گل آفتاب گردان").first().entry.id)
        assertTrue(dictionary.search("Sonnenblume", "A1").none { it.entry.id == sunflower.id })
        assertEquals("gehen", dictionary.lookupExactOrInflected("ging")?.entry?.lemma)
        assertEquals(sunflower.id, dictionary.search("die Sonnenblume").first().entry.id)
        assertTrue(dictionary.search("das Sonnenblume").isEmpty())
        val helmet = dictionary.search("Fahradhelm").first()
        assertEquals("Fahrradhelm", helmet.entry.lemma)
        assertTrue(helmet.isSpellingSuggestion)
        assertTrue(dictionary.search("Fahrradhelm").none { it.isSpellingSuggestion })
        assertEquals("Wohngebiet", dictionary.search("منطقهٔ مسکونی").first().entry.lemma)
    }
}
