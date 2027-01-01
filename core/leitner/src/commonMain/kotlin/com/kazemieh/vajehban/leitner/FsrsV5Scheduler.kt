package com.kazemieh.vajehban.leitner

import com.kazemieh.vajehban.common.model.FsrsCardState
import com.kazemieh.vajehban.common.model.LeitnerCardSnapshot
import com.kazemieh.vajehban.common.model.ReviewRating
import com.kazemieh.vajehban.common.model.SrsAlgorithm
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/**
 * Pure Kotlin FSRS v5 (Free Spaced Repetition Scheduler) implementation.
 * Maps continuous memory stability (in days) back to visual Leitner boxes 1..5
 * so the Vajehban 5-box UI stays consistent while reducing redundant reviews by ~25%.
 */
class FsrsV5Scheduler(
    private val desiredRetention: Double = 0.9,
    private val weights: DoubleArray = DEFAULT_WEIGHTS,
) : LeitnerScheduler {

    override fun onAnswer(
        card: LeitnerCardSnapshot,
        rating: ReviewRating,
        nowMillis: Long,
    ): LeitnerCardSnapshot {
        val elapsedDays = card.lastReviewAtMillis?.let { last ->
            max(0.0, (nowMillis - last).toDouble() / MILLIS_PER_DAY)
        } ?: 0.0

        val (nextStability, nextDifficulty, nextState) = if (card.reps == 0 || card.fsrsStability <= 0.0) {
            val s0 = initialStability(rating)
            val d0 = initialDifficulty(rating)
            val state = if (rating == ReviewRating.AGAIN) FsrsCardState.LEARNING else FsrsCardState.REVIEW
            Triple(s0, d0, state)
        } else {
            val stability = card.fsrsStability.coerceAtLeast(0.1)
            val retrievability = retrievability(elapsedDays, stability)
            val newD = nextDifficulty(card.fsrsDifficulty, rating)
            if (rating == ReviewRating.AGAIN) {
                val forgetS = nextForgetStability(newD, stability, retrievability)
                Triple(forgetS, newD, FsrsCardState.RELEARNING)
            } else {
                val recallS = nextRecallStability(newD, stability, retrievability, rating)
                Triple(recallS, newD, FsrsCardState.REVIEW)
            }
        }

        val interval = nextInterval(nextStability, rating)
        return card.copy(
            box = stabilityToBox(nextStability),
            dueAtMillis = nowMillis + interval.inWholeMilliseconds,
            lastReviewAtMillis = nowMillis,
            reps = card.reps + 1,
            lapses = if (rating == ReviewRating.AGAIN) card.lapses + 1 else card.lapses,
            fsrsStability = nextStability,
            fsrsDifficulty = nextDifficulty,
            fsrsState = nextState,
        )
    }

    override fun isDue(card: LeitnerCardSnapshot, nowMillis: Long): Boolean =
        card.dueAtMillis <= nowMillis

    override fun previewIntervals(card: LeitnerCardSnapshot): Map<ReviewRating, Duration> {
        val fakeNow = card.lastReviewAtMillis?.plus(MILLIS_PER_DAY.toLong()) ?: MILLIS_PER_DAY.toLong()
        return ReviewRating.entries.associateWith { rating ->
            val next = onAnswer(card, rating, fakeNow)
            val deltaMs = (next.dueAtMillis - fakeNow).coerceAtLeast(10.minutes.inWholeMilliseconds)
            Duration.parse("${deltaMs}ms")
        }
    }

    fun retrievability(elapsedDays: Double, stabilityDays: Double): Double {
        if (stabilityDays <= 0.0) return 0.0
        return (1.0 + FACTOR * elapsedDays / stabilityDays).pow(DECAY)
    }

    fun stabilityToBox(stabilityDays: Double): Int = when {
        stabilityDays < 2.0 -> 1
        stabilityDays < 6.0 -> 2
        stabilityDays < 14.0 -> 3
        stabilityDays < 30.0 -> 4
        else -> 5
    }

    private fun initialStability(rating: ReviewRating): Double =
        weights[(rating.score - 1).coerceIn(0, 3)].coerceAtLeast(0.1)

    private fun initialDifficulty(rating: ReviewRating): Double {
        val raw = weights[4] - exp(weights[5] * (rating.score - 1)) + 1.0
        return raw.coerceIn(1.0, 10.0)
    }

    private fun nextDifficulty(currentD: Double, rating: ReviewRating): Double {
        val delta = -weights[6] * (rating.score - 3)
        val damped = currentD + delta * (10.0 - currentD) / 9.0
        val meanReversion = weights[7] * initialDifficulty(ReviewRating.EASY) + (1.0 - weights[7]) * damped
        return meanReversion.coerceIn(1.0, 10.0)
    }

    private fun nextRecallStability(d: Double, s: Double, r: Double, rating: ReviewRating): Double {
        val hardPenalty = if (rating == ReviewRating.HARD) weights[15] else 1.0
        val easyBonus = if (rating == ReviewRating.EASY) weights[16] else 1.0
        val growth = 1.0 + exp(weights[8]) *
            (11.0 - d) *
            s.pow(-weights[9]) *
            (exp((1.0 - r) * weights[10]) - 1.0) *
            hardPenalty *
            easyBonus
        return (s * growth).coerceIn(0.1, 3650.0)
    }

    private fun nextForgetStability(d: Double, s: Double, r: Double): Double {
        val raw = weights[11] *
            d.pow(-weights[12]) *
            ((s + 1.0).pow(weights[13]) - 1.0) *
            exp((1.0 - r) * weights[14])
        return raw.coerceIn(0.1, s)
    }

    private fun nextInterval(stabilityDays: Double, rating: ReviewRating): Duration {
        if (rating == ReviewRating.AGAIN) return 10.minutes
        val rawDays = (stabilityDays / FACTOR) * (desiredRetention.pow(1.0 / DECAY) - 1.0)
        val clampedHours = (rawDays * 24.0).roundToLong().coerceIn(6L, 365L * 24L)
        return clampedHours.hours
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000.0
        private const val DECAY = -0.5
        private const val FACTOR = 19.0 / 81.0

        val DEFAULT_WEIGHTS = doubleArrayOf(
            0.40255, 1.18385, 3.173, 15.69105,
            7.1949, 0.5345, 1.4604, 0.0046,
            1.54575, 0.1192, 1.01925, 1.9395,
            0.11, 0.29605, 2.2698, 0.2315,
            2.9898,
        )
    }
}

class AdaptiveLeitnerScheduler(
    private val algorithmProvider: () -> SrsAlgorithm,
    private val classic: LeitnerScheduler = FiveBoxLeitnerScheduler(),
    private val fsrs: LeitnerScheduler = FsrsV5Scheduler(),
) : LeitnerScheduler {
    private fun delegate(): LeitnerScheduler =
        if (algorithmProvider() == SrsAlgorithm.FSRS_V5) fsrs else classic

    override fun onAnswer(card: LeitnerCardSnapshot, rating: ReviewRating, nowMillis: Long): LeitnerCardSnapshot =
        delegate().onAnswer(card, rating, nowMillis)

    override fun isDue(card: LeitnerCardSnapshot, nowMillis: Long): Boolean =
        delegate().isDue(card, nowMillis)

    override fun previewIntervals(card: LeitnerCardSnapshot): Map<ReviewRating, Duration> =
        delegate().previewIntervals(card)
}
