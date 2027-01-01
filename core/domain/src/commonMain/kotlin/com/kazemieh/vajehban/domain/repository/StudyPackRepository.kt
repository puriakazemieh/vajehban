package com.kazemieh.vajehban.domain.repository

import com.kazemieh.vajehban.common.model.StudyPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

fun interface StudyPackRepository {
    fun bundled(): StudyPack

    fun observeCurrent(): Flow<StudyPack> = flowOf(bundled())
}
