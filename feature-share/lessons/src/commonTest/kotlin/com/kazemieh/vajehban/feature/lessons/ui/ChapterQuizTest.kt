package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.test.*

class ChapterQuizTest {
    private val chapters = LessonsCatalog.textbooks.filter { it.id.startsWith("vb_berlin_") }
    private val cafe = chapters.single { it.id == "vb_berlin_3" }
    private val initial = LessonsState(chapter = cafe, chapterMode = ChapterMode.Quiz)

    @Test
    fun choiceCanChangeUntilConfirmationOnly() {
        val correct = cafe.words.first().second
        assertEquals(initial, initial.gradeChapterAnswer())
        assertEquals(initial, initial.chooseChapterAnswer("not an option"))
        val selected = initial.chooseChapterAnswer(cafe.words.last().second).chooseChapterAnswer(correct)
        assertEquals(0, selected.chapterScore)
        val result = selected.gradeChapterAnswer()
        assertEquals(1, result.chapterScore)
        assertEquals(result, result.gradeChapterAnswer())
        assertEquals(result, result.chooseChapterAnswer(cafe.words.last().second))
        assertEquals(0, initial.chooseChapterAnswer(cafe.words.last().second).gradeChapterAnswer().chapterScore)
    }

    @Test
    fun searchAndExamplesUseRealChapterContent() {
        assertEquals(4, chapters.size)
        assertTrue(cafe.matchesBook("A1", "kaffee"))
        assertFalse(cafe.matchesBook("A2", "kaffee"))
        chapters.forEach { chapter ->
            chapter.words.forEach { (term, _, _) -> assertTrue(chapter.examples.getValue(term).contains(term)) }
        }
    }
}
