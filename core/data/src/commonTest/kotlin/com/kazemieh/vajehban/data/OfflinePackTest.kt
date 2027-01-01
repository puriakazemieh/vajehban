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
        val cafe = pack.units.single { it.id == 10005L }
        assertEquals(60, cafe.lessons.sumOf { it.steps.size })
        assertEquals("چه میل دارید؟", cafe.lessons.first().steps.first().let { it.options[it.correctIndex] })
        assertEquals(pack, load())
        val invalid = LoadStudyPack(StudyPackRepository { pack.copy(units = listOf(cafe, cafe)) })
        assertFailsWith<IllegalArgumentException> { invalid() }
    }
}
