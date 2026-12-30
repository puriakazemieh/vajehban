package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.DailyStats
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun activityDate() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/** Calendar days, oldest first. Sparse storage must not compress days without activity. */
fun activityWindow(rows: List<DailyStats>, days: Int, today: LocalDate = activityDate()): List<DailyStats> {
    val byDate = rows.associateBy { it.date }
    return List(days) { index ->
        val date = today.minus(days - index - 1, DateTimeUnit.DAY).toString()
        byDate[date] ?: DailyStats(date)
    }
}
