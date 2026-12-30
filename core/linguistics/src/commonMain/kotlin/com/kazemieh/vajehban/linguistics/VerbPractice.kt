package com.kazemieh.vajehban.linguistics

/** Form choices are confined to the displayed tense; repeated forms are one option. */
data class VerbQuestion(val pronoun: String, val answer: String, val options: List<String>)

data class VerbPractice(
    val questions: List<VerbQuestion>,
    val index: Int = 0,
    val picked: String? = null,
    val score: Int = 0,
) {
    val current: VerbQuestion? get() = questions.getOrNull(index)

    fun choose(option: String): VerbPractice {
        val question = current ?: return this
        if (picked != null || option !in question.options) return this
        return copy(picked = option, score = if (option == question.answer) score + 1 else score)
    }

    fun advance(): VerbPractice =
        if (picked == null || current == null) this else copy(index = index + 1, picked = null)
}

fun DictEntryModel.verbTables(): List<Pair<String, List<Pair<String, String>>>> {
    val forms = conjugation ?: return emptyList()
    return listOf(
        "Präsens" to forms.praesens,
        "Präteritum" to forms.praeteritum,
        "Perfekt" to forms.perfekt,
        "Futur I" to forms.futurI(lemma),
        "Konjunktiv II" to forms.konjunktiv2,
    )
}

fun DictEntryModel.practiceTense(tense: Int): VerbPractice? {
    val rows = verbTables().getOrNull(tense)?.second ?: return null
    val forms = rows.map { it.second }.distinct()
    if (forms.size < 2) return null
    return VerbPractice(rows.map { (pronoun, answer) ->
        val distractors = forms.filterNot { it == answer }.shuffled().take(2)
        VerbQuestion(pronoun, answer, (distractors + answer).shuffled())
    })
}
