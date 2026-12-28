package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.StreakInfo
import kotlinx.datetime.LocalDate

object StreakCalculator {
    /**
     * Updates a user's streak safely across midnight / calendar-day boundaries.
     * - Same day activity: keeps streak unchanged.
     * - Next day activity: increments streak and updates longest.
     * - Gap of exactly 1 missed day with an available Streak Freeze: consumes 1 freeze and preserves/increments streak.
     * - Larger gap (or no freeze available): resets current streak to 1.
     */
    fun recordActivity(
        current: StreakInfo,
        todayIso: String,
    ): StreakInfo {
        val today = runCatching { LocalDate.parse(todayIso) }.getOrNull()
            ?: return current.copy(current = current.current.coerceAtLeast(1), lastActiveDate = todayIso)

        val lastRaw = current.lastActiveDate
        if (lastRaw.isNullOrBlank()) {
            val next = if (current.current <= 0) 1 else current.current
            return current.copy(
                current = next,
                longest = maxOf(current.longest, next),
                lastActiveDate = todayIso,
            )
        }

        val last = runCatching { LocalDate.parse(lastRaw) }.getOrNull()
            ?: return current.copy(lastActiveDate = todayIso)

        val dayDiff = today.toEpochDays() - last.toEpochDays()
        return when {
            dayDiff <= 0L -> current // same day (or clock drift backward)
            dayDiff == 1L -> {
                val next = current.current + 1
                current.copy(
                    current = next,
                    longest = maxOf(current.longest, next),
                    lastActiveDate = todayIso,
                )
            }
            dayDiff == 2L && current.freezeCount > 0 -> {
                val next = current.current + 1
                current.copy(
                    current = next,
                    longest = maxOf(current.longest, next),
                    freezeCount = current.freezeCount - 1,
                    lastActiveDate = todayIso,
                )
            }
            else -> current.copy(
                current = 1,
                longest = maxOf(current.longest, 1),
                lastActiveDate = todayIso,
            )
        }
    }
}
