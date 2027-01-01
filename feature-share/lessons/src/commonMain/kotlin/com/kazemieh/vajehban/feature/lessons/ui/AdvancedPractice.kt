package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.random.Random

internal val advancedPracticeBank by lazy { advancedPracticeC1 + advancedPracticeC2 }

internal fun advancedPracticeSession(level: String, random: Random = Random.Default): List<OfficialExamItemUi> =
    PlacementSkill.entries.flatMap { skill ->
        advancedPracticeBank.filter { it.tipFa == level && it.skill == skill }.shuffled(random).take(4).map { question ->
            val order = question.options.indices.shuffled(random)
            OfficialExamItemUi(
                id = "advanced-${advancedPracticeBank.indexOf(question) + 1}",
                examName = level,
                level = level,
                section = when (skill) {
                    PlacementSkill.Grammar -> "Grammatik"
                    PlacementSkill.Vocabulary -> "Wortschatz"
                    PlacementSkill.Reading -> "Lesen"
                    PlacementSkill.Listening -> "Hören"
                },
                prompt = question.prompt,
                options = order.map(question.options::get),
                correctIndex = order.indexOf(question.correctIndex),
                explanationFa = "",
                audioDe = question.audioDe,
            )
        }
    }
