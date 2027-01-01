package com.kazemieh.vajehban

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kazemieh.vajehban.common.toFa
import kotlinx.coroutines.CancellationException
import com.kazemieh.vajehban.domain.repository.StatsRepository
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.context.GlobalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReviewAlarm : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val koin = GlobalContext.get()
        val preferences = koin.get<VajehbanPreferences>()
        val prefs = preferences.snapshot.value
        refresh(context)
        if (intent.action == WEEKLY) {
            if (prefs.weeklyReportNotification && prefs.notificationsEnabled) deliverWeekly(context, preferences)
            return
        }
        if (intent.action != ACTION || !prefs.reminderConfigured || !prefs.notificationsEnabled) return

        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                CHANNEL, context.getString(R.string.alarm_channel), NotificationManager.IMPORTANCE_DEFAULT,
            ))
        }
        notify(context, manager, 1, R.string.alarm_title, R.string.alarm_text, "review")
        val dates = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
        val day = Calendar.getInstance()
        if (prefs.remindLessons && preferences.lastLessonDate != dates.format(day.time)) {
            notify(context, manager, 2, R.string.alarm_lesson_title, R.string.alarm_lesson_text, "lesson")
        }
        if (prefs.remindStreak) {
            day.add(Calendar.DAY_OF_MONTH, -1)
            val yesterday = dates.format(day.time)
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val streak = withTimeoutOrNull(4_000) { koin.get<StatsRepository>().observeStreak().first() }
                    if (streak != null && streak.current > 0 && streak.lastActiveDate == yesterday) {
                        notify(context, manager, 3, R.string.alarm_streak_title, R.string.alarm_streak_text, "streak")
                    }
                } finally {
                    pending.finish()
                }
            }
        }
    }

    private fun deliverWeekly(context: Context, preferences: VajehbanPreferences) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        val date = com.kazemieh.vajehban.domain.usecase.activityDate()
        val anchor = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, -(get(Calendar.DAY_OF_WEEK) % 7))
        }
        val week = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(anchor.time)
        if (preferences.lastWeeklyReport == week) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val rows = withTimeoutOrNull(4_000) {
                    GlobalContext.get().get<StatsRepository>().observeRecentDailyStats(7).first()
                } ?: return@launch
                val days = com.kazemieh.vajehban.domain.usecase.activityWindow(rows, 7, date)
                if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(
                    WEEKLY_CHANNEL, context.getString(R.string.weekly_title), NotificationManager.IMPORTANCE_DEFAULT,
                ))
                val launch = PendingIntent.getActivity(context, 4, Intent(context, MainActivity::class.java)
                    .setAction(OPEN).putExtra(DESTINATION, "weekly")
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val report = NotificationCompat.Builder(context, WEEKLY_CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(context.getString(R.string.weekly_title))
                    .setContentText(context.getString(R.string.weekly_summary, days.sumOf { it.xp }.toFa(), days.sumOf { it.reviewCount }.toFa()))
                    .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                    .setContentIntent(launch).setAutoCancel(true).build()
                if (preferences.snapshot.value.weeklyReportNotification && preferences.snapshot.value.notificationsEnabled &&
                    preferences.lastWeeklyReport != week) {
                    manager.notify(4, report)
                    preferences.lastWeeklyReport = week
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Either notification permission or the local report may be unavailable.
            } finally {
                pending.finish()
            }
        }
    }

    private fun notify(context: Context, manager: NotificationManager, id: Int, title: Int, text: Int, destination: String) {
        val launch = PendingIntent.getActivity(context, id,
            Intent(context, MainActivity::class.java)
                .setAction(OPEN).putExtra(DESTINATION, destination)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val message = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(title))
            .setContentText(context.getString(text))
            .setContentIntent(launch).setAutoCancel(true).build()
        try {
            manager.notify(id, message)
        } catch (_: SecurityException) {
            // Notification access can change after the system check.
        }
    }

    companion object {
        private const val ACTION = "com.kazemieh.vajehban.REVIEW_ALARM"
        private const val CHANNEL = "daily_reviews"
        private const val WEEKLY = "com.kazemieh.vajehban.WEEKLY_REPORT"
        private const val WEEKLY_CHANNEL = "weekly_reports"
        const val OPEN = "com.kazemieh.vajehban.OPEN_REMINDER"
        const val DESTINATION = "reminder_destination"

        fun refresh(context: Context) {
            val prefs = GlobalContext.get().get<VajehbanPreferences>().snapshot.value
            val alarms = context.getSystemService(AlarmManager::class.java)
            val operation = PendingIntent.getBroadcast(context, 0,
                Intent(context, ReviewAlarm::class.java).setAction(ACTION), PendingIntent.FLAG_IMMUTABLE)
            alarms.cancel(operation)
            val weeklyOperation = PendingIntent.getBroadcast(context, 4,
                Intent(context, ReviewAlarm::class.java).setAction(WEEKLY), PendingIntent.FLAG_IMMUTABLE)
            alarms.cancel(weeklyOperation)
            if (!prefs.notificationsEnabled ||
                !context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) return
            val now = System.currentTimeMillis()
            if (prefs.weeklyReportNotification) {
                val weekly = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_MONTH, (7 - get(Calendar.DAY_OF_WEEK) % 7) % 7)
                    set(Calendar.HOUR_OF_DAY, 19)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= now) add(Calendar.DAY_OF_MONTH, 7)
                }
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, weekly.timeInMillis, weeklyOperation)
            }
            if (!prefs.reminderConfigured) return
            val next = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, prefs.reminderMinute / 60)
                set(Calendar.MINUTE, prefs.reminderMinute % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            repeat(8) {
                val saturdayFirst = next.get(Calendar.DAY_OF_WEEK) % 7
                if (next.timeInMillis > now && prefs.reminderDays and (1 shl saturdayFirst) != 0) {
                    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, operation)
                    return
                }
                next.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }
}
