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
    fun fullStudyListAndSampledQuizUseDifferentPositions() {
        assertEquals(30, cafe.words.size)
        val order = cafe.quizIndices(kotlin.random.Random(42))
        assertEquals(10, order.distinct().size)
        val quiz = initial.copy(quizOrder = order)
        assertEquals(10, quiz.chapterLength)
        assertEquals(30, quiz.copy(chapterMode = ChapterMode.Study).chapterLength)
        assertEquals(10, quiz.copy(chapterMode = ChapterMode.Result).chapterLength)
        order.forEachIndexed { index, target ->
            val question = quiz.copy(chapterIndex = index)
            assertEquals(target, question.wordPosition)
            val correct = cafe.words[target].second
            assertEquals(1, question.chooseChapterAnswer(correct).gradeChapterAnswer().chapterScore)
        }
        assertEquals((0..3).toList(), chapters.first().quizIndices())
        assertTrue(cafe.matchesBook(null, "Bienen"))
    }

    @Test
    fun searchAndExamplesUseRealChapterContent() {
        assertEquals(4, chapters.size)
        assertTrue(cafe.matchesBook("A1", "kaffee"))
        assertFalse(cafe.matchesBook("A2", "kaffee"))
        LessonsCatalog.textbooks.forEach { chapter ->
            chapter.words.forEach { (term, _, _) -> assertTrue(chapter.examples.getValue(term).contains(term)) }
        }
    }
}
