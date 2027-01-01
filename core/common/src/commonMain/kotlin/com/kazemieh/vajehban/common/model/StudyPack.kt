package com.kazemieh.vajehban.common.model

import kotlinx.serialization.Serializable

@Serializable
data class StudyPack(
    val key: String,
    val version: Int,
    val units: List<StudyUnit>,
)

@Serializable
data class StudyUnit(
    val id: Long,
    val level: String,
    val title: String,
    val subtitle: String,
    val lessons: List<StudyLesson>,
    val resources: List<StudyResource> = emptyList(),
)

@Serializable
enum class StudyResourceType { Grammar, Reading, Listening }

@Serializable
data class StudyResource(val type: StudyResourceType, val id: Long)

@Serializable
data class StudyLesson(
    val id: Long,
    val title: String,
    val level: String,
    val grammarTipFa: String,
    val vocabToSave: List<Triple<String, String, String?>>,
    val steps: List<StudyQuestion>,
)

@Serializable
enum class StudySkill { Grammar, Vocabulary, Reading, Listening }

@Serializable
data class StudyQuestion(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val tipFa: String,
    val audioDe: String? = null,
    val skill: StudySkill = StudySkill.Grammar,
)
