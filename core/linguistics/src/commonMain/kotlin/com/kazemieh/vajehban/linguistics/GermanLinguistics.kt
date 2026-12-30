package com.kazemieh.vajehban.linguistics

import kotlinx.serialization.Serializable

@Serializable
data class CompoundPart(
    val text: String,
    val meaningFa: String,
    val article: String? = null,
)

@Serializable
data class CompoundSplitResult(
    val original: String,
    val parts: List<CompoundPart>,
    val inferredArticle: String?,
)

@Serializable
data class GenderRuleHint(
    val suffix: String,
    val article: String,
    val explanationFa: String,
)

@Serializable
data class OfflineGrammarIssue(
    val issueType: String,
    val messageFa: String,
    val suggestion: String? = null,
)

object GermanLinguistics {

    fun normalizePersian(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.trim()) {
            when (ch) {
                '\u064A' -> sb.append('\u06CC') // Arabic Yeh -> Persian Yeh
                '\u0643' -> sb.append('\u06A9') // Arabic Kaf -> Persian Kaf
                in '\u064B'..'\u0652', '\u0670' -> Unit // strip diacritics
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun foldGermanUmlauts(input: String): String = input.trim().lowercase()
        .replace("ä", "ae")
        .replace("ö", "oe")
        .replace("ü", "ue")
        .replace("ß", "ss")

    fun normalizeSearchQuery(input: String): String =
        foldGermanUmlauts(normalizePersian(input))

    private val genderSuffixRules = listOf(
        GenderRuleHint("ung", "die", "اسم‌های با پایانه‌ی -ung تقریباً همیشه مؤنث (die) هستند."),
        GenderRuleHint("heit", "die", "اسم‌های با پایانه‌ی -heit همیشه مؤنث (die) هستند."),
        GenderRuleHint("keit", "die", "اسم‌های با پایانه‌ی -keit همیشه مؤنث (die) هستند."),
        GenderRuleHint("schaft", "die", "اسم‌های با پایانه‌ی -schaft همیشه مؤنث (die) هستند."),
        GenderRuleHint("tion", "die", "اسم‌های با پایانه‌ی -tion همیشه مؤنث (die) هستند."),
        GenderRuleHint("tät", "die", "اسم‌های با پایانه‌ی -tät همیشه مؤنث (die) هستند."),
        GenderRuleHint("chen", "das", "اسم‌های تصغیری با -chen همیشه خنثی (das) هستند."),
        GenderRuleHint("lein", "das", "اسم‌های تصغیری با -lein همیشه خنثی (das) هستند."),
        GenderRuleHint("ment", "das", "بیشتر اسم‌های با پایانه‌ی -ment خنثی (das) هستند."),
        GenderRuleHint("tum", "das", "بیشتر اسم‌های با پایانه‌ی -tum خنثی (das) هستند."),
        GenderRuleHint("ling", "der", "اسم‌های با پایانه‌ی -ling مذکر (der) هستند."),
        GenderRuleHint("ismus", "der", "اسم‌های با پایانه‌ی -ismus همیشه مذکر (der) هستند."),
        GenderRuleHint("ist", "der", "اسم‌های با پایانه‌ی -ist (افراد/شغل‌ها) مذکر (der) هستند."),
    )

    fun inferGenderRule(noun: String): GenderRuleHint? {
        val lower = noun.trim().lowercase()
        return genderSuffixRules.firstOrNull { lower.length > it.suffix.length + 1 && lower.endsWith(it.suffix) }
    }

    /**
     * Splits German compound nouns (Komposita) such as Krankenhaus, Bahnhofstraße, Wörterbuch
     * against a stem lexicon, handling Fugenlaute (-s-, -es-, -n-, -en-, -er-).
     * In German, the grammatical gender of a compound is ALWAYS determined by the last component.
     */
    fun splitCompound(
        word: String,
        lexicon: Map<String, Pair<String, String?>> = CORE_COMPOUND_STEMS,
    ): CompoundSplitResult? {
        return splitParts(word.trim(), lexicon, expandHead = true)
    }

    private fun splitParts(
        clean: String,
        lexicon: Map<String, Pair<String, String?>>,
        expandHead: Boolean,
    ): CompoundSplitResult? {
        if (clean.length < 6) return null
        val lower = clean.lowercase()

        for (splitIdx in 3..(lower.length - 3)) {
            val leftRaw = lower.substring(0, splitIdx)
            val rightRaw = lower.substring(splitIdx)

            val rightMatch = lexicon[rightRaw] ?: continue
            val leftMatch = matchLeftWithFugenlaut(leftRaw, lexicon) ?: continue

            val leftPart = CompoundPart(
                text = clean.substring(0, splitIdx).replaceFirstChar { it.uppercaseChar() },
                meaningFa = leftMatch.first,
                article = leftMatch.second,
            )
            val rightPart = CompoundPart(
                text = clean.substring(splitIdx).replaceFirstChar { it.uppercaseChar() },
                meaningFa = rightMatch.first,
                article = rightMatch.second,
            )
            return CompoundSplitResult(
                original = clean,
                parts = listOf(leftPart) + (if (expandHead) {
                    splitParts(rightPart.text, lexicon, expandHead = false)?.parts
                } else null).orEmpty().ifEmpty { listOf(rightPart) },
                inferredArticle = rightPart.article,
            )
        }
        return null
    }

    private fun matchLeftWithFugenlaut(
        left: String,
        lexicon: Map<String, Pair<String, String?>>,
    ): Pair<String, String?>? {
        lexicon[left]?.let { return it }
        for (fuge in listOf("en", "es", "er", "s", "n")) {
            if (left.length > fuge.length + 2 && left.endsWith(fuge)) {
                val base = left.dropLast(fuge.length)
                lexicon[base]?.let { return it }
            }
        }
        return null
    }

    /**
     * Lightweight offline German grammar checker (fallback when AI/server is offline).
     */
    fun checkGermanTextOffline(text: String): List<OfflineGrammarIssue> {
        val issues = mutableListOf<OfflineGrammarIssue>()
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return issues

        if (trimmed.first().isLowerCase()) {
            issues += OfflineGrammarIssue(
                issueType = "CAPITALIZATION",
                messageFa = "حرف اول جمله در آلمانی باید با حرف بزرگ نوشته شود.",
                suggestion = trimmed.replaceFirstChar { it.uppercaseChar() },
            )
        }
        if (Regex("\\bweil\\s+(ich|du|er|sie|es|wir|ihr)\\s+(bin|bist|ist|sind|habe|hast|hat|haben|gehe|geht|kann|will|muss)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            issues += OfflineGrammarIssue(
                issueType = "VERB_ORDER",
                messageFa = "پس از حرف ربط «weil» (جمله‌ی پیرو)، فعل صرف‌شده باید به آخر جمله برود.",
                suggestion = "مثال درست: ... weil ich krank bin.",
            )
        }
        if (Regex("\\bmit\\s+(der|die|das|den)\\s+(auto|bus|zug|freund)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            issues += OfflineGrammarIssue(
                issueType = "DATIV_CASE",
                messageFa = "حرف اضافه‌ی «mit» همیشه حالت Dativ می‌گیرد (der/das → dem).",
                suggestion = "مثال درست: mit dem Auto / mit dem Zug",
            )
        }
        if (Regex("\\bin\\s+der\\s+haus\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
            issues += OfflineGrammarIssue(
                issueType = "GENDER_CASE",
                messageFa = "جنسیت Haus خنثی (das) است؛ در Dativ می‌شود «im Haus» یا «in dem Haus».",
                suggestion = "im Haus",
            )
        }
        return issues
    }

    val CORE_COMPOUND_STEMS: Map<String, Pair<String, String?>> = mapOf(
        "kranken" to ("بیمار" to null),
        "krank" to ("بیمار" to null),
        "haus" to ("خانه" to "das"),
        "haupt" to ("اصلی" to null),
        "bahn" to ("قطار/راه‌آهن" to "die"),
        "hof" to ("محوطه/ایستگاه" to "der"),
        "bahnhof" to ("ایستگاه قطار" to "der"),
        "straße" to ("خیابان" to "die"),
        "strasse" to ("خیابان" to "die"),
        "wörter" to ("واژگان" to null),
        "wort" to ("واژه" to "das"),
        "buch" to ("کتاب" to "das"),
        "flug" to ("پرواز" to "der"),
        "hafen" to ("بندر/پایانه" to "der"),
        "fahr" to ("راندن/سفر" to null),
        "karte" to ("کارت/بلیط" to "die"),
        "speise" to ("غذا" to "die"),
        "arbeit" to ("کار" to "die"),
        "platz" to ("جا/مکان" to "der"),
        "zeit" to ("زمان" to "die"),
        "schuh" to ("کفش" to "der"),
        "hand" to ("دست" to "die"),
        "schule" to ("مدرسه" to "die"),
        "hoch" to ("عالی/بالا" to null),
        "wohnung" to ("آپارتمان" to "die"),
        "suche" to ("جستجو" to "die"),
        "zimmer" to ("اتاق" to "das"),
        "schlaf" to ("خواب" to "der"),
        "tisch" to ("میز" to "der"),
        "kinder" to ("کودکان" to null),
        "garten" to ("باغ" to "der"),
        "wasser" to ("آب" to "das"),
        "flasche" to ("بطری" to "die"),
        "sprache" to ("زبان" to "die"),
        "kurs" to ("دوره" to "der"),
        "besuch" to ("ملاقات/دیدار" to "der"),
    )
}
