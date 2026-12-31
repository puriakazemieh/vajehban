package com.kazemieh.vajehban.linguistics

data class RequestCorrection(
    val revised: String,
    val phrase: String,
    val meaning: String,
    val articleChanged: Boolean,
    val verbChanged: Boolean,
)

// A narrow collocation list avoids guessing the case of an arbitrary noun or
// treating a past-tense "mochte" as a polite request without an infinitive.
private val requests = mapOf(
    "Termin vereinbaren" to "وقت ملاقات گرفتن",
    "Termin buchen" to "وقت رزرو کردن",
    "Kaffee bestellen" to "یک قهوه سفارش دادن",
    "Tee bestellen" to "یک چای سفارش دادن",
    "Kuchen kaufen" to "یک کیک خریدن",
    "Apfel kaufen" to "یک سیب خریدن",
    "Zug nehmen" to "با قطار رفتن",
    "Tisch reservieren" to "یک میز رزرو کردن",
    "Freund besuchen" to "به دیدن یک دوست رفتن",
)

private val requestPattern = Regex(
    """\b([Ii]ch) (möchte|mochte|will) (ein|einen) ([a-zA-ZäöüßÄÖÜ]+ [a-zA-ZäöüßÄÖÜ]+)(?=[.!?]|$)""",
)

fun correctRequest(text: String): RequestCorrection? {
    for (match in requestPattern.findAll(text)) {
        val (subject, verb, article, collocation) = match.destructured
        val meaning = requests[collocation] ?: continue
        if (article == "einen" && verb != "mochte") continue
        val phrase = "einen $collocation"
        val corrected = if (verb == "mochte") "möchte" else verb
        return RequestCorrection(
            text.replaceRange(match.range, "$subject $corrected $phrase"), phrase, meaning,
            articleChanged = article == "ein", verbChanged = verb == "mochte",
        )
    }
    return null
}
