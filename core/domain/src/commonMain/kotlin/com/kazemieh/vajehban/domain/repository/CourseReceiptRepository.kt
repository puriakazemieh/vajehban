package com.kazemieh.vajehban.domain.repository

/** Only the authenticated store adapter can resolve a purchase. Never accept a redirect as proof. */
interface CourseReceiptRepository {
    /** A null ID requests the latest attempt for this account and course. This must never create a charge. */
    suspend fun lookup(courseId: String, purchaseId: String?): CourseReceipt?
}

data class CourseReceipt(val courseId: String, val purchaseId: String, val status: Status) {
    // Activated requires both verified payment and a current course entitlement.
    enum class Status { Pending, Activated, Declined }
}
