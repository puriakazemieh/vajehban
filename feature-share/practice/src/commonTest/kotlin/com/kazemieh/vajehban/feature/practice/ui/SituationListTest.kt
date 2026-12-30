package com.kazemieh.vajehban.feature.practice.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SituationListTest {
    @Test
    fun searchNormalizesBothTheTermAndTheTopic() {
        assertEquals("sp_hotel", situationList(true, "A1", "SCHLUESSEL").single().id)
        assertEquals("sp_cafe", situationList(true, "A1", "در كافه").single().id)
        assertEquals("sp_transit", situationList(true, "A2", "خريد‌بليت").single().id)
        assertTrue(situationList(true, "A2", "SCHLUESSEL").isEmpty())
    }

    @Test
    fun everydayPacksCanBeFilteredInBothLanguages() {
        assertEquals(dailyBands.keys, dailyTopics.keys)
        assertEquals("sp_transit", situationList(true, "A2", "خرید بلیت").single().id)
        assertEquals(dailyBands.keys.toList(), situationList(true, null, "").map { it.id })
        assertEquals("sp_hotel", situationList(true, "A1", " schlüssel ").single().id)
        assertTrue(situationList(true, "A2", "پذیرش").isEmpty())
        assertEquals("sp_transit", situationList(true, "A2", "سکوی قطار").single().id)
    }

    @Test
    fun migrationKeepsAllTopicsAndEnoughDistinctOptions() {
        val packs = situationList(false, "A1", "")
        assertEquals(PracticeCatalog.situationPacks, packs)
        assertEquals(packs.size, packs.distinctBy { it.id }.size)
        assertTrue(packs.all { it.words.distinctBy { word -> word.second }.size >= 3 })
    }
}
