package com.kazemieh.vajehban.feature.courses.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CourseOutlineTest {
    @Test
    fun accessDependsOnOwnershipOrPreview() {
        val paid = CoursesState().courses.first()
        assertNull(paid.practiceAt(-1, true))
        assertNull(paid.practiceAt(2, false))
        assertEquals("sentenceBuild", paid.practiceAt(2, true))
        assertEquals("pronun", paid.practiceAt(0, false))
    }

    @Test
    fun travelRoutesAreDistinctAndBounded() {
        val travel = CourseUi("travel-local", "", "", 0, "", "", List(12) { "" to true })
        val routes = travel.syllabus.indices.map { travel.practiceAt(it, false) }
        assertEquals(12, routes.filterNotNull().distinct().size)
        assertEquals(listOf("sp_transit", "sp_directions", "sp_hotel"), routes.take(3))
        assertNull(travel.practiceAt(12, true))
    }
}
