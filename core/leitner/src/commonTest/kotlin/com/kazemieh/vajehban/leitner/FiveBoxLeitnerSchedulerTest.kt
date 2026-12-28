package com.kazemieh.vajehban.leitner

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.ReviewRating
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class FiveBoxLeitnerSchedulerTest {
    private val scheduler = FiveBoxLeitnerScheduler()
    private val now = 1_700_000_000_000L

    @Test
    fun goodAnswerPromotesBoxAndCapsAtFive() {
        var card = LeitnerCardSnapshot(wordId = 1, box = 1, dueAtMillis = now)
        card = scheduler.onAnswer(card, ReviewRating.GOOD, now)
        assertEquals(2, card.box)
        assertEquals(now + 2.days.inWholeMilliseconds, card.dueAtMillis)
        assertEquals(1, card.reps)
        assertEquals(0, card.lapses)

        val box5 = scheduler.onAnswer(card.copy(box = 5), ReviewRating.GOOD, now)
        assertEquals(5, box5.box)
        assertEquals(now + 30.days.inWholeMilliseconds, box5.dueAtMillis)
    }

    @Test
    fun againResetsToBoxOneAndIncrementsLapses() {
        val card = LeitnerCardSnapshot(wordId = 2, box = 4, dueAtMillis = now, reps = 5, lapses = 1)
        val updated = scheduler.onAnswer(card, ReviewRating.AGAIN, now)
        assertEquals(1, updated.box)
        assertEquals(2, updated.lapses)
        assertEquals(6, updated.reps)
        assertEquals(now + 12.hours.inWholeMilliseconds, updated.dueAtMillis)
    }

    @Test
    fun easyJumpsTwoBoxesAndHardKeepsSameBox() {
        val card = LeitnerCardSnapshot(wordId = 3, box = 2, dueAtMillis = now)
        val easy = scheduler.onAnswer(card, ReviewRating.EASY, now)
        assertEquals(4, easy.box)
        assertEquals(now + 14.days.inWholeMilliseconds, easy.dueAtMillis)

        val hard = scheduler.onAnswer(card, ReviewRating.HARD, now)
        assertEquals(2, hard.box)
        assertEquals(now + 2.days.inWholeMilliseconds, hard.dueAtMillis)
    }

    @Test
    fun isDueAndPreviewIntervalsAreAccurate() {
        val dueCard = LeitnerCardSnapshot(wordId = 4, box = 1, dueAtMillis = now - 1)
        val futureCard = LeitnerCardSnapshot(wordId = 5, box = 1, dueAtMillis = now + 1000)
        assertTrue(scheduler.isDue(dueCard, now))
        assertFalse(scheduler.isDue(futureCard, now))

        val previews = scheduler.previewIntervals(dueCard)
        assertEquals(12.hours, previews[ReviewRating.AGAIN])
        assertEquals(1.days, previews[ReviewRating.HARD])
        assertEquals(2.days, previews[ReviewRating.GOOD])
        assertEquals(7.days, previews[ReviewRating.EASY])
    }
}
