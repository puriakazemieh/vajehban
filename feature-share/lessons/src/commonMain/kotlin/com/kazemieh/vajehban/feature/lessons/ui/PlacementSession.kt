package com.kazemieh.vajehban.feature.lessons.ui

import kotlin.random.Random

enum class PlacementSkill { Grammar, Vocabulary, Reading, Listening }

private val levels = listOf("A1", "A2", "B1", "B2")
internal val skillOrder = listOf(
    PlacementSkill.Grammar, PlacementSkill.Vocabulary, PlacementSkill.Reading, PlacementSkill.Listening,
    PlacementSkill.Grammar, PlacementSkill.Vocabulary, PlacementSkill.Listening, PlacementSkill.Reading,
    PlacementSkill.Grammar, PlacementSkill.Vocabulary,
)

private fun item(skill: PlacementSkill, level: String, prompt: String, options: String, audio: String? = null) =
    LessonStepUi(prompt, level, options.split('|'), 0, level, audio, skill)

internal val placementBank by lazy {
    LessonsCatalog.placementQuestions + listOf(
        item(PlacementSkill.Grammar, "A1", "Das ___ meine Eltern.", "sind|ist|seid|bin"),
        item(PlacementSkill.Grammar, "A2", "Wir warten ___ den Bus.", "auf|bei|nach|aus"),
        item(PlacementSkill.Grammar, "B1", "Das ist die Frau, ___ ich geholfen habe.", "der|die|den|das"),
        item(PlacementSkill.Grammar, "B2", "Der Vertrag muss bis morgen ___ werden.", "unterschrieben|unterschreibt|unterschreiben|unterschrieb"),
        item(PlacementSkill.Vocabulary, "A1", "Das Gegenteil von kalt ist …", "warm|klein|leise|kurz"),
        item(PlacementSkill.Vocabulary, "A1", "Welches Wort bezeichnet einen Wochentag?", "Dienstag|Dezember|Abend|Winter"),
        item(PlacementSkill.Vocabulary, "A2", "Wo kauft man Medikamente?", "in der Apotheke|in der Bäckerei|am Bahnsteig|im Rathaus"),
        item(PlacementSkill.Vocabulary, "A2", "Der Zug kommt später. Er hat …", "Verspätung|Urlaub|Durst|Besuch"),
        item(PlacementSkill.Vocabulary, "B1", "Ich kann morgen nicht. Ich muss den Termin …", "verschieben|ausleihen|umsteigen|abschließen"),
        item(PlacementSkill.Vocabulary, "B1", "Was bedeutet „kostenlos“?", "gratis|zu teuer|günstiger|ausverkauft"),
        item(PlacementSkill.Vocabulary, "B2", "Welche Verbindung ist richtig? Eine Maßnahme …", "ergreifen|abgeben|begehen|vorwerfen"),
        item(PlacementSkill.Vocabulary, "B2", "Was heißt „unverzüglich“?", "ohne Verzögerung|unter Vorbehalt|mit Absicht|auf Dauer"),
        item(PlacementSkill.Reading, "A1", "Mira lebt in Bonn und arbeitet in Köln. Wo wohnt sie?", "Bonn|Köln|Berlin|Hamburg"),
        item(PlacementSkill.Reading, "A2", "Das Café ist täglich außer montags geöffnet. Wann ist es zu?", "am Montag|am Dienstag|am Samstag|am Sonntag"),
        item(PlacementSkill.Reading, "B1", "Die Sitzung wurde von Freitag auf Donnerstag vorverlegt. Was stimmt?", "Sie ist einen Tag früher.|Sie fällt aus.|Sie ist später.|Sie bleibt am Freitag."),
        item(PlacementSkill.Reading, "B2", "Die Zusage gilt nur unter der Voraussetzung, dass der Antrag fristgerecht eingeht. Was ist erforderlich?", "ein rechtzeitiger Antrag|eine neue Frist|ein persönlicher Besuch|eine mündliche Zusage"),
        item(PlacementSkill.Listening, "A1", "Wann beginnt der Kurs?", "um neun|um elf|um acht|um zehn", "Der Kurs beginnt um neun Uhr."),
        item(PlacementSkill.Listening, "A2", "Wo treffen wir uns?", "am Eingang|am Gleis|im Café|im Bus", "Wir treffen uns nicht im Café, sondern am Eingang."),
        item(PlacementSkill.Listening, "B1", "Warum kommt Tom später?", "Der Bus fällt aus.|Er ist krank.|Er hat verschlafen.|Er sucht den Weg.", "Tom kommt später, weil der erste Bus heute ausfällt."),
        item(PlacementSkill.Listening, "B2", "Was wird empfohlen?", "eine Umleitung nehmen|zu Hause bleiben|den Zug nehmen|die Brücke benutzen", "Da die Brücke bis auf Weiteres gesperrt bleibt, raten wir dazu, der ausgeschilderten Umleitung zu folgen."),
    )
}

// Keep confirmed answers stable. Only the next slot changes difficulty.
internal fun nextPlacement(pool: List<LessonStepUi>, results: List<Boolean>, random: Random = Random.Default): List<LessonStepUi> {
    val index = results.size
    if (index !in skillOrder.indices) return pool
    val previous = pool.getOrNull(index - 1)
    val target = if (previous == null) 0 else
        (levels.indexOf(previous.tipFa) + if (results.last()) 1 else -1).coerceIn(levels.indices)
    val used = pool.take(index).map { it.prompt }.toSet()
    val question = placementBank.filter { it.skill == skillOrder[index] && it.prompt !in used }
        .shuffled(random).minBy { kotlin.math.abs(levels.indexOf(it.tipFa) - target) }
    val slot = pool[index].correctIndex
    val choices = question.options.filterIndexed { i, _ -> i != question.correctIndex }.shuffled(random).toMutableList()
    choices.add(slot, question.options[question.correctIndex])
    return pool.toMutableList().apply { set(index, question.copy(options = choices, correctIndex = slot)) }
}

internal fun suggestedLevel(score: Int): String = when {
    score >= 9 -> "B2"
    score >= 7 -> "B1"
    score >= 5 -> "A2"
    else -> "A1"
}
