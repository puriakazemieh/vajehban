package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.common.model.DailyStats
import com.kazemieh.vajehban.domain.usecase.activityWindow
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
}
