package com.kazemieh.vajehban.datacontract

import com.kazemieh.vajehban.common.model.StudyPack

fun interface StudyPackSource {
    fun read(): StudyPack
}
