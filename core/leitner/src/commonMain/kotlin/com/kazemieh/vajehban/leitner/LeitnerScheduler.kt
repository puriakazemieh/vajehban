package com.kazemieh.vajehban.leitner

import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.ReviewRating
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

interface LeitnerScheduler {
    fun onAnswer(card: LeitnerCardSnapshot, rating: ReviewRating, nowMillis: Long): LeitnerCardSnapshot
    fun isDue(card: LeitnerCardSnapshot, nowMillis: Long): Boolean
    fun previewIntervals(card: LeitnerCardSnapshot): Map<ReviewRating, Duration>
}

/**
 * Classic 5-Box Leitner scheduler matching Vajehban design handoff:
 * Box 1: 1 day, Box 2: 2 days, Box 3: 7 days, Box 4: 14 days, Box 5: 30 days.
 * Correct -> promotes box; Wrong (AGAIN) -> resets to Box 1 and increments lapses.
 */
class FiveBoxLeitnerScheduler(
    private val boxIntervals: List<Duration> = DEFAULT_INTERVALS,
) : LeitnerScheduler {

    init {
        require(boxIntervals.size == 5) { "FiveBoxLeitnerScheduler requires exactly 5 box intervals" }
    }

    override fun onAnswer(
        card: LeitnerCardSnapshot,
        rating: ReviewRating,
        nowMillis: Long,
    ): LeitnerCardSnapshot {
        val currentBox = card.box.coerceIn(1, 5)
        val nextBox = when (rating) {
            ReviewRating.AGAIN -> 1
            ReviewRating.HARD -> currentBox
            ReviewRating.GOOD -> (currentBox + 1).coerceAtMost(5)
            ReviewRating.EASY -> (currentBox + 2).coerceAtMost(5)
        }
        val interval = intervalFor(nextBox, rating)
        return card.copy(
            box = nextBox,
            dueAtMillis = nowMillis + interval.inWholeMilliseconds,
            lastReviewAtMillis = nowMillis,
            reps = card.reps + 1,
            lapses = if (rating == ReviewRating.AGAIN) card.lapses + 1 else card.lapses,
        )
    }

    override fun isDue(card: LeitnerCardSnapshot, nowMillis: Long): Boolean =
        card.dueAtMillis <= nowMillis

    override fun previewIntervals(card: LeitnerCardSnapshot): Map<ReviewRating, Duration> {
        val currentBox = card.box.coerceIn(1, 5)
        return mapOf(
            ReviewRating.AGAIN to intervalFor(1, ReviewRating.AGAIN),
            ReviewRating.HARD to intervalFor(currentBox, ReviewRating.HARD),
            ReviewRating.GOOD to intervalFor((currentBox + 1).coerceAtMost(5), ReviewRating.GOOD),
            ReviewRating.EASY to intervalFor((currentBox + 2).coerceAtMost(5), ReviewRating.EASY),
        )
    }

    private fun intervalFor(targetBox: Int, rating: ReviewRating): Duration = when (rating) {
        ReviewRating.AGAIN -> 12.hours
        ReviewRating.HARD -> boxIntervals[(targetBox - 1).coerceIn(0, 4)]
        ReviewRating.GOOD -> boxIntervals[(targetBox - 1).coerceIn(0, 4)]
        ReviewRating.EASY -> boxIntervals[(targetBox - 1).coerceIn(0, 4)]
    }

    companion object {
        val DEFAULT_INTERVALS: List<Duration> = listOf(1.days, 2.days, 7.days, 14.days, 30.days)
    }
}
