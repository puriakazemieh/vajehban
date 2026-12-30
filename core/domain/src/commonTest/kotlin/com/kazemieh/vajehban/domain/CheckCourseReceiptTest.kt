package com.kazemieh.vajehban.domain

import com.kazemieh.vajehban.domain.repository.CourseReceiptRepository
import com.kazemieh.vajehban.domain.usecase.CheckCourseReceipt
import com.kazemieh.vajehban.domain.usecase.ReceiptCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class CheckCourseReceiptTest {
    @Test fun noStoreDoesNotImplyPaymentFailure() = runTest {
        val check = CheckCourseReceipt(null)
        assertFalse(check.available)
        assertEquals(ReceiptCheck.Unavailable, check("c1", null))
    }

    @Test fun rejectEmptyIdentifiersAndPreserveCancellation() = runTest {
        var calls = 0
        val check = CheckCourseReceipt(object : CourseReceiptRepository {
            override suspend fun lookup(courseId: String, purchaseId: String?): Nothing {
                calls++
                throw CancellationException()
            }
        })
        assertEquals(ReceiptCheck.Retry, check(" ", null))
        assertEquals(ReceiptCheck.Retry, check("c1", ""))
        assertEquals(0, calls)
        assertFailsWith<CancellationException> { check("c1", null) }
        assertEquals(1, calls)
    }
}
