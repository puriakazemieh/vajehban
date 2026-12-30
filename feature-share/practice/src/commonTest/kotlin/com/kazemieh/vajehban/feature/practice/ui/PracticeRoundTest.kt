package com.kazemieh.vajehban.feature.practice.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class PracticeRoundTest {
    @Test
    fun elapsedTimeExcludesBackgroundAndPreservesPartialSecond() {
        val source = TestTimeSource()
        val clock = PracticeClock(source)
        source += 650.milliseconds
        clock.foreground(false)
        source += 1.seconds
        clock.foreground(false)
        source += 30.seconds
        assertEquals(0, clock.seconds)
        clock.foreground(true)
        source += 200.milliseconds
        clock.foreground(true)
        source += 150.milliseconds
        assertEquals(1, clock.seconds)
        clock.foreground(false)
        clock.reset()
        source += 60.seconds
        assertEquals(0, clock.seconds)
        clock.foreground(true)
        source += 10.seconds
        assertEquals(10, clock.seconds)
    }

    private val round = PracticeDrillState(
        drillType = "memory",
        memoryCards = listOf(
            MemoryCard(4, "قطار", "Zug"), MemoryCard(1, "Haus", "Haus"),
            MemoryCard(3, "Zug", "Zug"), MemoryCard(2, "خانه", "Haus"),
        ),
    )

    @Test
    fun mismatchBlocksThirdCardAndResetsAfterDelay() {
        val one = round.flipMemory(4)
        assertEquals(one, one.flipMemory(4))
        assertEquals(one, one.flipMemory(99))
        val mismatch = one.flipMemory(1)
        assertEquals(mismatch, mismatch.flipMemory(3))
        assertEquals(round.copy(moves = 1), mismatch.hideMismatch())
        assertFalse(mismatch.isDone)
    }

    @Test
    fun shuffledCardsCompleteInEitherDirectionWithoutDoubleScoring() {
        val first = round.flipMemory(4).flipMemory(3)
        assertEquals(1, first.score)
        assertEquals(first, first.hideMismatch().flipMemory(3))
        val end = first.flipMemory(1).flipMemory(2)
        assertTrue(end.isDone)
        assertEquals(2, end.moves)
        assertEquals(2, end.score)
        assertTrue(end.memoryCards.all { it.flipped && it.matched })
        assertEquals(end, end.flipMemory(4))
    }
}
