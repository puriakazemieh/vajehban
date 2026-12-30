package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LessonPreferencesTest {
    @Test
    fun isolatesChaptersReadersAndCompletedLessonsAcrossRestarts() {
        val storage = MapSettings()
        val p = VajehbanPreferences(storage)
        p.passedPlacement = true
        p.markLessonComplete(10)
        p.markLessonComplete(10)
        p.saveChapterIndex("abc", 3)
        p.saveReaderPosition(10, 290)
        val restored = VajehbanPreferences(storage)
        assertTrue(restored.passedPlacement)
        assertEquals(setOf(10L), restored.completedLessons())
        assertEquals(3, restored.chapterIndex("abc"))
        assertEquals(0, restored.chapterIndex("other"))
        assertEquals(290, restored.readerPosition(10))
        assertEquals(0, restored.readerPosition(11))
    }
}
