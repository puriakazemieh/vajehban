package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.domain.usecase.*
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityWindowTest {
    @Test
    fun fillsMissingDaysAcrossYearBoundary() {
        val history = listOf(DailyStats("2027-01-02", xp = 5), DailyStats("2026-12-31", xp = 30))
        val days = activityWindow(history, 4, LocalDate(2027, 1, 2))
        assertEquals(listOf(0, 30, 0, 5), days.map { it.xp })
        assertEquals("2026-12-30", days.first().date)
    }

    @Test
    fun monthlyGroupsKeepLeapDayAndExcludeTheThirteenthMonth() {
        val rows = listOf(DailyStats("2023-03-31", xp = 8), DailyStats("2024-02-29", xp = 5),
            DailyStats("2024-03-31", xp = 9))
        val days = activityWindow(rows, 366, LocalDate(2024, 3, 31))
        val bars = activityBars(days, ActivityPeriod.Year)
        assertEquals(12, bars.size)
        assertEquals("2023-04-01", bars.first().from)
        assertEquals(14L, bars.sumOf { it.points })
        assertEquals(5L, bars[10].points)
    }

    @Test
    fun fiveDayGroupsPreserveEmptyIntervals() {
        val rows = activityWindow(listOf(DailyStats("2026-12-31", xp = 9)), 31, LocalDate(2027, 1, 1))
        assertEquals(listOf(0L, 0L, 0L, 0L, 0L, 9L), activityBars(rows, ActivityPeriod.Month).map { it.points })
        assertEquals(7, activityBars(rows, ActivityPeriod.Week).size)
    }
}
