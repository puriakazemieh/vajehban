package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.domain.repository.StudyPackRepository
import com.kazemieh.vajehban.domain.usecase.LoadStudyPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OfflinePackTest {
    @Test fun bundledPackRequiresNoRemoteOrDatabase() {
        val source = BundledStudySource()
        val load = LoadStudyPack(StudyPackRepository { source.read() })
        val pack = load()
        val expectedUnits = (10001L..10010L) + (10101L..10110L) + (10201L..10210L) +
            (10301L..10310L) + (10401L..10410L) + (10501L..10510L)
        assertEquals(expectedUnits, pack.units.map { it.id })
        for (level in listOf("A1", "A2", "B1", "B2", "C1", "C2")) {
            assertEquals(50, pack.units.filter { it.level == level }.sumOf { it.lessons.size })
        }
        val weekend = pack.units.single { it.id == 10101L }
        assertEquals("A2", weekend.level)
        assertEquals((12010L..12014L).toList(), weekend.lessons.map { it.id })
        assertEquals(12, weekend.lessons.first().vocabToSave.distinct().size)
        assertEquals(60, weekend.lessons.sumOf { it.steps.size })
        for (step in weekend.lessons[3].steps) {
            assertEquals(step.options[step.correctIndex], step.tipFa)
        }
        val moving = pack.units.single { it.id == 10102L }
        assertEquals("A2", moving.level)
        assertEquals((12020L..12024L).toList(), moving.lessons.map { it.id })
        assertEquals(12, moving.lessons.first().vocabToSave.distinct().size)
        assertEquals(60, moving.lessons.sumOf { it.steps.size })
        val biography = pack.units.single { it.id == 10201L }
        assertEquals("B1", biography.level)
        assertEquals((13010L..13014L).toList(), biography.lessons.map { it.id })
        assertEquals(60, biography.lessons.sumOf { it.steps.size })
        val meeting = pack.units.single { it.id == 10301L }
        assertEquals("B2", meeting.level)
        assertEquals((14010L..14014L).toList(), meeting.lessons.map { it.id })
        assertEquals(60, meeting.lessons.sumOf { it.steps.size })
        for ((id, level, start) in listOf(Triple(10401L, "C1", 15010L), Triple(10501L, "C2", 16010L))) {
            val unit = pack.units.single { it.id == id }
            assertEquals(level, unit.level)
            assertEquals((start..start + 4).toList(), unit.lessons.map { it.id })
            assertEquals(60, unit.lessons.sumOf { it.steps.size })
        }
        for ((id, level, start) in listOf(
            Triple(10103L, "A2", 12030L), Triple(10104L, "A2", 12040L),
            Triple(10105L, "A2", 12050L), Triple(10106L, "A2", 12060L),
            Triple(10107L, "A2", 12070L), Triple(10108L, "A2", 12080L),
            Triple(10109L, "A2", 12090L), Triple(10110L, "A2", 12100L), Triple(10202L, "B1", 13020L),
            Triple(10203L, "B1", 13030L), Triple(10204L, "B1", 13040L), Triple(10302L, "B2", 14020L),
            Triple(10402L, "C1", 15020L), Triple(10502L, "C2", 16020L),
        ) + (10205L..10210L).map { Triple(it, "B1", 11000L + (it - 10000L) * 10) } +
            (10303L..10310L).map { Triple(it, "B2", 11000L + (it - 10000L) * 10) } +
            (10403L..10410L).map { Triple(it, "C1", 11000L + (it - 10000L) * 10) } +
            (10503L..10510L).map { Triple(it, "C2", 11000L + (it - 10000L) * 10) }) {
            val unit = pack.units.single { it.id == id }
            assertEquals(level, unit.level)
            assertEquals((start..start + 4).toList(), unit.lessons.map { it.id })
            assertEquals(60, unit.lessons.sumOf { it.steps.size })
            assertEquals(3, unit.resources.map { it.type }.distinct().size)
            assertEquals(12, unit.lessons.first().vocabToSave.map { it.first }.distinct().size)
        }
        val all = pack.units.flatMap { it.lessons }
        assertEquals(300, all.size)
        assertEquals(3600, all.sumOf { it.steps.size })
        for (lesson in all) {
            assertEquals(12, lesson.steps.distinctBy { Triple(it.prompt, it.subtitle, it.audioDe) }.size)
            for (step in lesson.steps) {
                assertEquals(3, step.options.distinct().size)
                assertEquals(true, step.tipFa.isNotBlank())
            }
        }
        val cafe = pack.units.single { it.id == 10005L }
        assertEquals(60, cafe.lessons.sumOf { it.steps.size })
        assertEquals("چه میل دارید؟", cafe.lessons.first().steps.first().let { it.options[it.correctIndex] })
        assertEquals(pack, load())
        val invalid = LoadStudyPack(StudyPackRepository { pack.copy(units = listOf(cafe, cafe)) })
        assertFailsWith<IllegalArgumentException> { invalid() }
    }
}
