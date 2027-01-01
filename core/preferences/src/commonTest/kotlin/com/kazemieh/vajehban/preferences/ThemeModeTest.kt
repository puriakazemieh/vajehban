package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeModeTest {
    @Test
    fun planHistorySeparatesTasksAndKeepsEarlierWeekWhenCurrentCompletionIsRemoved() {
        val storage = MapSettings()
        val preferences = VajehbanPreferences(storage)
        preferences.setPlanCompletion("Travel", 0, "listeningCard", "2026-01-03", "2026-01-04")
        preferences.setPlanCompletion("Travel", 0, "listeningCard", "2026-01-10", "2026-01-11")
        preferences.setPlanCompletion("Travel", 0, "listeningCard", "2026-01-10", null)
        val restored = VajehbanPreferences(storage)

        assertEquals(mapOf("2026-01-03" to "2026-01-04"), restored.planCompletions("Travel", 0, "listeningCard"))
        assertTrue(restored.planCompletions("Travel", 1, "listeningCard").isEmpty())
        assertTrue(restored.planCompletions("Migration", 0, "listeningCard").isEmpty())
    }

    @Test
    fun scheduledThemeUsesLocalMinutesAcrossMidnightAndRestarts() {
        val store = MapSettings()
        val night = NightSchedule(true, 18 * 60, 7 * 60)
        VajehbanPreferences(store).update { it.copy(night = night) }
        val restored = VajehbanPreferences(store).snapshot.value.night
        assertEquals(night, restored)
        assertFalse(restored.darkAt(1079, true))
        assertTrue(restored.darkAt(1080, false))
        assertTrue(restored.darkAt(0, false))
        assertFalse(restored.darkAt(420, true))
        assertTrue(NightSchedule(true, 60, 120).darkAt(119, false))
        assertFalse(NightSchedule(true, 60, 120).darkAt(120, true))
        assertTrue(NightSchedule().darkAt(0, true))
        store.putInt("night_start", 420)
        assertFalse(VajehbanPreferences(store).snapshot.value.night.enabled)
    }

    @Test
    fun freshInstallFollowsSystemAcrossUnrelatedUpdates() {
        val store = MapSettings()
        VajehbanPreferences(store).update { it.copy(dailyGoal = 80) }
        val mode = VajehbanPreferences(store).snapshot.value.themeMode
        assertEquals(ThemeMode.System, mode)
        assertTrue(mode.isDark(true))
        assertFalse(mode.isDark(false))
        assertFalse(store.hasKey("dark_theme"))
    }

    @Test
    fun explicitFalseAndTrueMigrateOnce() {
        for (dark in listOf(false, true)) {
            val store = MapSettings()
            store.putBoolean("dark_theme", dark)
            val prefs = VajehbanPreferences(store)
            val expected = if (dark) ThemeMode.Dark else ThemeMode.Light
            assertEquals(expected.name, store.getStringOrNull("theme_mode"))
            assertEquals(dark, prefs.snapshot.value.themeMode.isDark(!dark))
            for (mode in ThemeMode.entries) {
                prefs.update { it.copy(themeMode = mode) }
                assertEquals(mode, VajehbanPreferences(store).snapshot.value.themeMode)
            }
        }
    }
}
