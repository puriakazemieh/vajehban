package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyPack
import com.kazemieh.vajehban.datacontract.StudyPackSource
import com.kazemieh.vajehban.domain.repository.StudyPackRepository
import com.kazemieh.vajehban.domain.repository.StudyPackResult
import com.kazemieh.vajehban.domain.repository.StudyPackStatus
import com.kazemieh.vajehban.domain.repository.StudyPackUpdates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class InstalledStudyPack(val pack: StudyPack, val canRollback: Boolean)

internal interface StudyPackInstaller {
    suspend fun installed(bundled: StudyPack): InstalledStudyPack?
    suspend fun download(bundled: StudyPack): StudyPackResult
    suspend fun rollback(bundled: StudyPack): Boolean
}

internal class ManagedStudyPack(
    private val source: StudyPackSource,
    private val installer: StudyPackInstaller?,
) : StudyPackRepository, StudyPackUpdates {
    private val lock = Mutex()
    private val current = MutableStateFlow(bundled())
    private val _status = MutableStateFlow(StudyPackStatus(current.value.version))

    override val enabled = installer != null
    override val status = _status.asStateFlow()

    override fun bundled() = source.read()

    override fun observeCurrent() = current.onStart { refresh() }

    override suspend fun refresh() {
        val backend = installer ?: return
        lock.withLock {
            val installed = try {
                backend.installed(bundled())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                return@withLock
            }
            apply(installed)
        }
    }

    override suspend fun download() = update { it.download(bundled()) }

    override suspend fun rollback() = update {
        if (it.rollback(bundled())) StudyPackResult.RolledBack else StudyPackResult.NoPrevious
    }

    private suspend fun update(action: suspend (StudyPackInstaller) -> StudyPackResult): StudyPackResult {
        val backend = installer ?: return StudyPackResult.Unavailable
        return lock.withLock {
            try {
                val result = action(backend)
                apply(backend.installed(bundled()))
                result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                StudyPackResult.Failed
            }
        }
    }

    private fun apply(installed: InstalledStudyPack?) {
        val next = installed?.pack ?: bundled()
        current.value = next
        _status.value = StudyPackStatus(next.version, installed != null, installed?.canRollback == true)
    }
}
