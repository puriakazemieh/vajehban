package com.kazemieh.vajehban.drill

import com.kazemieh.vajehban.common.study.a2GrammarDrillId

internal val a2GrammarPractice: Map<String, List<MultipleChoiceDrillItem>> = buildMap {
    val prompts = mutableSetOf<String>()
    for (source in listOf(a2GrammarBank1, a2GrammarBank2, a2GrammarBank3)) {
        var id: String? = null
        var explanation = ""
        var questions = mutableListOf<MultipleChoiceDrillItem>()

        fun finishTopic() {
            id?.let { key ->
                require(questions.size == 20 && key !in this) { "Invalid A2 exercise set: $key" }
                put(key, questions.toList())
            }
        }

        for (line in source.lineSequence()) {
            if (line.startsWith('[')) {
                finishTopic()
                id = a2GrammarDrillId(line.substringBefore(']').removePrefix("[").toLong())
                explanation = line.substringAfter("] ").also { require(it.isNotBlank()) }
                questions = mutableListOf()
            } else {
                checkNotNull(id)
                val fields = line.split('|')
                require(fields.size == 5 && fields.none { it.isBlank() })
                val (prompt, answer, first, second, translation) = fields
                require(prompt.count { it == '…' } == 1 && prompts.add(prompt))
                require(listOf(answer, first, second).distinctBy { it.lowercase() }.size == 3)
                questions.add(gap(prompt, answer, first, second, translation).copy(explanationFa = explanation))
            }
        }
        finishTopic()
    }
}
