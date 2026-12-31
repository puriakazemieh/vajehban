package com.kazemieh.vajehban.feature.stats.ui

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class StudyCalendarTest {
    @Test fun nowruzAndLeapDay() {
        assertEquals(CalendarCell(1403, 1, 1, 4), calendarCell(LocalDate(2024, 3, 20)))
        assertEquals(CalendarCell(1403, 12, 30, 5), calendarCell(LocalDate(2025, 3, 20)))
        assertEquals(CalendarCell(1404, 1, 1, 6), calendarCell(LocalDate(2025, 3, 21)))
        assertEquals(CalendarCell(1405, 1, 1, 0), calendarCell(LocalDate(2026, 3, 21)))
        assertEquals(CalendarCell(1399, 12, 30, 0), calendarCell(LocalDate(2021, 3, 20)))
    }

    @Test
    fun monthLayoutIncludesDaysOutsideHistory() {
        assertEquals(CalendarMonth(4, 31), calendarMonth(LocalDate(2024, 3, 28)))
        assertEquals(29, calendarMonth(LocalDate(2024, 3, 19)).dayCount)
        assertEquals(30, calendarMonth(LocalDate(2025, 3, 20)).dayCount)
        assertEquals(28, calendarMonth(LocalDate(1800, 2, 12)).dayCount)
    }
}
