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
}
