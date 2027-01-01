package com.kazemieh.vajehban.domain.usecase

import com.kazemieh.vajehban.common.model.StudyPack
import com.kazemieh.vajehban.domain.repository.StudyPackRepository
import kotlinx.coroutines.flow.map

class LoadStudyPack(private val repository: StudyPackRepository) {
    operator fun invoke(): StudyPack = repository.bundled().also(::validateStudyPack)

    fun observe() = repository.observeCurrent().map { it.also(::validateStudyPack) }
}

fun validateStudyPack(pack: StudyPack) {
    require(pack.version > 0 && pack.key.isNotBlank() && pack.units.isNotEmpty())
    val units = mutableSetOf<Long>()
    val lessons = mutableSetOf<Long>()
    for (unit in pack.units) {
        require(unit.id >= 10000 && units.add(unit.id) && unit.lessons.isNotEmpty())
        require(unit.resources.all { it.id > 0 } && unit.resources.distinct().size == unit.resources.size)
        for (lesson in unit.lessons) {
            require(lesson.id >= 10000 && lessons.add(lesson.id) && lesson.steps.isNotEmpty())
            for (step in lesson.steps) {
                require(step.correctIndex in step.options.indices && step.options.size >= 2)
                val labels = step.options.map { it.trim().lowercase() }
                require(labels.none { it.isBlank() } && labels.distinct().size == labels.size)
            }
        }
    }
}
