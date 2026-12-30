package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeModeTest {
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
