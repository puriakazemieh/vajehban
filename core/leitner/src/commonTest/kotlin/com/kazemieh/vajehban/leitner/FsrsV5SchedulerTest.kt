package com.kazemieh.vajehban.leitner

import com.kazemieh.vajehban.common.model.FsrsCardState
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FsrsV5SchedulerTest {
    private val fsrs = FsrsV5Scheduler()
    private val dayMs = 86_400_000L

    @Test
    fun newCardSchedulesLongerIntervalForEasierRatings() {
        val card = LeitnerCardSnapshot(wordId = 1, box = 1, dueAtMillis = 0L)
        val now = 10 * dayMs
        val again = fsrs.onAnswer(card, ReviewRating.AGAIN, now)
        val hard = fsrs.onAnswer(card, ReviewRating.HARD, now)
        val good = fsrs.onAnswer(card, ReviewRating.GOOD, now)
        val easy = fsrs.onAnswer(card, ReviewRating.EASY, now)

        assertTrue(again.dueAtMillis < hard.dueAtMillis)
        assertTrue(hard.dueAtMillis < good.dueAtMillis)
        assertTrue(good.dueAtMillis < easy.dueAtMillis)
        assertEquals(FsrsCardState.LEARNING, again.fsrsState)
        assertEquals(FsrsCardState.REVIEW, good.fsrsState)
        assertEquals(1, again.lapses)
    }

    @Test
    fun repeatedGoodReviewsGrowStabilityAndPromoteBoxes() {
        var card = LeitnerCardSnapshot(wordId = 2, box = 1, dueAtMillis = 0L)
        var now = dayMs
        repeat(5) {
            card = fsrs.onAnswer(card, ReviewRating.GOOD, now)
            now = card.dueAtMillis
        }
        assertTrue(card.fsrsStability > 20.0, "Expected high stability, got ${card.fsrsStability}")
        assertTrue(card.box >= 4, "Expected box >= 4, got ${card.box}")
        assertEquals(5, card.reps)
    }

    @Test
    fun lapseDropsStabilityAndMarksRelearning() {
        val mature = LeitnerCardSnapshot(
            wordId = 3,
            box = 5,
            dueAtMillis = 40 * dayMs,
            lastReviewAtMillis = 10 * dayMs,
            reps = 6,
            fsrsStability = 35.0,
            fsrsDifficulty = 4.5,
            fsrsState = FsrsCardState.REVIEW,
        )
        val lapsed = fsrs.onAnswer(mature, ReviewRating.AGAIN, 45 * dayMs)
        assertEquals(FsrsCardState.RELEARNING, lapsed.fsrsState)
        assertTrue(lapsed.fsrsStability < mature.fsrsStability)
        assertEquals(1, lapsed.lapses)
    }

    @Test
    fun migratedSmallStabilityCanLapseEvenAfterClockMovesBack() {
        val now = 2 * dayMs
        val card = LeitnerCardSnapshot(wordId = 5, box = 1, dueAtMillis = now,
            lastReviewAtMillis = now + dayMs, reps = 1, fsrsStability = 0.02, fsrsState = FsrsCardState.REVIEW)

        val after = fsrs.onAnswer(card, ReviewRating.AGAIN, now)

        assertEquals(0.1, after.fsrsStability)
        assertEquals(FsrsCardState.RELEARNING, after.fsrsState)
        assertEquals(10 * 60_000L, after.dueAtMillis - now)
        assertTrue(!fsrs.isDue(after, after.dueAtMillis - 1))
        assertTrue(fsrs.isDue(after, after.dueAtMillis))
    }

    @Test
    fun stabilityBoxThresholdsAndMaximumIntervalAreInclusive() {
        listOf(2.0, 6.0, 14.0, 30.0).forEachIndexed { index, threshold ->
            assertEquals(index + 1, fsrs.stabilityToBox(threshold - 0.001))
            assertEquals(index + 2, fsrs.stabilityToBox(threshold))
        }
        val now = 500 * dayMs
        val card = LeitnerCardSnapshot(wordId = 6, box = 5, dueAtMillis = now,
            lastReviewAtMillis = dayMs, reps = 12, fsrsStability = 3_600.0, fsrsState = FsrsCardState.REVIEW)
        assertEquals(365 * dayMs, fsrs.onAnswer(card, ReviewRating.EASY, now).dueAtMillis - now)
    }

    @Test
    fun adaptiveSchedulerDelegatesBasedOnAlgorithmPreference() {
        var mode = SrsAlgorithm.LEITNER_5_BOX
        val adaptive = AdaptiveLeitnerScheduler(algorithmProvider = { mode })
        val card = LeitnerCardSnapshot(wordId = 4, box = 1, dueAtMillis = 0L)

        val classicRes = adaptive.onAnswer(card, ReviewRating.GOOD, dayMs)
        assertEquals(2, classicRes.box)
        assertEquals(0.0, classicRes.fsrsStability)

        mode = SrsAlgorithm.FSRS_V5
        val fsrsRes = adaptive.onAnswer(card, ReviewRating.GOOD, dayMs)
        assertTrue(fsrsRes.fsrsStability > 0.0)
    }
}
