package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DictionaryPreferencesTest {
    @Test
    fun historyIsUniqueBoundedAndIndependentOfBookmarks() {
        val storage = MapSettings()
        val prefs = VajehbanPreferences(storage)
        assertTrue(prefs.recentEntryIds().isEmpty())
        assertTrue(prefs.bookmarkedEntryIds().isEmpty())
        (1L..8L).forEach { prefs.recordEntry(it) }
        prefs.recordEntry(4)
        prefs.toggleBookmark(7)
        val restored = VajehbanPreferences(storage)
        assertEquals(listOf(4L, 8L, 7L, 6L, 5L, 3L), restored.recentEntryIds())
        restored.clearHistory()
        assertTrue(prefs.recentEntryIds().isEmpty())
        assertEquals(setOf(7L), prefs.bookmarkedEntryIds())
        assertTrue(restored.toggleBookmark(7).isEmpty())
    }
}
