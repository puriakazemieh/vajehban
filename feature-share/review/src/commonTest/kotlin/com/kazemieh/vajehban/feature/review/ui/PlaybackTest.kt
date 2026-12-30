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
