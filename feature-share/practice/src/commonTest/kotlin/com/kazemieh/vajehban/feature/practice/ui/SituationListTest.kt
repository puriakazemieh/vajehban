package com.kazemieh.vajehban.feature.practice.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SituationListTest {
    @Test
    fun regionalPacksCoverBothCountriesAndSearchBothForms() {
        assertEquals(10, regionalPacks.size)
        assertEquals(50, regionalPacks.filter { it.id.startsWith("regional_at_") }.sumOf { it.words.size })
        assertEquals(50, regionalPacks.filter { it.id.startsWith("regional_ch_") }.sumOf { it.words.size })
        assertEquals(100, regionalPacks.flatMap { it.comparisonForms.keys }.distinct().size)
        assertEquals("das Fahrrad", situationList(false, null, "Fahrrad", regional = true)
            .single().comparisonForms["Velo"])
        assertEquals("اتریش · میوه و سبزی", situationList(false, null, "زردآلو", regional = true).single().title)
        assertEquals("der Januar", situationList(false, null, "Jaenner", regional = true)
            .single().comparisonForms["Jänner"])
    }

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
    fun professionalPacksAreSeparateAndSearchableByWordOrGoal() {
        val packs = situationList(false, null, "", workplace = true)
        assertEquals(8, packs.size)
        assertEquals(40, packs.flatMap { it.words }.map { it.first }.distinct().size)
        assertTrue(packs.all { it.phrases.size == 30 })
        assertEquals(240, packs.flatMap { it.phrases }.map { it.first }.distinct().size)
        assertEquals("work_logistics", situationList(false, null, "die Lieferung annehmen", workplace = true).single().id)
        assertEquals("work_logistics", situationList(false, null, "Lieferschein", workplace = true).single().id)
        assertEquals("work_it", situationList(false, null, "پیگیری درخواست", workplace = true).single().id)
        assertTrue(situationList(false, null, "Lieferschein").isEmpty())
    }

    @Test
    fun migrationKeepsAllTopicsAndEnoughDistinctOptions() {
        val packs = situationList(false, "A1", "")
        assertEquals(PracticeCatalog.situationPacks.toSet(), packs.toSet())
        assertEquals(listOf("sp_auslaender", "sp_doctor", "sp_housing", "sp_job", "sp_bank"), packs.take(5).map { it.id })
        assertEquals(packs.size, packs.distinctBy { it.id }.size)
        assertTrue(packs.all { it.words.distinctBy { word -> word.second }.size >= 3 })
    }
}
