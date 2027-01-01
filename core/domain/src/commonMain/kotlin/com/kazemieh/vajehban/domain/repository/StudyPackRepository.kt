package com.kazemieh.vajehban.domain.repository

import com.kazemieh.vajehban.common.model.StudyPack

fun interface StudyPackRepository {
    fun bundled(): StudyPack
}
