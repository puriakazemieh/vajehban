package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LessonPreferencesTest {
    @Test
    fun subtitlesKeepPreviousDefaultAndPersistChanges() {
        val storage = MapSettings()
        val prefs = VajehbanPreferences(storage)
        assertTrue(prefs.snapshot.value.videoTranslation)
        prefs.update { it.copy(videoTranslation = false) }
        assertEquals(false, VajehbanPreferences(storage).snapshot.value.videoTranslation)
    }

    @Test
    fun courseBookmarksAreSeparateFromLessonsAndSubscription() {
        val storage = MapSettings()
        val prefs = VajehbanPreferences(storage)
        val subscribed = prefs.snapshot.value.isProSubscriber
        prefs.toggleSavedCourse("c1")
        prefs.toggleSavedCourse("c2")
        prefs.toggleSavedCourse("c1")
        val restored = VajehbanPreferences(storage)
        assertEquals(setOf("c2"), restored.savedCourseIds())
        assertTrue(restored.savedLessonIds().isEmpty())
        assertEquals(subscribed, restored.snapshot.value.isProSubscriber)
    }


    @Test
    fun savedLessonsSurviveRestartAndDoNotMarkLessonsComplete() {
        val storage = MapSettings()
        val preferences = VajehbanPreferences(storage)
        preferences.toggleBookmark(101)
        preferences.toggleSavedLesson(101)
        val restored = VajehbanPreferences(storage)
        assertEquals(setOf(101L), restored.savedLessonIds())
        assertTrue(restored.completedLessons().isEmpty())
        assertTrue(restored.toggleSavedLesson(101).isEmpty())
        assertTrue(VajehbanPreferences(storage).savedLessonIds().isEmpty())
        assertEquals(setOf(101L), restored.bookmarkedEntryIds())
    }


    @Test
    fun isolatesChaptersReadersAndCompletedLessonsAcrossRestarts() {
        val storage = MapSettings()
        val p = VajehbanPreferences(storage)
        p.passedPlacement = true
        p.markLessonComplete(10)
        p.markLessonComplete(10)
        p.saveChapterIndex("abc", 3)
        p.saveReaderPosition(10, 290)
        p.saveReaderSection(-5, 3)
        val restored = VajehbanPreferences(storage)
        assertTrue(restored.passedPlacement)
        assertEquals(setOf(10L), restored.completedLessons())
        assertEquals(3, restored.chapterIndex("abc"))
        assertEquals(0, restored.chapterIndex("other"))
        assertEquals(290, restored.readerPosition(10))
        assertEquals(3, restored.readerSection(-5))
        assertEquals(0, restored.readerSection(5))
        assertEquals(0, restored.readerPosition(11))
    }
}
