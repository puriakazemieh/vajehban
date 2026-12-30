package com.kazemieh.vajehban.feature.library.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class LibraryFilterTest {
    @Test
    fun grammarAndReadingCatalogsPreserveIdsAndSearch() {
        val topics = LibraryCatalog.grammarTopics
        assertEquals(24, topics.map { it.id }.distinct().size)
        assertEquals(LibraryCatalog.foundations, topics.take(4).map { it.id })
        assertEquals("separable", topics.single { it.id == 7L }.relatedDrillId)
        assertEquals("pluralForm", topics.single { it.id == 9L }.relatedDrillId)
        assertTrue(topics.all { it.studyMinutes() > 0 })
        val stories = LibraryCatalog.stories
        assertEquals(6, stories.map { it.id }.distinct().size)
        val train = stories.single { it.matches("A2", "Gleis drei") }
        assertEquals(5L, train.id)
        assertTrue(localWords(train.paragraphs).any { it.lemma == "Fahrkarte" })
        assertEquals(2, train.copy(paragraphs = listOf(" Der   Zug! –  " to "قطار")).wordCount())
    }

    @Test
    fun longImportKeepsEveryTokenAcrossSections() {
        val tokens = (1..161).map { "Wort$it" }
        val sections = readerSections(listOf(tokens.joinToString("  ") to "", "  " to ""))
        assertEquals(listOf(80, 80, 1), sections.map { it.size })
        assertEquals(tokens, sections.flatten())
        assertTrue(readerSections(emptyList()).isEmpty())
    }

    @Test
    fun videoSearchIncludesBothSubtitleLanguagesAndLevel() {
        val cafe = LibraryCatalog.videos.single { it.id == 3L }
        assertTrue(cafe.matches("A1", "zitrone"))
        assertTrue(cafe.matches(null, "لیمو"))
        assertFalse(cafe.matches("B1", "لیمو"))
    }

    @Test
    fun combineReadingLevelAndBodyInEitherLanguage() {
        val story = ReadingStoryUi(1, "A1", "Berlin", "برلین", listOf("Das Haus" to "خانه"))
        assertTrue(story.matches(null, "خانه"))
        assertTrue(story.matches("A1", "haus"))
        assertFalse(story.matches("A2", "haus"))
        assertFalse(story.matches("A1", "Hamburg"))
    }

    @Test
    fun grammarExamplesAreSearchable() {
        val topic = GrammarTopicUi(1, "A1", "Artikel", "", listOf("der Mann" to "مرد"), "gender")
        assertTrue(topic.matches("A1", "mann"))
        assertTrue(topic.matches(null, "مرد"))
        assertFalse(topic.matches("B1", "مرد"))
    }

    @Test
    fun wordPracticeDeduplicatesAndSkipsUnknownTokens() {
        val words = localWords(listOf("groß. groß! zzzzxxxyy" to ""))
        assertEquals(listOf("groß"), words.map { it.lemma })
    }
}
