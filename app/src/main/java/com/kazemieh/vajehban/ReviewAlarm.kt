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
import com.kazemieh.vajehban.preferences.VajehbanPreferences
import org.koin.core.context.GlobalContext
import java.util.Calendar

class ReviewAlarm : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = GlobalContext.get().get<VajehbanPreferences>().snapshot.value
        if (intent.action == ACTION && prefs.reminderConfigured && prefs.notificationsEnabled) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(NotificationChannel(
                    CHANNEL, context.getString(R.string.alarm_title), NotificationManager.IMPORTANCE_DEFAULT,
                ))
            }
            if (manager.areNotificationsEnabled()) {
                val launch = PendingIntent.getActivity(context, 0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE)
                val message = NotificationCompat.Builder(context, CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(context.getString(R.string.alarm_title))
                    .setContentText(context.getString(R.string.alarm_text))
                    .setContentIntent(launch).setAutoCancel(true).build()
                try {
                    manager.notify(1, message)
                } catch (_: SecurityException) {
                    // Android can revoke notification access between checking and posting.
                }
            }
        }
        refresh(context)
    }

    companion object {
        private const val ACTION = "com.kazemieh.vajehban.REVIEW_ALARM"
        private const val CHANNEL = "daily_reviews"

        fun refresh(context: Context) {
            val prefs = GlobalContext.get().get<VajehbanPreferences>().snapshot.value
            val alarms = context.getSystemService(AlarmManager::class.java)
            val operation = PendingIntent.getBroadcast(context, 0,
                Intent(context, ReviewAlarm::class.java).setAction(ACTION), PendingIntent.FLAG_IMMUTABLE)
            alarms.cancel(operation)
            if (!prefs.reminderConfigured || !prefs.notificationsEnabled) return
            val now = System.currentTimeMillis()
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
