package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.*

class BagResultTest {
    @Test fun zeroIsMeasuredAndMissingIsNot() {
        val storage = MapSettings()
        val preferences = VajehbanPreferences(storage)
        assertTrue(preferences.bagResult.value.isEmpty())
        val result = mapOf(BagTask.SPELLING to AnswerCount(0, 2), BagTask.LISTENING to AnswerCount(2, 2))
        preferences.saveBagResult(result)
        assertEquals(result, preferences.bagResult.value)
        assertEquals(result, VajehbanPreferences(storage).bagResult.value)
        assertNull(preferences.bagResult.value[BagTask.TRANSLATION])
    }

    @Test fun ignoreInvalidCountsAndUnknownKeys() {
        val storage = MapSettings()
        storage.putString("bag_result_v1", "UNKNOWN:0:1;GENDER:5:3;SPELLING:0:0;TRANSLATION:2:3;LISTENING:-1:4")
        assertEquals(mapOf(BagTask.TRANSLATION to AnswerCount(2, 3)), VajehbanPreferences(storage).bagResult.value)
    }

    @Test fun placementReadingIsRestoredIndependentlyOfTheBagExam() {
        val storage = MapSettings()
        val preferences = VajehbanPreferences(storage)
        assertNull(preferences.placementReading.value)
        val answers = AnswerCount(0, 2)
        preferences.savePlacementReading(answers)
        assertEquals(answers, preferences.placementReading.value)
        assertEquals(answers, VajehbanPreferences(storage).placementReading.value)
        assertTrue(preferences.bagResult.value.isEmpty())
    }
}
