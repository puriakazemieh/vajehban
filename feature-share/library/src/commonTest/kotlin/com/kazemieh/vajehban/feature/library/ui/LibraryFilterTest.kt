package com.kazemieh.vajehban.feature.library.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class LibraryFilterTest {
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
