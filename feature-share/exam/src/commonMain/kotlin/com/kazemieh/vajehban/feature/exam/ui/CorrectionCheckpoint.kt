package com.kazemieh.vajehban.feature.exam.ui

import com.kazemieh.vajehban.drill.ExamQuestion
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Rebuild the local questions from their seed. Reject stale drafts when the pool changes.
@Serializable
internal data class CorrectionCheckpoint(
    val seed: Long,
    val poolVersion: Int,
    val positions: List<Int>,
    val completed: Int,
    val correct: List<Int>,
    val unconfirmed: Boolean,
    val savedAt: Long,
) {
    fun encode() = Json.encodeToString(serializer(), this)

    fun restore(pool: List<ExamQuestion>, now: Long): BagExamState? {
        if (savedAt !in (now - 86_400_000L)..now || poolVersion != version(pool)) return null
        if (positions.isEmpty() || positions.any { it !in pool.indices } ||
            positions != positions.distinct().sorted()) return null
        if (completed !in 0..positions.size || correct.any { it !in 0 until completed } ||
            correct.distinct().size != correct.size) return null
        val questions = positions.map(pool::get)
        return BagExamState(
            isLoading = false, correctionRound = true, resumeAvailable = true,
            questions = questions, currentIndex = completed.coerceAtMost(questions.lastIndex),
            correctIndices = correct.toSet(), score = correct.size, saveFailed = unconfirmed,
            wrongAnswers = (0 until completed).filterNot { it in correct }.associateWith { "" },
            isDone = completed == questions.size,
        )
    }

    companion object {
        // Enum hash codes are process-specific. Use stable names and content instead.
        fun version(pool: List<ExamQuestion>) = pool.map { question ->
            with(question) {
                listOf(id, skill.name, prompt, subtitle, germanWord, persianWord, options,
                    correctIndex, expectedInput, audioText, explanationFa).hashCode()
            }
        }.hashCode()

        fun decode(raw: String?): CorrectionCheckpoint? {
            if (raw == null || raw.length > 2048) return null
            return try {
                Json.decodeFromString(serializer(), raw)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
