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
        assertEquals((10001L..10010L).toList(), pack.units.map { it.id })
        val all = pack.units.flatMap { it.lessons }
        assertEquals(50, all.size)
        assertEquals(600, all.sumOf { it.steps.size })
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
