package com.kazemieh.vajehban.feature.stats.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

internal data class CalendarCell(val year: Int, val month: Int, val day: Int, val offset: Int)

// Borkowski's 33-year interval between the breaks at 1210 and 1635.
// https://www.astro.uni.torun.pl/~kb/Papers/EMP/PersianC-EMP.htm
// Keep the app's ISO keys intact. Outside this interval show the original calendar.
internal fun calendarCell(date: LocalDate): CalendarCell {
    val offset = (date.dayOfWeek.ordinal + 2) % 7
    val elapsed = LocalDate(2024, 3, 20).daysUntil(date)
    val cycles = elapsed.floorDiv(12053)
    var year = 1403 + cycles * 33
    var day = elapsed - cycles * 12053
    fun length(y: Int) = if ((y - 1210).mod(33) % 4 == 0 && (y - 1210).mod(33) != 32) 366 else 365

    while (day >= length(year)) {
        day -= length(year)
        year++
    }
    return when {
        year !in 1210..1634 -> CalendarCell(date.year, date.month.ordinal + 1, date.day, offset)
        day < 186 -> CalendarCell(year, day / 31 + 1, day % 31 + 1, offset)
        else -> CalendarCell(year, (day - 186) / 30 + 7, (day - 186) % 30 + 1, offset)
    }
}

internal data class CalendarMonth(val offset: Int, val dayCount: Int)

internal fun calendarMonth(date: LocalDate): CalendarMonth {
    val first = date.toEpochDays() - calendarCell(date).day + 1
    val offset = calendarCell(LocalDate.fromEpochDays(first)).offset
    val count = (28..30).firstOrNull { days ->
        calendarCell(LocalDate.fromEpochDays(first + days)).day == 1
    } ?: 31
    return CalendarMonth(offset, count)
}
