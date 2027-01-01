package com.kazemieh.vajehban.linguistics

// Stable IDs are stored in bookmarks and history. Levels are editorial estimates.
internal val transportEntries = listOf(
    DictEntryModel(
        id = 66, lemma = "Zug", pos = "اسم", article = "der", plural = "die Züge",
        ipa = "t͡suːk", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("قطار"),
        examples = listOf(
            DictExampleSentence("Der Zug fährt um acht Uhr ab.", "قطار ساعت هشت حرکت می‌کند.", "A1"),
            DictExampleSentence("Wann kommt der nächste Zug?", "قطار بعدی کی می‌رسد؟", "A1"),
        ),
        inflections = mapOf("züge" to "Plural"),
        relatedLemmas = listOf("Bahnhof", "Gleis"),
    ),
    DictEntryModel(
        id = 67, lemma = "Gleis", pos = "اسم", article = "das", plural = "die Gleise",
        ipa = "ɡlaɪ̯s", cefrLevel = "A2", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("خط راه‌آهن"),
        examples = listOf(
            DictExampleSentence("Unser Zug fährt von Gleis drei ab.", "قطار ما از خط سه حرکت می‌کند.", "A2"),
            DictExampleSentence("Der Zug steht schon auf Gleis fünf.", "قطار همین حالا در خط پنج ایستاده است.", "A2"),
        ),
        inflections = mapOf("gleise" to "Plural"),
        relatedLemmas = listOf("Zug", "Bahnsteig"),
    ),
    DictEntryModel(
        id = 68, lemma = "Bahn", pos = "اسم", article = "die", plural = "die Bahnen",
        ipa = "baːn", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("راه‌آهن"),
        examples = listOf(
            DictExampleSentence("Ich fahre mit der Bahn nach Köln.", "با قطار به کلن می‌روم.", "A1"),
            DictExampleSentence("Die Bahn bringt uns direkt ins Zentrum.", "قطار ما را مستقیم به مرکز شهر می‌برد.", "A1"),
        ),
        inflections = mapOf("bahnen" to "Plural"),
        relatedLemmas = listOf("Bahnhof", "Zug"),
    ),
    DictEntryModel(
        id = 69, lemma = "Bahnsteig", pos = "اسم", article = "der", plural = "die Bahnsteige",
        ipa = "ˈbaːnˌʃtaɪ̯k", cefrLevel = "A2", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("سکوی قطار"),
        examples = listOf(
            DictExampleSentence("Wir warten auf dem Bahnsteig.", "روی سکوی قطار منتظریم.", "A2"),
            DictExampleSentence("Auf dem Bahnsteig ist es kalt.", "روی سکوی قطار هوا سرد است.", "A2"),
        ),
        inflections = mapOf("bahnsteige" to "Plural"),
        relatedLemmas = listOf("Bahnhof", "Gleis"),
    ),
    DictEntryModel(
        id = 70, lemma = "Fahrkarte", pos = "اسم", article = "die", plural = "die Fahrkarten",
        ipa = "ˈfaːɐ̯ˌkaʁtə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("بلیت"),
        examples = listOf(
            DictExampleSentence("Wo kann ich eine Fahrkarte kaufen?", "از کجا می‌توانم بلیت بخرم؟", "A1"),
            DictExampleSentence("Zeigen Sie mir bitte Ihre Fahrkarte.", "لطفاً بلیتتان را به من نشان دهید.", "A1"),
        ),
        inflections = mapOf("fahrkarten" to "Plural"),
        relatedLemmas = listOf("Zug", "Fahrplan"),
    ),
    DictEntryModel(
        id = 71, lemma = "Fahrplan", pos = "اسم", article = "der", plural = "die Fahrpläne",
        ipa = "ˈfaːɐ̯ˌplaːn", cefrLevel = "A2", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("برنامهٔ حرکت"),
        examples = listOf(
            DictExampleSentence("Der neue Fahrplan gilt ab Montag.", "برنامهٔ جدید حرکت از دوشنبه اجرا می‌شود.", "A2"),
            DictExampleSentence("Ich sehe im Fahrplan nach.", "برنامهٔ حرکت را نگاه می‌کنم.", "A2"),
        ),
        inflections = mapOf("fahrpläne" to "Plural"),
        relatedLemmas = listOf("Haltestelle", "Zug"),
    ),
    DictEntryModel(
        id = 72, lemma = "Haltestelle", pos = "اسم", article = "die", plural = "die Haltestellen",
        ipa = "ˈhaltəˌʃtɛlə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("ایستگاه اتوبوس یا تراموا"),
        examples = listOf(
            DictExampleSentence("An der nächsten Haltestelle steigen wir aus.", "ایستگاه بعدی پیاده می‌شویم.", "A1"),
            DictExampleSentence("Wie heißt diese Haltestelle?", "نام این ایستگاه چیست؟", "A1"),
        ),
        inflections = mapOf("haltestellen" to "Plural"),
        relatedLemmas = listOf("Fahrplan", "Bahnhof"),
    ),
    DictEntryModel(
        id = 73, lemma = "Umstieg", pos = "اسم", article = "der", plural = "die Umstiege",
        ipa = "ˈʊmˌʃtiːk", cefrLevel = "B1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("تعویض وسیلهٔ نقلیه"),
        examples = listOf(DictExampleSentence("Für den Umstieg haben wir zehn Minuten Zeit.", "برای عوض کردن قطار ده دقیقه وقت داریم.", "B1")),
        inflections = mapOf("umstiege" to "Plural"),
        relatedLemmas = listOf("Bahnsteig", "Fahrplan"),
    ),
    DictEntryModel(
        id = 74, lemma = "Hauptbahnhof", pos = "اسم", article = "der", plural = "die Hauptbahnhöfe",
        ipa = "ˈhaʊ̯ptbaːnˌhoːf", cefrLevel = "A2", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("ایستگاه مرکزی قطار"),
        examples = listOf(
            DictExampleSentence("Wir treffen uns vor dem Hauptbahnhof.", "جلوی ایستگاه مرکزی قطار همدیگر را می‌بینیم.", "A2"),
            DictExampleSentence("Der Hauptbahnhof ist nicht weit.", "ایستگاه مرکزی قطار دور نیست.", "A2"),
        ),
        inflections = mapOf("hauptbahnhöfe" to "Plural"),
        relatedLemmas = listOf("Bahnhof", "Bahnsteig"),
    ),
    DictEntryModel(
        id = 75, lemma = "U-Bahn", pos = "اسم", article = "die", plural = "die U-Bahnen",
        ipa = "ˈuːˌbaːn", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("مترو"),
        examples = listOf(
            DictExampleSentence("Ich fahre mit der U-Bahn zur Arbeit.", "با مترو به محل کار می‌روم.", "A1"),
            DictExampleSentence("Die letzte U-Bahn fährt um Mitternacht.", "آخرین مترو نیمه‌شب حرکت می‌کند.", "A1"),
        ),
        inflections = mapOf("u-bahnen" to "Plural"),
        relatedLemmas = listOf("Bahn", "Umstieg"),
    ),
    DictEntryModel(
        id = 76, lemma = "S-Bahn", pos = "اسم", article = "die", plural = "die S-Bahnen",
        ipa = "ˈɛsˌbaːn", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("قطار شهری و حومه"),
        examples = listOf(
            DictExampleSentence("Die S-Bahn hält am Flughafen.", "قطار حومه در فرودگاه توقف می‌کند.", "A1"),
            DictExampleSentence("Wir nehmen die S-Bahn zum Stadion.", "با قطار شهری به ورزشگاه می‌رویم.", "A1"),
        ),
        inflections = mapOf("s-bahnen" to "Plural"),
        relatedLemmas = listOf("U-Bahn", "Hauptbahnhof"),
    ),
    DictEntryModel(
        id = 77, lemma = "Bahnkarte", pos = "اسم", article = "die", plural = "die Bahnkarten",
        ipa = "ˈbaːnˌkaʁtə", cefrLevel = "A2", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("بلیت قطار", "بلیط قطار"),
        examples = listOf(DictExampleSentence("Ich kaufe meine Bahnkarte am Automaten.", "بلیت قطارم را از دستگاه می‌خرم.", "A2")),
        inflections = mapOf("bahnkarten" to "Plural"),
        relatedLemmas = listOf("Bahn", "Zug", "Bahnhof"),
    ),
)
