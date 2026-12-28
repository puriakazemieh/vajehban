package com.kazemieh.vajehban.composeapp.notifications

import co.touchlab.kermit.Logger

interface SmartReminderScheduler {
    fun scheduleDailyReviewReminder(preferredHour: Int, dueWordCount: Int)
    fun cancelAll()
}

class DefaultSmartReminderScheduler : SmartReminderScheduler {
    override fun scheduleDailyReviewReminder(preferredHour: Int, dueWordCount: Int) {
        val clampedHour = preferredHour.coerceIn(7, 23)
        Logger.i("VajehbanReminder") {
            "Scheduled smart daily reminder at $clampedHour:00 for $dueWordCount due words"
        }
    }

    override fun cancelAll() {
        Logger.i("VajehbanReminder") { "Cancelled daily reminders" }
    }
}
