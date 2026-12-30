package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReminderPreferencesTest {
    @Test
    fun legacyFlagDoesNotScheduleWithoutExplicitConfiguration() {
        val storage = MapSettings()
        storage.putBoolean("notif_enabled", true)
        val prefs = VajehbanPreferences(storage)
        assertFalse(prefs.snapshot.value.reminderConfigured)
        prefs.update { it.copy(reminderConfigured = true, reminderMinute = 1155, reminderDays = 65) }
        prefs.update { it.copy(themeMode = ThemeMode.Dark) }
        val saved = VajehbanPreferences(storage).snapshot.value
        assertTrue(saved.reminderConfigured)
        assertEquals(1155, saved.reminderMinute)
        assertEquals(65, saved.reminderDays)
        assertTrue(saved.notificationsEnabled)
    }

    @Test
    fun invalidSavedValuesCannotScheduleOutsideDayOrEmptyWeek() {
        val storage = MapSettings()
        storage.putInt("reminder_minute", 2000)
        storage.putInt("reminder_days", 0)
        val saved = VajehbanPreferences(storage).snapshot.value
        assertEquals(1439, saved.reminderMinute)
        assertEquals(1, saved.reminderDays)
    }
}
