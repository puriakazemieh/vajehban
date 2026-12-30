package com.kazemieh.vajehban.feature.practice.ui

import com.kazemieh.vajehban.drill.SentenceArrangeItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArrangementTest {
    private val words = listOf("Sie", "sieht", "sie")
    private val round = PracticeDrillState(
        arrangeItems = listOf(SentenceArrangeItem(tokens = words, fa = "")),
        arrangeBank = words, chosenSlots = words.indices.toList(),
    )

    @Test
    fun identicalTokensKeepTheirSlotsWhenRemoved() {
        val start = PracticeDrillState(arrangeBank = listOf("die", "Frau", "die"))
        val picked = start.chooseSlot(2).chooseSlot(1)
        assertEquals(listOf("die", "Frau"), picked.arrangeSelected)
        assertEquals(picked, picked.chooseSlot(2))
        assertEquals(listOf(1), picked.releaseSlot(0).chosenSlots)
        assertEquals(start, picked.releaseSlot(0).releaseSlot(0))
    }

    @Test
    fun scoreOnlyOnce() {
        val result = round.gradeArrangement()
        assertTrue(result.isCorrect)
        assertEquals(1, result.score)
        assertEquals(result, result.gradeArrangement())
    }

    @Test
    fun rejectIncompleteAndFinishedRounds() {
        val partial = round.copy(chosenSlots = listOf(0, 1))
        assertEquals(partial, partial.gradeArrangement())
        val finished = round.copy(isDone = true)
        assertEquals(finished, finished.gradeArrangement())
        val wrong = round.copy(chosenSlots = listOf(2, 1, 0)).gradeArrangement()
        assertTrue(wrong.isAnswered)
        assertEquals(0, wrong.score)
    }
}
