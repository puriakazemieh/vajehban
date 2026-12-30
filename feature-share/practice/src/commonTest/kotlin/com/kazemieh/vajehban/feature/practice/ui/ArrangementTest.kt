package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.drill.SentenceArrangeItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArrangementTest {
    private val words = listOf("Sie", "sieht", "sie")
    private val round = PracticeDrillState(
        arrangeItems = listOf(SentenceArrangeItem(tokens = words, fa = "")),
        arrangeSelected = words,
    )

    @Test
    fun scoreOnlyOnce() {
        val result = round.gradeArrangement()
        assertTrue(result.isCorrect)
        assertEquals(1, result.score)
        assertEquals(result, result.gradeArrangement())
    }

    @Test
    fun rejectIncompleteAndFinishedRounds() {
        val partial = round.copy(arrangeSelected = words.take(2), arrangeBank = words.takeLast(1))
        assertEquals(partial, partial.gradeArrangement())
        val finished = round.copy(isDone = true)
        assertEquals(finished, finished.gradeArrangement())
        val wrong = round.copy(arrangeSelected = words.reversed()).gradeArrangement()
        assertTrue(wrong.isAnswered)
        assertEquals(0, wrong.score)
    }
}
