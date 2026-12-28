package com.kazemieh.vajehban.linguistics

import kotlinx.serialization.Serializable

@Serializable
data class DictExampleSentence(
    val de: String,
    val fa: String,
    val level: String = "A2",
)

@Serializable
data class VerbConjugationTable(
    val praesens: List<Pair<String, String>>,
    val praeteritum: List<Pair<String, String>>,
    val perfekt: List<Pair<String, String>>,
    val konjunktiv2: List<Pair<String, String>>,
)

@Serializable
data class NounDeclensionTable(
    val nominativ: Pair<String, String>,
    val akkusativ: Pair<String, String>,
    val dativ: Pair<String, String>,
    val genitiv: Pair<String, String>,
)

@Serializable
data class DictEntryModel(
    val id: Long,
    val lemma: String,
    val pos: String,
    val article: String? = null,
    val plural: String? = null,
    val syllables: String? = null,
    val ipa: String,
    val cefrLevel: String,
    val freqRank: Int,
    val accentTag: String = "DE · Lingua Libre",
    val meaningsFa: List<String>,
    val etymologyFa: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val collocations: List<Pair<String, String>> = emptyList(),
    val examples: List<DictExampleSentence> = emptyList(),
    val inflections: Map<String, String> = emptyMap(),
    val conjugation: VerbConjugationTable? = null,
    val declension: NounDeclensionTable? = null,
)

data class DictionarySearchHit(
    val entry: DictEntryModel,
    val matchedInflectionTag: String? = null,
)

object OfflineDictionaryEngine {

    val entries: List<DictEntryModel> = listOf(
        DictEntryModel(
            id = 1, lemma = "gehen", pos = "فعل (بی‌قاعده)", ipa = "ˈɡeːən", cefrLevel = "A1", freqRank = 18,
            syllables = "ge·hen",
            meaningsFa = listOf("رفتن", "پیاده رفتن", "پیش رفتن / خوب بودن (Wie geht's?)"),
            etymologyFa = "از آلمانی میانه gēn و ریشه‌ی هندواروپایی به معنای گام برداشتن.",
            synonyms = listOf("laufen", "spazieren", "fahren"),
            antonyms = listOf("kommen", "bleiben", "stehen"),
            collocations = listOf("zu Fuß gehen" to "پیاده رفتن", "ins Kino gehen" to "به سینما رفتن", "es geht mir gut" to "حالم خوب است"),
            examples = listOf(
                DictExampleSentence("Ich gehe heute in die Schule.", "امروز به مدرسه می‌روم.", "A1"),
                DictExampleSentence("Wie geht es dir?", "حالت چطور است؟", "A1"),
                DictExampleSentence("Wir sind gestern spazieren gegangen.", "دیروز پیاده‌روی رفتیم.", "A2"),
                DictExampleSentence("Es geht um eine wichtige Entscheidung.", "موضوع بر سر یک تصمیم مهم است.", "B1"),
            ),
            inflections = mapOf("gehe" to "Präsens 1.Sg", "gehst" to "Präsens 2.Sg", "geht" to "Präsens 3.Sg", "ging" to "Präteritum 1/3.Sg", "gingen" to "Präteritum Pl", "gegangen" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "gehe", "du" to "gehst", "er/sie/es" to "geht", "wir" to "gehen", "ihr" to "geht", "sie/Sie" to "gehen"),
                praeteritum = listOf("ich" to "ging", "du" to "gingst", "er/sie/es" to "ging", "wir" to "gingen", "ihr" to "gingt", "sie/Sie" to "gingen"),
                perfekt = listOf("ich" to "bin gegangen", "du" to "bist gegangen", "er/sie/es" to "ist gegangen", "wir" to "sind gegangen", "ihr" to "seid gegangen", "sie/Sie" to "sind gegangen"),
                konjunktiv2 = listOf("ich" to "ginge", "du" to "gingest", "er/sie/es" to "ginge", "wir" to "gingen", "ihr" to "ginget", "sie/Sie" to "gingen"),
            ),
        ),
        DictEntryModel(
            id = 2, lemma = "Haus", pos = "اسم", article = "das", plural = "die Häuser", syllables = "Haus",
            ipa = "haʊ̯s", cefrLevel = "A1", freqRank = 42,
            meaningsFa = listOf("خانه، منزل", "ساختمان"),
            etymologyFa = "از آلمانی قدیم hūs؛ هم‌ریشه با house در انگلیسی.",
            synonyms = listOf("Gebäude", "Wohnung", "Heim"),
            antonyms = listOf("Straße", "Freie"),
            collocations = listOf("zu Hause sein" to "در خانه بودن", "nach Hause gehen" to "به خانه رفتن", "ein Haus bauen" to "خانه ساختن"),
            examples = listOf(
                DictExampleSentence("Das Haus ist groß und hell.", "خانه بزرگ و روشن است.", "A1"),
                DictExampleSentence("Ich bleibe heute zu Hause.", "امروز در خانه می‌مانم.", "A1"),
                DictExampleSentence("Nach der Arbeit fahre ich direkt nach Hause.", "بعد از کار مستقیم به خانه می‌روم.", "A2"),
            ),
            inflections = mapOf("häuser" to "Plural", "hauses" to "Genitiv Sg", "häusern" to "Dativ Pl"),
            declension = NounDeclensionTable(
                nominativ = "das Haus" to "die Häuser",
                akkusativ = "das Haus" to "die Häuser",
                dativ = "dem Haus" to "den Häusern",
                genitiv = "des Hauses" to "der Häuser",
            ),
        ),
        DictEntryModel(
            id = 3, lemma = "sprechen", pos = "فعل (بی‌قاعده)", syllables = "spre·chen",
            ipa = "ˈʃpʁɛçn̩", cefrLevel = "A1", freqRank = 65,
            meaningsFa = listOf("صحبت کردن، حرف زدن", "تکلم به یک زبان"),
            etymologyFa = "از آلمانی قدیم sprehhan؛ هم‌ریشه با speak در انگلیسی.",
            synonyms = listOf("reden", "sagen", "erzählen"),
            antonyms = listOf("schweigen", "zuhören"),
            collocations = listOf("Deutsch sprechen" to "آلمانی صحبت کردن", "mit jemandem sprechen" to "با کسی صحبت کردن", "über ein Thema sprechen" to "درباره‌ی موضوعی صحبت کردن"),
            examples = listOf(
                DictExampleSentence("Ich spreche ein bisschen Deutsch.", "کمی آلمانی صحبت می‌کنم.", "A1"),
                DictExampleSentence("Er spricht drei Sprachen fließend.", "او به سه زبان روان صحبت می‌کند.", "A2"),
                DictExampleSentence("Wir müssen über dieses Problem sprechen.", "باید درباره‌ی این مشکل صحبت کنیم.", "B1"),
            ),
            inflections = mapOf("sprichst" to "Präsens 2.Sg", "spricht" to "Präsens 3.Sg", "sprach" to "Präteritum", "gesprochen" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "spreche", "du" to "sprichst", "er/sie/es" to "spricht", "wir" to "sprechen", "ihr" to "sprecht", "sie/Sie" to "sprechen"),
                praeteritum = listOf("ich" to "sprach", "du" to "sprachst", "er/sie/es" to "sprach", "wir" to "sprachen", "ihr" to "spracht", "sie/Sie" to "sprachen"),
                perfekt = listOf("ich" to "habe gesprochen", "du" to "hast gesprochen", "er/sie/es" to "hat gesprochen", "wir" to "haben gesprochen", "ihr" to "habt gesprochen", "sie/Sie" to "haben gesprochen"),
                konjunktiv2 = listOf("ich" to "spräche", "du" to "sprächest", "er/sie/es" to "spräche", "wir" to "sprächen", "ihr" to "sprächet", "sie/Sie" to "sprächen"),
            ),
        ),
        DictEntryModel(
            id = 4, lemma = "Arbeit", pos = "اسم", article = "die", plural = "die Arbeiten", syllables = "Ar·beit",
            ipa = "ˈaʁbaɪ̯t", cefrLevel = "A1", freqRank = 54,
            meaningsFa = listOf("کار، شغل", "تلاش و زحمت", "اثر یا تکلیف"),
            etymologyFa = "از آلمانی میانه arebeit به معنای رنج و کوشش.",
            synonyms = listOf("Beruf", "Job", "Tätigkeit"),
            antonyms = listOf("Freizeit", "Urlaub", "Pause"),
            collocations = listOf("zur Arbeit gehen" to "سر کار رفتن", "Arbeit suchen" to "دنبال کار گشتن", "harte Arbeit" to "کار سخت"),
            examples = listOf(
                DictExampleSentence("Die Arbeit macht mir Spaß.", "از کارم لذت می‌برم.", "A1"),
                DictExampleSentence("Er sucht eine neue Arbeit in Berlin.", "او دنبال کار جدیدی در برلین می‌گردد.", "A2"),
            ),
            inflections = mapOf("arbeiten" to "Plural / Verb"),
            declension = NounDeclensionTable(
                nominativ = "die Arbeit" to "die Arbeiten",
                akkusativ = "die Arbeit" to "die Arbeiten",
                dativ = "der Arbeit" to "den Arbeiten",
                genitiv = "der Arbeit" to "der Arbeiten",
            ),
        ),
        DictEntryModel(
            id = 5, lemma = "Schmetterling", pos = "اسم", article = "der", plural = "die Schmetterlinge", syllables = "Schmet·ter·ling",
            ipa = "ˈʃmɛtɐlɪŋ", cefrLevel = "B1", freqRank = 4120,
            meaningsFa = listOf("پروانه"),
            etymologyFa = "برگرفته از واژه‌ی قدیمی Schmetten (خامه/شیر) چون باور قدیم بود پروانه‌ها به سراغ خامه می‌آیند.",
            synonyms = listOf("Falter"),
            collocations = listOf("Schmetterlinge im Bauch haben" to "دلشوره و هیجان عاشقانه داشتن"),
            examples = listOf(
                DictExampleSentence("Der Schmetterling ist sehr bunt.", "پروانه خیلی رنگارنگ است.", "A2"),
                DictExampleSentence("Im Frühling sieht man viele Schmetterlinge im Garten.", "در بهار پروانه‌های زیادی در باغ دیده می‌شود.", "B1"),
            ),
            inflections = mapOf("schmetterlinge" to "Plural"),
            declension = NounDeclensionTable(
                nominativ = "der Schmetterling" to "die Schmetterlinge",
                akkusativ = "den Schmetterling" to "die Schmetterlinge",
                dativ = "dem Schmetterling" to "den Schmetterlingen",
                genitiv = "des Schmetterlings" to "der Schmetterlinge",
            ),
        ),
        DictEntryModel(
            id = 6, lemma = "essen", pos = "فعل (بی‌قاعده)", syllables = "es·sen",
            ipa = "ˈɛsn̩", cefrLevel = "A1", freqRank = 95,
            meaningsFa = listOf("خوردن (برای انسان)", "غذا خوردن"),
            synonyms = listOf("speisen", "frühstücken"),
            antonyms = listOf("fasten", "hungern"),
            collocations = listOf("zu Mittag essen" to "ناهار خوردن", "zu Abend essen" to "شام خوردن"),
            examples = listOf(
                DictExampleSentence("Am Morgen esse ich Brot und Käse.", "صبح نان و پنیر می‌خورم.", "A1"),
                DictExampleSentence("Hast du schon gegessen?", "آیا قبلاً غذا خورده‌ای؟", "A2"),
            ),
            inflections = mapOf("isst" to "Präsens 2/3.Sg", "aß" to "Präteritum", "gegessen" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "esse", "du" to "isst", "er/sie/es" to "isst", "wir" to "essen", "ihr" to "esst", "sie/Sie" to "essen"),
                praeteritum = listOf("ich" to "aß", "du" to "aßt", "er/sie/es" to "aß", "wir" to "aßen", "ihr" to "aßt", "sie/Sie" to "aßen"),
                perfekt = listOf("ich" to "habe gegessen", "du" to "hast gegessen", "er/sie/es" to "hat gegessen", "wir" to "haben gegessen", "ihr" to "habt gegessen", "sie/Sie" to "haben gegessen"),
                konjunktiv2 = listOf("ich" to "äße", "du" to "äßest", "er/sie/es" to "äße", "wir" to "äßen", "ihr" to "äßet", "sie/Sie" to "äßen"),
            ),
        ),
        DictEntryModel(
            id = 7, lemma = "Entscheidung", pos = "اسم", article = "die", plural = "die Entscheidungen", syllables = "Ent·schei·dung",
            ipa = "ɛntˈʃaɪ̯dʊŋ", cefrLevel = "B1", freqRank = 510,
            meaningsFa = listOf("تصمیم، تصمیم‌گیری", "رأی و حکم"),
            etymologyFa = "از فعل entscheiden (جدا کردن/تصمیم گرفتن) + پایانه‌ی مؤنث‌ساز -ung.",
            synonyms = listOf("Beschluss", "Wahl", "Urteil"),
            antonyms = listOf("Zögern", "Unentschlossenheit"),
            collocations = listOf("eine Entscheidung treffen" to "تصمیم گرفتن", "vor einer Entscheidung stehen" to "بر سر دوراهی تصمیم بودن"),
            examples = listOf(
                DictExampleSentence("Ich muss eine wichtige Entscheidung treffen.", "باید یک تصمیم مهم بگیرم.", "B1"),
                DictExampleSentence("Diese Entscheidung war richtig.", "این تصمیم درست بود.", "B1"),
            ),
            inflections = mapOf("entscheidungen" to "Plural"),
            declension = NounDeclensionTable(
                nominativ = "die Entscheidung" to "die Entscheidungen",
                akkusativ = "die Entscheidung" to "die Entscheidungen",
                dativ = "der Entscheidung" to "den Entscheidungen",
                genitiv = "der Entscheidung" to "der Entscheidungen",
            ),
        ),
        DictEntryModel(
            id = 8, lemma = "Freund", pos = "اسم", article = "der", plural = "die Freunde", syllables = "Freund",
            ipa = "fʁɔɪ̯nt", cefrLevel = "A1", freqRank = 112,
            meaningsFa = listOf("دوست (مذکر)", "رفیق"),
            synonyms = listOf("Kumpel", "Bekannter", "Partner"),
            antonyms = listOf("Feind", "Gegner"),
            collocations = listOf("gute Freunde sein" to "دوستان صمیمی بودن", "Freunde finden" to "دوست پیدا کردن"),
            examples = listOf(
                DictExampleSentence("Er ist mein bester Freund.", "او بهترین دوست من است.", "A1"),
                DictExampleSentence("Ich treffe heute meine Freunde.", "امروز دوستانم را می‌بینم.", "A1"),
            ),
            inflections = mapOf("freunde" to "Plural", "freundin" to "Feminin"),
            declension = NounDeclensionTable(
                nominativ = "der Freund" to "die Freunde",
                akkusativ = "den Freund" to "die Freunde",
                dativ = "dem Freund" to "den Freunden",
                genitiv = "des Freundes" to "der Freunde",
            ),
        ),
        DictEntryModel(
            id = 9, lemma = "schön", pos = "صفت", syllables = "schön",
            ipa = "ʃøːn", cefrLevel = "A1", freqRank = 88,
            meaningsFa = listOf("زیبا، قشنگ", "خوب و دلپذیر (برای هوا/روز)"),
            synonyms = listOf("hübsch", "wunderbar", "attraktiv"),
            antonyms = listOf("hässlich", "schlecht"),
            collocations = listOf("schönes Wetter" to "هوای خوب", "Danke schön" to "خیلی ممنون"),
            examples = listOf(
                DictExampleSentence("Das Wetter ist heute sehr schön.", "هوا امروز خیلی خوب است.", "A1"),
                DictExampleSentence("Ich wünsche dir einen schönen Tag!", "روز خوبی برایت آرزو می‌کنم!", "A1"),
            ),
            inflections = mapOf("schöner" to "Komparativ", "schönsten" to "Superlativ", "schönes" to "Neutrum", "schöne" to "Fem/Pl"),
        ),
        DictEntryModel(
            id = 10, lemma = "Bibliothek", pos = "اسم", article = "die", plural = "die Bibliotheken", syllables = "Bi·b·li·o·thek",
            ipa = "biblioˈteːk", cefrLevel = "A2", freqRank = 1480,
            meaningsFa = listOf("کتابخانه"),
            etymologyFa = "از یونانی باستان bibliothēkē (جای نگهداری کتاب).",
            synonyms = listOf("Bücherei"),
            collocations = listOf("in die Bibliothek gehen" to "به کتابخانه رفتن", "ein Buch ausleihen" to "کتاب امانت گرفتن"),
            examples = listOf(
                DictExampleSentence("Ich lerne gern in der Bibliothek.", "دوست دارم در کتابخانه درس بخوانم.", "A2"),
            ),
            inflections = mapOf("bibliotheken" to "Plural"),
        ),
        DictEntryModel(
            id = 11, lemma = "Anmeldung", pos = "اسم", article = "die", plural = "die Anmeldungen", syllables = "An·mel·dung",
            ipa = "ˈanˌmɛldʊŋ", cefrLevel = "A2", freqRank = 1120,
            meaningsFa = listOf("ثبت‌نام", "ثبت آدرس محل سکونت در اداره‌ی آلمان"),
            etymologyFa = "از فعل anmelden + پایانه‌ی -ung (همیشه die).",
            synonyms = listOf("Registrierung", "Einschreibung"),
            antonyms = listOf("Abmeldung"),
            collocations = listOf("Anmeldung beim Bürgeramt" to "ثبت آدرس در اداره‌ی شهروندی", "Termin zur Anmeldung" to "وقت ثبت‌نام"),
            examples = listOf(
                DictExampleSentence("Für die Anmeldung brauche ich meinen Reisepass.", "برای ثبت آدرس به گذرنامه‌ام نیاز دارم.", "A2"),
            ),
            inflections = mapOf("anmeldungen" to "Plural"),
        ),
        DictEntryModel(
            id = 12, lemma = "lernen", pos = "فعل (باقاعده)", syllables = "ler·nen",
            ipa = "ˈlɛʁnən", cefrLevel = "A1", freqRank = 140,
            meaningsFa = listOf("یاد گرفتن، آموختن", "درس خواندن"),
            synonyms = listOf("studieren", "üben", "pauken"),
            antonyms = listOf("vergessen", "lehren"),
            collocations = listOf("Deutsch lernen" to "آلمانی یاد گرفتن", "auswendig lernen" to "از بر کردن"),
            examples = listOf(
                DictExampleSentence("Wir lernen jeden Tag neue Wörter.", "ما هر روز لغت‌های جدید یاد می‌گیریم.", "A1"),
                DictExampleSentence("Sie hat schnell Deutsch gelernt.", "او سریع آلمانی یاد گرفت.", "A2"),
            ),
            inflections = mapOf("lerne" to "Präsens 1.Sg", "lernt" to "Präsens 3.Sg", "lernte" to "Präteritum", "gelernt" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "lerne", "du" to "lernst", "er/sie/es" to "lernt", "wir" to "lernen", "ihr" to "lernt", "sie/Sie" to "lernen"),
                praeteritum = listOf("ich" to "lernte", "du" to "lerntest", "er/sie/es" to "lernte", "wir" to "lernten", "ihr" to "lerntet", "sie/Sie" to "lernten"),
                perfekt = listOf("ich" to "habe gelernt", "du" to "hast gelernt", "er/sie/es" to "hat gelernt", "wir" to "haben gelernt", "ihr" to "habt gelernt", "sie/Sie" to "haben gelernt"),
                konjunktiv2 = listOf("ich" to "würde lernen", "du" to "würdest lernen", "er/sie/es" to "würde lernen", "wir" to "würden lernen", "ihr" to "würdet lernen", "sie/Sie" to "würden lernen"),
            ),
        ),
        DictEntryModel(
            id = 13, lemma = "Wasser", pos = "اسم", article = "das", plural = "die Wässer", syllables = "Was·ser",
            ipa = "ˈvasɐ", cefrLevel = "A1", freqRank = 98,
            meaningsFa = listOf("آب"),
            synonyms = listOf("Trinkwasser", "Mineralwasser"),
            collocations = listOf("stilles Wasser" to "آب بدون گاز", "Wasser mit Kohlensäure" to "آب گازدار"),
            examples = listOf(
                DictExampleSentence("Ich hätte gern ein Glas stilles Wasser.", "یک لیوان آب بدون گاز می‌خواهم.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 14, lemma = "Apfel", pos = "اسم", article = "der", plural = "die Äpfel", syllables = "Ap·fel",
            ipa = "ˈap͡fl̩", cefrLevel = "A1", freqRank = 640,
            meaningsFa = listOf("سیب"),
            examples = listOf(DictExampleSentence("Der Apfel ist frisch und süß.", "سیب تازه و شیرین است.", "A1")),
            inflections = mapOf("äpfel" to "Plural", "apfels" to "Genitiv Sg"),
        ),
        DictEntryModel(
            id = 15, lemma = "Zeit", pos = "اسم", article = "die", plural = "die Zeiten", syllables = "Zeit",
            ipa = "t͡saɪ̯t", cefrLevel = "A1", freqRank = 31,
            meaningsFa = listOf("زمان، وقت", "دوره، عصر"),
            synonyms = listOf("Dauer", "Epoche", "Moment"),
            collocations = listOf("Zeit haben" to "وقت داشتن", "sich Zeit nehmen" to "برای خود وقت گذاشتن", "rechtzeitig" to "به‌موقع"),
            examples = listOf(
                DictExampleSentence("Ich habe heute leider keine Zeit.", "متأسفانه امروز وقت ندارم.", "A1"),
                DictExampleSentence("Die Zeit vergeht sehr schnell.", "زمان خیلی سریع می‌گذرد.", "A2"),
            ),
            inflections = mapOf("zeiten" to "Plural"),
        ),
    )

    fun search(
        query: String,
        cefrFilter: String? = null,
    ): List<DictionarySearchHit> {
        val trimmed = query.trim()
        val base = if (cefrFilter.isNullOrBlank() || cefrFilter == "همه") {
            entries
        } else {
            entries.filter { it.cefrLevel.equals(cefrFilter, ignoreCase = true) }
        }
        if (trimmed.isEmpty()) return base.sortedBy { it.freqRank }.map { DictionarySearchHit(it) }

        val normQuery = GermanLinguistics.normalizeSearchQuery(trimmed)
        val normPersian = GermanLinguistics.normalizePersian(trimmed)

        val hits = mutableListOf<DictionarySearchHit>()
        for (entry in base) {
            val lemmaFolded = GermanLinguistics.foldGermanUmlauts(entry.lemma)
            val faMatch = entry.meaningsFa.any { GermanLinguistics.normalizePersian(it).contains(normPersian) }
            if (lemmaFolded.contains(normQuery) || faMatch) {
                hits += DictionarySearchHit(entry)
                continue
            }
            val matchedInfl = entry.inflections.entries.firstOrNull { (form, _) ->
                GermanLinguistics.foldGermanUmlauts(form) == normQuery ||
                    GermanLinguistics.foldGermanUmlauts(form).startsWith(normQuery)
            }
            if (matchedInfl != null) {
                hits += DictionarySearchHit(entry, matchedInflectionTag = "${matchedInfl.key} (${matchedInfl.value})")
            }
        }
        return hits.sortedWith(
            compareBy<DictionarySearchHit> {
                val f = GermanLinguistics.foldGermanUmlauts(it.entry.lemma)
                when {
                    f == normQuery -> 0
                    f.startsWith(normQuery) -> 1
                    it.matchedInflectionTag != null -> 2
                    else -> 3
                }
            }.thenBy { it.entry.freqRank }
        )
    }

    fun lookupExactOrInflected(token: String): DictionarySearchHit? {
        val clean = token.trim().trim('.', ',', '!', '?', ';', ':', '"', '«', '»', '(', ')')
        if (clean.isEmpty()) return null
        val norm = GermanLinguistics.foldGermanUmlauts(clean)
        entries.firstOrNull { GermanLinguistics.foldGermanUmlauts(it.lemma) == norm }?.let {
            return DictionarySearchHit(it)
        }
        for (entry in entries) {
            val infl = entry.inflections.entries.firstOrNull { GermanLinguistics.foldGermanUmlauts(it.key) == norm }
            if (infl != null) return DictionarySearchHit(entry, "${infl.key} (${infl.value})")
        }
        return null
    }

    fun searchParallelExamples(query: String): List<DictExampleSentence> {
        val norm = GermanLinguistics.normalizeSearchQuery(query)
        val normFa = GermanLinguistics.normalizePersian(query)
        val all = entries.flatMap { it.examples }
        if (norm.isEmpty()) return all
        return all.filter { ex ->
            GermanLinguistics.foldGermanUmlauts(ex.de).contains(norm) ||
                GermanLinguistics.normalizePersian(ex.fa).contains(normFa)
        }
    }
}
