package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.StreakInfo
import com.kazemieh.vajehban.domain.usecase.StreakCalculator
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakCalculatorTest {

    @Test
    fun sameDayAndConsecutiveDayRolloverWork() {
        val base = StreakInfo(current = 5, longest = 5, freezeCount = 1, lastActiveDate = "2026-12-27")
        val sameDay = StreakCalculator.recordActivity(base, "2026-12-27")
        assertEquals(5, sameDay.current)
        assertEquals(1, sameDay.freezeCount)

        val nextDay = StreakCalculator.recordActivity(base, "2026-12-28")
        assertEquals(6, nextDay.current)
        assertEquals(6, nextDay.longest)
        assertEquals("2026-12-28", nextDay.lastActiveDate)
    }

    @Test
    fun missedOneDayConsumesFreezeAndPreservesStreak() {
        val base = StreakInfo(current = 10, longest = 10, freezeCount = 1, lastActiveDate = "2026-12-26")
        val afterFreeze = StreakCalculator.recordActivity(base, "2026-12-28")
        assertEquals(11, afterFreeze.current)
        assertEquals(11, afterFreeze.longest)
        assertEquals(0, afterFreeze.freezeCount)
        assertEquals("2026-12-28", afterFreeze.lastActiveDate)
    }

    @Test
    fun missedDayWithoutFreezeOrLargerGapResetsStreak() {
        val noFreeze = StreakInfo(current = 10, longest = 12, freezeCount = 0, lastActiveDate = "2026-12-26")
        val reset1 = StreakCalculator.recordActivity(noFreeze, "2026-12-28")
        assertEquals(1, reset1.current)
        assertEquals(12, reset1.longest)

        val bigGap = StreakInfo(current = 10, longest = 12, freezeCount = 2, lastActiveDate = "2026-12-20")
        val reset2 = StreakCalculator.recordActivity(bigGap, "2026-12-28")
        assertEquals(1, reset2.current)
        assertEquals(2, reset2.freezeCount)
    }
}
