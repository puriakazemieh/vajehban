package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyLesson
import com.kazemieh.vajehban.common.model.StudyQuestion
import com.kazemieh.vajehban.common.model.StudySkill
import com.kazemieh.vajehban.common.model.StudyUnit
import kotlin.random.Random

/** One explicitly authored exchange supports five forms of retrieval. */
private class Exchange(line: String) {
    val fields = line.split('|').also { require(it.size == 8 && it.none(String::isBlank)) { line } }
    val term = fields[0]
    val gloss = fields[1]
    val sentence = fields[2].replace("[", "").replace("]", "")
    val target = fields[2].substringAfter('[').substringBefore(']')
    val gap = fields[2].replace("[$target]", "___").also { require(it != fields[2]) }
    val translation = fields[3]
    val reply = fields[6]
    val replyFa = fields[7]
    val word: Triple<String, String, String?> get() {
        val article = term.substringBefore(' ').takeIf { it in listOf("der", "die", "das") }
        return Triple(if (article == null) term else term.substringAfter(' '), gloss, article)
    }
}

internal fun workshop(number: Int, title: String, grammar: String, goal: String, content: String, level: String = "A1"): StudyUnit {
    val exchanges = content.trimIndent().lines().map(::Exchange)
    require(exchanges.size == 12)
    val labels = listOf("واژگان", "جمله‌سازی", "شنیدن", "خواندن", "گفت‌وگو")
    val lessons = labels.mapIndexed { mode, label ->
        val id = 11000L + number * 10 + mode
        val random = Random(id)
        val tasks = exchanges.map { item ->
            fun choices(
                prompt: String, subtitle: String, answer: String, distractors: List<String>,
                explanation: String, skill: StudySkill, audio: String? = null,
            ): StudyQuestion {
                val options = (listOf(answer) + distractors.filterNot { it == answer }
                    .distinct().shuffled(random).take(2)).shuffled(random)
                require(options.size == 3)
                return StudyQuestion(prompt, subtitle, options, options.indexOf(answer), explanation, audio, skill)
            }
            when (mode) {
                0 -> choices(item.term, "معنی را انتخاب کن.", item.gloss, exchanges.map { it.gloss },
                    item.translation, StudySkill.Vocabulary, item.term)
                1 -> choices(item.gap, item.translation, item.target, item.fields.slice(4..5),
                    item.sentence, StudySkill.Grammar)
                2 -> choices("Hören Sie zu.", "کدام جمله را شنیدی؟", item.sentence, exchanges.map { it.sentence },
                    item.translation, StudySkill.Listening, item.sentence)
                3 -> choices(item.sentence + "\n" + item.reply, "معنی جملهٔ دوم چیست؟",
                    item.replyFa, exchanges.map { it.replyFa }, item.replyFa, StudySkill.Reading)
                else -> choices(item.sentence, item.replyFa, item.reply, exchanges.map { it.reply },
                    item.replyFa, StudySkill.Vocabulary, item.sentence)
            }
        }.shuffled(random)
        StudyLesson(id, "$label · $title", level, when (mode) {
            0 -> "واژه‌ها را با صدای بلند بخوان و اسم‌ها را همراه حرف تعریف به خاطر بسپار. $goal"
            1 -> grammar
            2 -> "یک بار جمله را کامل گوش کن. بار دوم روی فعل و واژهٔ کلیدی تمرکز کن. $grammar"
            3 -> "هر گفت‌وگو را بخوان و ببین گویندهٔ دوم چه منظوری دارد. $goal"
            else -> "پیش از دیدن گزینه‌ها پاسخ خودت را بگو. بعد پاسخی را که با راهنمای فارسی هماهنگ است پیدا کن. $goal"
        }, exchanges.map { it.word }, tasks)
    }
    return StudyUnit(10000L + number, level, title, goal, lessons)
}

internal fun introductoryUnits() = listOf(
    greetings(), contact(), classroom(), family(), cafeUnit(), schedule(), directions(), appointment(), room(), trip(),
)
