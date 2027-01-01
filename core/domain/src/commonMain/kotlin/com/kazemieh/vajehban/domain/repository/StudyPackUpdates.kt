package com.kazemieh.vajehban.domain.repository

import kotlinx.coroutines.flow.StateFlow

data class StudyPackStatus(
    val version: Int,
    val downloaded: Boolean = false,
    val canRollback: Boolean = false,
)

enum class StudyPackResult { Installed, UpToDate, RolledBack, NoPrevious, Unavailable, Failed }

interface StudyPackUpdates {
    val enabled: Boolean
    val status: StateFlow<StudyPackStatus>
    suspend fun refresh()
    suspend fun download(): StudyPackResult
    suspend fun rollback(): StudyPackResult
}
