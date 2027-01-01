package com.kazemieh.vajehban.preferences

import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals

class ReviewPreferencesTest {
    @Test
    fun cardSelectionAndSettingsAreRestoredForTheirOwnMode() {
        val storage = MapSettings()
        val first = VajehbanPreferences(storage)
        first.saveReviewBehavior("smart", ReviewBehavior(speak = true, reverse = true))
        first.saveReviewBehavior("night", ReviewBehavior(dimNight = false, untimedNight = false))
        first.saveManagedCardSelection(ManagedCardSelection(query = "Abendzug", filter = "Due",
            boxes = setOf(1, 3), wordIds = setOf(42, 81)))

        val next = VajehbanPreferences(storage)
        assertEquals(ReviewBehavior(speak = true, reverse = true), next.reviewBehavior("smart"))
        assertEquals(ReviewBehavior(dimNight = false, untimedNight = false), next.reviewBehavior("night"))
        assertEquals(ManagedCardSelection("Abendzug", "Due", setOf(1, 3), setOf(42, 81)), next.managedCardSelection())
    }
}
