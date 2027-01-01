package com.kazemieh.vajehban.linguistics

private fun nounSense(
    id: Long, article: String, lemma: String, plural: String, ipa: String,
    meaning: String, de: String, fa: String,
) = DictEntryModel(
    id = id, lemma = lemma, article = article, plural = "die $plural", pos = "اسم",
    ipa = ipa, cefrLevel = "A2", freqRank = null, separateSense = true,
    meaningsFa = listOf(meaning), inflections = mapOf(plural to "Plural"),
    examples = listOf(DictExampleSentence(de, fa)),
)

internal val contrastEntries = listOf(
    nounSense(10001, "die", "Bank", "Banken", "baŋk", "بانک",
        "Die Bank öffnet um neun.", "بانک ساعت نه باز می‌شود."),
    nounSense(10002, "die", "Bank", "Bänke", "baŋk", "نیمکت",
        "Wir sitzen auf einer Bank im Park.", "روی نیمکتی در پارک نشسته‌ایم."),
    nounSense(10003, "der", "See", "Seen", "zeː", "دریاچه",
        "Der See ist im Winter oft zugefroren.", "دریاچه در زمستان اغلب یخ می‌بندد."),
    DictEntryModel(
        id = 10004, lemma = "See", article = "die", pos = "اسم", ipa = "zeː",
        cefrLevel = "B1", freqRank = null, separateSense = true, meaningsFa = listOf("دریا"),
        examples = listOf(DictExampleSentence("Die See ist heute ruhig.", "دریا امروز آرام است.", "B1")),
    ),
    nounSense(10005, "das", "Schloss", "Schlösser", "ʃlɔs", "قفل",
        "Der Schlüssel passt nicht ins Schloss.", "کلید به قفل نمی‌خورد."),
    nounSense(10006, "das", "Schloss", "Schlösser", "ʃlɔs", "کاخ",
        "Wir besuchen das Schloss am Sonntag.", "یکشنبه از کاخ بازدید می‌کنیم."),
    nounSense(10007, "die", "Straße", "Straßen", "ˈʃtʁaːsə", "خیابان",
        "Diese Straße führt zum Markt.", "این خیابان به بازار می‌رسد."),
)
