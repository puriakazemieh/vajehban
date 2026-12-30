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

enum class ActivityPeriod { Week, Month, Year }

data class ActivityBucket(val from: String, val to: String, val points: Long)

/** Uses a calendar-filled history. Year shows the current month and eleven preceding months. */
fun activityRange(history: List<DailyStats>, period: ActivityPeriod): List<DailyStats> = when (period) {
    ActivityPeriod.Week -> history.takeLast(7)
    ActivityPeriod.Month -> history.takeLast(30)
    ActivityPeriod.Year -> {
        val months = history.map { it.date.take(7) }.distinct().takeLast(12).toSet()
        history.filter { it.date.take(7) in months }
    }
}

fun activityBars(history: List<DailyStats>, period: ActivityPeriod): List<ActivityBucket> {
    val rows = activityRange(history, period)
    val groups = when (period) {
        ActivityPeriod.Week -> rows.chunked(1)
        ActivityPeriod.Month -> rows.chunked(5)
        ActivityPeriod.Year -> rows.groupBy { it.date.take(7) }.values
    }
    return groups.map { group ->
        ActivityBucket(group.first().date, group.last().date, group.sumOf { it.xp.toLong() })
    }
}
