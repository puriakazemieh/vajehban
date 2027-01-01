package com.kazemieh.vajehban.feature.review.ui

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.Word
import com.kazemieh.vajehban.common.model.WordWithCard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlaybackTest {
    @Test
    fun timedNightEndsAtFiveMinutesWithoutChangingRecordedGrades() {
        val session = ReviewState(mode = "night", promotedCount = 2, againCount = 1)
        val before = session.countDownNight(299)
        assertFalse(before.isDone)
        assertEquals(1, before.nightRemainingSeconds)
        val finished = before.countDownNight(300)
        assertTrue(finished.isDone)
        assertTrue(finished.nightExpired)
        assertEquals(2, finished.promotedCount)
        assertEquals(1, finished.againCount)
        assertEquals(finished, finished.countDownNight(360))
    }

    @Test
    fun onlyCountsActualBoxChangesAndExcludesBagCards() {
        val result = ReviewState().countMove(1, 2).countMove(4, 1)
            .countMove(5, 5).countMove(1, 1).countMove(1, null)
        assertEquals(1, result.movedUp)
        assertEquals(1, result.movedBack)
        assertEquals(2, result.unchanged)
    }

    @Test
    fun listeningDoesNotCountAsAnAnswerAndStopsAtTheEnd() {
        val queue = (1L..2L).map { WordWithCard(Word(it, "Tag", "روز"), LeitnerCardSnapshot(it)) }
        val start = ReviewState(queue = queue, handsFreePlaying = true, isFlipped = true)
        assertFalse(start.automaticGrade)
        val next = start.advancePlayback()
        assertTrue(next.handsFreePlaying)
        assertFalse(next.isFlipped)
        assertEquals(2L, next.currentItem?.word?.id)
        val end = next.advancePlayback()
        assertTrue(end.isDone)
        assertFalse(end.handsFreePlaying)
        assertEquals(0, end.promotedCount)
        assertEquals(0, end.againCount)
        assertEquals(queue, end.queue)
    }
}
