package com.kazemieh.vajehban.domain.repository

import kotlinx.coroutines.flow.StateFlow

data class StudyPackStatus(
    val version: Int,
    val downloaded: Boolean = false,
    val canRollback: Boolean = false,
    val storedBytes: Long = 0,
)

enum class StudyPackResult { Installed, UpToDate, RolledBack, Cleared, NoPrevious, Unavailable, Failed }

interface StudyPackUpdates {
    val enabled: Boolean
    val status: StateFlow<StudyPackStatus>
    suspend fun refresh()
    suspend fun download(): StudyPackResult
    suspend fun rollback(): StudyPackResult
    suspend fun clearDownloads(): StudyPackResult = StudyPackResult.Unavailable
}
