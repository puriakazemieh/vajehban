package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.domain.repository.CourseReceipt
import com.kazemieh.vajehban.domain.repository.CourseReceiptRepository
import kotlinx.coroutines.CancellationException

sealed interface ReceiptCheck {
    data object Unavailable : ReceiptCheck
    data object Missing : ReceiptCheck
    data object Retry : ReceiptCheck
    data class Resolved(val receipt: CourseReceipt) : ReceiptCheck
}

class CheckCourseReceipt(private val repository: CourseReceiptRepository?) {
    val available get() = repository != null

    suspend operator fun invoke(courseId: String, purchaseId: String?): ReceiptCheck {
        val store = repository ?: return ReceiptCheck.Unavailable
        if (courseId.isBlank() || purchaseId?.isBlank() == true) return ReceiptCheck.Retry
        return try {
            val result = store.lookup(courseId, purchaseId)
            when {
                result == null -> ReceiptCheck.Missing
                result.courseId != courseId || result.purchaseId.isBlank() -> ReceiptCheck.Retry
                purchaseId != null && result.purchaseId != purchaseId -> ReceiptCheck.Retry
                else -> ReceiptCheck.Resolved(result)
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            ReceiptCheck.Retry
        }
    }
}
