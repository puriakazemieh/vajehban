package com.kazemieh.vajehban.feature.practice.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MatchTest {
    private val round = PracticeDrillState(
        matchLeft = listOf(MatchCard("d1", "Haus", "a"), MatchCard("d2", "Zug", "b")),
        matchRight = listOf(MatchCard("f2", "قطار", "b"), MatchCard("f1", "خانه", "a")),
    )

    @Test
    fun bothDirectionsScoreOnceAndStopAtCompletion() {
        val first = round.chooseMatch("a", false).chooseMatch("a", true)
        assertEquals(1, first.score)
        assertFalse(first.isDone)
        assertTrue(first.matchRight.last().matched)
        assertEquals(first, first.chooseMatch("a", false))
        val end = first.chooseMatch("b", true).chooseMatch("b", false)
        assertTrue(end.isDone)
        assertEquals(2, end.score)
        assertEquals(2, end.moves)
        assertEquals(end, end.chooseMatch("b", false))
    }

    @Test
    fun deselectReplaceAndMismatchClearSelections() {
        val chosen = round.chooseMatch("a", false)
        assertEquals(round, chosen.chooseMatch("a", false))
        assertEquals(chosen, chosen.chooseMatch("unknown", true))
        val changed = chosen.chooseMatch("b", false)
        assertEquals("b", changed.selectedRightKey)
        assertEquals(round.copy(moves = 1), changed.chooseMatch("a", true))
    }
}
