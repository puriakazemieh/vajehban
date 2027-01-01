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
) {
    fun futurI(infinitive: String): List<Pair<String, String>> = listOf(
        "ich" to "werde $infinitive", "du" to "wirst $infinitive", "er/sie/es" to "wird $infinitive",
        "wir" to "werden $infinitive", "ihr" to "werdet $infinitive", "sie/Sie" to "werden $infinitive",
    )
}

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
    val freqRank: Int?,
    val accentTag: String = "DE",
    val separateSense: Boolean = false,
    val meaningsFa: List<String>,
    val etymologyFa: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val collocations: List<Pair<String, String>> = emptyList(),
    val examples: List<DictExampleSentence> = emptyList(),
    val inflections: Map<String, String> = emptyMap(),
    val conjugation: VerbConjugationTable? = null,
    val declension: NounDeclensionTable? = null,
    val relatedLemmas: List<String> = emptyList(),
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
                DictExampleSentence("Wir gehen zu Fuß zum Markt.", "پیاده به بازار می‌رویم.", "A1"),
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
                DictExampleSentence("Vor unserem Haus steht ein Baum.", "جلوی خانهٔ ما درختی هست.", "A1"),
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
                DictExampleSentence("Hast du schon gegessen?", "غذا خورده‌ای؟", "A2"),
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
                DictExampleSentence("Das ist ein schönes Bild.", "این تصویر زیبایی است.", "A1"),
                DictExampleSentence("Die Blumen sind schön.", "گل‌ها زیبا هستند.", "A1"),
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
                DictExampleSentence("Die Bibliothek öffnet um neun Uhr.", "کتابخانه ساعت نه باز می‌شود.", "A2"),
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
                DictExampleSentence("Das Wasser ist noch kalt.", "آب هنوز سرد است.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 14, lemma = "Apfel", pos = "اسم", article = "der", plural = "die Äpfel", syllables = "Ap·fel",
            ipa = "ˈap͡fl̩", cefrLevel = "A1", freqRank = 640,
            meaningsFa = listOf("سیب"),
            examples = listOf(
                DictExampleSentence("Der Apfel ist frisch und süß.", "سیب تازه و شیرین است.", "A1"),
                DictExampleSentence("Ich schneide den Apfel in vier Stücke.", "سیب را به چهار قسمت می‌برم.", "A1"),
            ),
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
        DictEntryModel(
            id = 16, lemma = "Buch", pos = "اسم", article = "das", plural = "die Bücher", syllables = "Buch",
            ipa = "buːx", cefrLevel = "A1", freqRank = 72,
            meaningsFa = listOf("کتاب"),
            synonyms = listOf("Werk", "Band"),
            collocations = listOf("ein Buch lesen" to "کتاب خواندن", "ein Buch ausleihen" to "کتاب امانت گرفتن"),
            examples = listOf(
                DictExampleSentence("Ich lese jeden Abend ein Buch.", "هر شب یک کتاب می‌خوانم.", "A1"),
                DictExampleSentence("Die Bücher liegen auf dem Tisch.", "کتاب‌ها روی میز هستند.", "A1"),
            ),
            inflections = mapOf("bücher" to "Plural", "buches" to "Genitiv Sg", "büchern" to "Dativ Pl"),
            declension = NounDeclensionTable(
                nominativ = "das Buch" to "die Bücher",
                akkusativ = "das Buch" to "die Bücher",
                dativ = "dem Buch" to "den Büchern",
                genitiv = "des Buches" to "der Bücher",
            ),
        ),
        DictEntryModel(
            id = 17, lemma = "Tag", pos = "اسم", article = "der", plural = "die Tage", syllables = "Tag",
            ipa = "taːk", cefrLevel = "A1", freqRank = 29,
            meaningsFa = listOf("روز"),
            synonyms = listOf("Datum", "Tageszeit"),
            antonyms = listOf("Nacht"),
            collocations = listOf("Guten Tag" to "روز بخیر", "jeden Tag" to "هر روز", "den ganzen Tag" to "تمام روز"),
            examples = listOf(
                DictExampleSentence("Guten Tag, wie kann ich Ihnen helfen?", "روز بخیر، چطور می‌توانم کمکتان کنم؟", "A1"),
                DictExampleSentence("Er arbeitet jeden Tag acht Stunden.", "او هر روز هشت ساعت کار می‌کند.", "A1"),
            ),
            inflections = mapOf("tage" to "Plural", "tages" to "Genitiv Sg", "tagen" to "Dativ Pl"),
        ),
        DictEntryModel(
            id = 18, lemma = "kommen", pos = "فعل (بی‌قاعده)", syllables = "kom·men",
            ipa = "ˈkɔmən", cefrLevel = "A1", freqRank = 24,
            meaningsFa = listOf("آمدن", "اهل جایی بودن"),
            antonyms = listOf("gehen", "bleiben"),
            collocations = listOf("aus dem Iran kommen" to "اهل ایران بودن", "nach Hause kommen" to "به خانه آمدن"),
            examples = listOf(
                DictExampleSentence("Meine Eltern kommen morgen.", "پدر و مادرم فردا می‌آیند.", "A1"),
                DictExampleSentence("Wann kommst du zu uns?", "کی پیش ما می‌آیی؟", "A1"),
                DictExampleSentence("Ich komme aus dem Iran.", "من اهل ایران هستم.", "A1"),
                DictExampleSentence("Der Zug kommt pünktlich an.", "قطار سر وقت می‌رسد.", "A2"),
            ),
            inflections = mapOf("komme" to "Präsens 1.Sg", "kommst" to "Präsens 2.Sg", "kommt" to "Präsens 3.Sg", "kam" to "Präteritum", "gekommen" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "komme", "du" to "kommst", "er/sie/es" to "kommt", "wir" to "kommen", "ihr" to "kommt", "sie/Sie" to "kommen"),
                praeteritum = listOf("ich" to "kam", "du" to "kamst", "er/sie/es" to "kam", "wir" to "kamen", "ihr" to "kamt", "sie/Sie" to "kamen"),
                perfekt = listOf("ich" to "bin gekommen", "du" to "bist gekommen", "er/sie/es" to "ist gekommen", "wir" to "sind gekommen", "ihr" to "seid gekommen", "sie/Sie" to "sind gekommen"),
                konjunktiv2 = listOf("ich" to "käme", "du" to "kämest", "er/sie/es" to "käme", "wir" to "kämen", "ihr" to "kämet", "sie/Sie" to "kämen"),
            ),
        ),
        DictEntryModel(
            id = 19, lemma = "sagen", pos = "فعل (باقاعده)", syllables = "sa·gen",
            ipa = "ˈzaːɡn̩", cefrLevel = "A1", freqRank = 26,
            meaningsFa = listOf("گفتن", "بیان کردن"),
            synonyms = listOf("sprechen", "erzählen", "mitteilen"),
            antonyms = listOf("schweigen"),
            collocations = listOf("die Wahrheit sagen" to "راست گفتن", "Bescheid sagen" to "اطلاع دادن"),
            examples = listOf(
                DictExampleSentence("Kannst du das bitte noch einmal sagen?", "می‌توانی لطفاً آن را یک بار دیگر بگویی؟", "A1"),
                DictExampleSentence("Er hat mir Bescheid gesagt.", "او به من اطلاع داد.", "A2"),
            ),
            inflections = mapOf("sage" to "Präsens 1.Sg", "sagst" to "Präsens 2.Sg", "sagt" to "Präsens 3.Sg", "sagte" to "Präteritum", "gesagt" to "Partizip II"),
        ),
        DictEntryModel(
            id = 20, lemma = "groß", pos = "صفت", syllables = "groß",
            ipa = "ɡʁoːs", cefrLevel = "A1", freqRank = 38,
            meaningsFa = listOf("بزرگ", "قدبلند"),
            antonyms = listOf("klein"),
            examples = listOf(
                DictExampleSentence("Berlin ist eine sehr große Stadt.", "برلین شهر بسیار بزرگی است.", "A1"),
                DictExampleSentence("Der Tisch ist zu groß für die Küche.", "میز برای آشپزخانه زیادی بزرگ است.", "A1"),
            ),
            inflections = mapOf("größer" to "Komparativ", "größten" to "Superlativ", "große" to "Fem/Pl", "großen" to "Akk/Dat"),
        ),
        DictEntryModel(
            id = 21, lemma = "klein", pos = "صفت", syllables = "klein",
            ipa = "klaɪ̯n", cefrLevel = "A1", freqRank = 59,
            meaningsFa = listOf("کوچک", "خرد"),
            antonyms = listOf("groß"),
            examples = listOf(
                DictExampleSentence("Meine Wohnung ist klein, aber gemütlich.", "آپارتمانم کوچک اما دنج است.", "A1"),
                DictExampleSentence("Wir suchen ein kleines Café.", "دنبال یک کافهٔ کوچک می‌گردیم.", "A1"),
            ),
            inflections = mapOf("kleiner" to "Komparativ", "kleinsten" to "Superlativ", "kleine" to "Fem/Pl"),
        ),
        DictEntryModel(
            id = 22, lemma = "gut", pos = "صفت / قید", syllables = "gut",
            ipa = "ɡuːt", cefrLevel = "A1", freqRank = 15,
            meaningsFa = listOf("خوب", "مناسب"),
            antonyms = listOf("schlecht"),
            collocations = listOf("gute Idee" to "ایده‌ی خوب", "mir geht es gut" to "حالم خوب است"),
            examples = listOf(
                DictExampleSentence("Das ist eine sehr gute Idee!", "این ایده‌ی خیلی خوبی است!", "A1"),
                DictExampleSentence("Die Suppe schmeckt gut.", "سوپ خوشمزه است.", "A1"),
            ),
            inflections = mapOf("besser" to "Komparativ", "besten" to "Superlativ", "gute" to "Fem/Pl", "guten" to "Akk/Dat"),
        ),
        DictEntryModel(
            id = 23, lemma = "Reise", pos = "اسم", article = "die", plural = "die Reisen", syllables = "Rei·se",
            ipa = "ˈʁaɪ̯zə", cefrLevel = "A1", freqRank = 390,
            meaningsFa = listOf("سفر، مسافرت"),
            synonyms = listOf("Fahrt", "Ausflug", "Urlaub"),
            collocations = listOf("eine Reise machen" to "سفر رفتن", "Gute Reise!" to "سفر بخیر!"),
            examples = listOf(
                DictExampleSentence("Wir planen eine Reise nach München.", "برای سفر به مونیخ برنامه‌ریزی می‌کنیم.", "A2"),
                DictExampleSentence("Wie lange dauert die Reise?", "سفر چقدر طول می‌کشد؟", "A1"),
            ),
            inflections = mapOf("reisen" to "Plural / Verb"),
        ),
        DictEntryModel(
            id = 24, lemma = "wichtig", pos = "صفت", syllables = "wich·tig",
            ipa = "ˈvɪçtɪç", cefrLevel = "A1", freqRank = 122,
            meaningsFa = listOf("مهم، حیاتی"),
            synonyms = listOf("bedeutend", "wesentlich"),
            antonyms = listOf("unwichtig", "egal"),
            examples = listOf(
                DictExampleSentence("Pünktlichkeit ist in Deutschland sehr wichtig.", "وقت‌شناسی در آلمان بسیار مهم است.", "A2"),
                DictExampleSentence("Diese Nummer ist wichtig für dich.", "این شماره برایت مهم است.", "A1"),
            ),
            inflections = mapOf("wichtiger" to "Komparativ", "wichtigsten" to "Superlativ", "wichtige" to "Fem/Pl"),
        ),
        DictEntryModel(
            id = 25, lemma = "sein", pos = "فعل (کمکی/بی‌قاعده)", syllables = "sein",
            ipa = "zaɪ̯n", cefrLevel = "A1", freqRank = 1,
            meaningsFa = listOf("بودن", "هستن"),
            examples = listOf(
                DictExampleSentence("Ich bin müde.", "من خسته هستم.", "A1"),
                DictExampleSentence("Wir sind heute in Köln.", "امروز در کلن هستیم.", "A1"),
            ),
            inflections = mapOf("bin" to "Präsens 1.Sg", "bist" to "Präsens 2.Sg", "ist" to "Präsens 3.Sg", "sind" to "Präsens 1/3.Pl", "war" to "Präteritum", "gewesen" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "bin", "du" to "bist", "er/sie/es" to "ist", "wir" to "sind", "ihr" to "seid", "sie/Sie" to "sind"),
                praeteritum = listOf("ich" to "war", "du" to "warst", "er/sie/es" to "war", "wir" to "waren", "ihr" to "wart", "sie/Sie" to "waren"),
                perfekt = listOf("ich" to "bin gewesen", "du" to "bist gewesen", "er/sie/es" to "ist gewesen", "wir" to "sind gewesen", "ihr" to "seid gewesen", "sie/Sie" to "sind gewesen"),
                konjunktiv2 = listOf("ich" to "wäre", "du" to "wärest", "er/sie/es" to "wäre", "wir" to "wären", "ihr" to "wäret", "sie/Sie" to "wären"),
            ),
        ),
        DictEntryModel(
            id = 26, lemma = "haben", pos = "فعل (کمکی/بی‌قاعده)", syllables = "ha·ben",
            ipa = "ˈhaːbn̩", cefrLevel = "A1", freqRank = 2,
            meaningsFa = listOf("داشتن"),
            examples = listOf(
                DictExampleSentence("Ich habe einen Termin.", "من یک قرار ملاقات دارم.", "A1"),
                DictExampleSentence("Habt ihr noch Zeit?", "هنوز وقت دارید؟", "A1"),
            ),
            inflections = mapOf("habe" to "Präsens 1.Sg", "hast" to "Präsens 2.Sg", "hat" to "Präsens 3.Sg", "hatte" to "Präteritum", "gehabt" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "habe", "du" to "hast", "er/sie/es" to "hat", "wir" to "haben", "ihr" to "habt", "sie/Sie" to "haben"),
                praeteritum = listOf("ich" to "hatte", "du" to "hattest", "er/sie/es" to "hatte", "wir" to "hatten", "ihr" to "hattet", "sie/Sie" to "hatten"),
                perfekt = listOf("ich" to "habe gehabt", "du" to "hast gehabt", "er/sie/es" to "hat gehabt", "wir" to "haben gehabt", "ihr" to "habt gehabt", "sie/Sie" to "haben gehabt"),
                konjunktiv2 = listOf("ich" to "hätte", "du" to "hättest", "er/sie/es" to "hätte", "wir" to "hätten", "ihr" to "hättet", "sie/Sie" to "hätten"),
            ),
        ),
        DictEntryModel(
            id = 27, lemma = "machen", pos = "فعل (باقاعده)", syllables = "ma·chen",
            ipa = "ˈmaxn̩", cefrLevel = "A1", freqRank = 14,
            meaningsFa = listOf("انجام دادن", "ساختن، درست کردن"),
            synonyms = listOf("tun", "herstellen"),
            examples = listOf(
                DictExampleSentence("Was machst du am Wochenende?", "آخر هفته چه کار می‌کنی؟", "A1"),
                DictExampleSentence("Wir machen eine kurze Pause.", "کمی استراحت می‌کنیم.", "A1"),
            ),
            inflections = mapOf("mache" to "Präsens 1.Sg", "machst" to "Präsens 2.Sg", "macht" to "Präsens 3.Sg", "machte" to "Präteritum", "gemacht" to "Partizip II"),
        ),
        DictEntryModel(
            id = 28, lemma = "können", pos = "فعل (مدال)", syllables = "kön·nen",
            ipa = "ˈkœnən", cefrLevel = "A1", freqRank = 9,
            meaningsFa = listOf("توانستن، قادر بودن"),
            examples = listOf(
                DictExampleSentence("Kannst du mir helfen?", "می‌توانی به من کمک کنی؟", "A1"),
                DictExampleSentence("Ich kann schon gut schwimmen.", "حالا دیگر خوب شنا می‌کنم.", "A1"),
            ),
            inflections = mapOf("kann" to "Präsens 1/3.Sg", "kannst" to "Präsens 2.Sg", "konnte" to "Präteritum", "gekonnt" to "Partizip II"),
        ),
        DictEntryModel(
            id = 29, lemma = "müssen", pos = "فعل (مدال)", syllables = "müs·sen",
            ipa = "ˈmʏsn̩", cefrLevel = "A1", freqRank = 12,
            meaningsFa = listOf("مجبور بودن، باید"),
            examples = listOf(
                DictExampleSentence("Ich muss heute früh aufstehen.", "باید امروز زود بیدار شوم.", "A1"),
                DictExampleSentence("Wann musst du los?", "کی باید راه بیفتی؟", "A1"),
            ),
            inflections = mapOf("muss" to "Präsens 1/3.Sg", "musst" to "Präsens 2.Sg", "musste" to "Präteritum", "gemusst" to "Partizip II"),
        ),
        DictEntryModel(
            id = 30, lemma = "wollen", pos = "فعل (مدال)", syllables = "wol·len",
            ipa = "ˈvɔlən", cefrLevel = "A1", freqRank = 17,
            meaningsFa = listOf("خواستن، قصد داشتن"),
            examples = listOf(
                DictExampleSentence("Wir wollen Deutsch lernen.", "ما می‌خواهیم آلمانی یاد بگیریم.", "A1"),
                DictExampleSentence("Wollt ihr draußen sitzen?", "می‌خواهید بیرون بنشینید؟", "A1"),
            ),
            inflections = mapOf("will" to "Präsens 1/3.Sg", "willst" to "Präsens 2.Sg", "wollte" to "Präteritum"),
        ),
        DictEntryModel(
            id = 31, lemma = "verstehen", pos = "فعل (بی‌قاعده)", syllables = "ver·ste·hen",
            ipa = "fɛɐ̯ˈʃteːən", cefrLevel = "A1", freqRank = 135,
            meaningsFa = listOf("فهمیدن، درک کردن"),
            examples = listOf(
                DictExampleSentence("Ich habe die Frage nicht verstanden.", "سؤال را متوجه نشدم.", "A1"),
                DictExampleSentence("Verstehst du die letzte Frage?", "سؤال آخر را می‌فهمی؟", "A1"),
            ),
            inflections = mapOf("verstehe" to "Präsens 1.Sg", "verstehst" to "Präsens 2.Sg", "verstand" to "Präteritum", "verstanden" to "Partizip II"),
        ),
        DictEntryModel(
            id = 32, lemma = "schreiben", pos = "فعل (بی‌قاعده)", syllables = "schrei·ben",
            ipa = "ˈʃʁaɪ̯bn̩", cefrLevel = "A1", freqRank = 118,
            meaningsFa = listOf("نوشتن"),
            examples = listOf(
                DictExampleSentence("Bitte schreiben Sie eine E-Mail.", "لطفاً یک ایمیل بنویسید.", "A1"),
                DictExampleSentence("Ich schreibe meiner Schwester eine Karte.", "برای خواهرم یک کارت‌پستال می‌نویسم.", "A1"),
            ),
            inflections = mapOf("schreibe" to "Präsens 1.Sg", "schrieb" to "Präteritum", "geschrieben" to "Partizip II"),
        ),
        DictEntryModel(
            id = 33, lemma = "lesen", pos = "فعل (بی‌قاعده)", syllables = "le·sen",
            ipa = "ˈleːzn̩", cefrLevel = "A1", freqRank = 149,
            meaningsFa = listOf("خواندن (متن/کتاب)"),
            examples = listOf(
                DictExampleSentence("Er liest gern Zeitung.", "او دوست دارد روزنامه بخواند.", "A1"),
                DictExampleSentence("Wir lesen die Speisekarte.", "منو را می‌خوانیم.", "A1"),
            ),
            inflections = mapOf("liest" to "Präsens 2/3.Sg", "las" to "Präteritum", "gelesen" to "Partizip II"),
        ),
        DictEntryModel(
            id = 34, lemma = "fahren", pos = "فعل (بی‌قاعده)", syllables = "fah·ren",
            ipa = "ˈfaːʁən", cefrLevel = "A1", freqRank = 84,
            meaningsFa = listOf("رانندگی کردن", "رفتن با وسیله نقلیه"),
            examples = listOf(
                DictExampleSentence("Wer fährt heute den Bus?", "امروز چه کسی اتوبوس را می‌راند؟", "A1"),
                DictExampleSentence("Ich fahre das Auto selbst.", "خودم ماشین را می‌رانم.", "A1"),
                DictExampleSentence("Ich fahre mit dem Bus zur Arbeit.", "با اتوبوس سر کار می‌روم.", "A1"),
                DictExampleSentence("Morgen fahren wir ans Meer.", "فردا به کنار دریا می‌رویم.", "A1"),
            ),
            inflections = mapOf("fährt" to "Präsens 3.Sg", "fährst" to "Präsens 2.Sg", "fuhr" to "Präteritum", "gefahren" to "Partizip II"),
            conjugation = VerbConjugationTable(
                praesens = listOf("ich" to "fahre", "du" to "fährst", "er/sie/es" to "fährt", "wir" to "fahren", "ihr" to "fahrt", "sie/Sie" to "fahren"),
                praeteritum = listOf("ich" to "fuhr", "du" to "fuhrst", "er/sie/es" to "fuhr", "wir" to "fuhren", "ihr" to "fuhrt", "sie/Sie" to "fuhren"),
                perfekt = listOf("ich" to "bin gefahren", "du" to "bist gefahren", "er/sie/es" to "ist gefahren", "wir" to "sind gefahren", "ihr" to "seid gefahren", "sie/Sie" to "sind gefahren"),
                konjunktiv2 = listOf("ich" to "führe", "du" to "führest", "er/sie/es" to "führe", "wir" to "führen", "ihr" to "führet", "sie/Sie" to "führen"),
            ),
        ),
        DictEntryModel(
            id = 35, lemma = "wohnen", pos = "فعل (باقاعده)", syllables = "woh·nen",
            ipa = "ˈvoːnən", cefrLevel = "A1", freqRank = 210,
            meaningsFa = listOf("زندگی کردن، ساکن بودن"),
            examples = listOf(
                DictExampleSentence("Ich wohne in Hamburg.", "من در هامبورگ زندگی می‌کنم.", "A1"),
                DictExampleSentence("Wohnt ihr noch in der Nähe?", "هنوز همین نزدیکی زندگی می‌کنید؟", "A1"),
            ),
            inflections = mapOf("wohne" to "Präsens 1.Sg", "wohnt" to "Präsens 3.Sg", "gewohnt" to "Partizip II"),
        ),
        DictEntryModel(
            id = 36, lemma = "kaufen", pos = "فعل (باقاعده)", syllables = "kau·fen",
            ipa = "ˈkaʊ̯fn̩", cefrLevel = "A1", freqRank = 185,
            meaningsFa = listOf("خریدن"),
            antonyms = listOf("verkaufen"),
            examples = listOf(
                DictExampleSentence("Ich kaufe frisches Brot.", "نان تازه می‌خرم.", "A1"),
                DictExampleSentence("Wo kaufst du dein Gemüse?", "سبزیجاتت را از کجا می‌خری؟", "A1"),
            ),
            inflections = mapOf("kaufe" to "Präsens 1.Sg", "kauft" to "Präsens 3.Sg", "gekauft" to "Partizip II"),
        ),
        DictEntryModel(
            id = 37, lemma = "trinken", pos = "فعل (بی‌قاعده)", syllables = "trin·ken",
            ipa = "ˈtʁɪŋkn̩", cefrLevel = "A1", freqRank = 240,
            meaningsFa = listOf("نوشیدن"),
            examples = listOf(
                DictExampleSentence("Möchten Sie einen Kaffee trinken?", "مایلید یک قهوه بنوشید؟", "A1"),
                DictExampleSentence("Die Kinder trinken Apfelsaft.", "بچه‌ها آب سیب می‌نوشند.", "A1"),
            ),
            inflections = mapOf("trinke" to "Präsens 1.Sg", "trank" to "Präteritum", "getrunken" to "Partizip II"),
        ),
        DictEntryModel(
            id = 38, lemma = "helfen", pos = "فعل (بی‌قاعده)", syllables = "hel·fen",
            ipa = "ˈhɛlfn̩", cefrLevel = "A1", freqRank = 160,
            meaningsFa = listOf("کمک کردن (با Dativ)"),
            examples = listOf(
                DictExampleSentence("Können Sie mir bitte helfen?", "می‌توانید لطفاً به من کمک کنید؟", "A1"),
                DictExampleSentence("Ich helfe dir beim Kochen.", "در آشپزی کمکت می‌کنم.", "A1"),
            ),
            inflections = mapOf("hilfst" to "Präsens 2.Sg", "hilft" to "Präsens 3.Sg", "half" to "Präteritum", "geholfen" to "Partizip II"),
        ),
        DictEntryModel(
            id = 39, lemma = "brauchen", pos = "فعل (باقاعده)", syllables = "brau·chen",
            ipa = "ˈbʁaʊ̯xn̩", cefrLevel = "A1", freqRank = 92,
            meaningsFa = listOf("نیاز داشتن، احتیاج داشتن"),
            examples = listOf(
                DictExampleSentence("Ich brauche noch ein Formular.", "به یک فرم دیگر نیاز دارم.", "A1"),
                DictExampleSentence("Braucht ihr einen zweiten Stuhl?", "یک صندلی دیگر لازم دارید؟", "A1"),
            ),
            inflections = mapOf("brauche" to "Präsens 1.Sg", "braucht" to "Präsens 3.Sg", "gebraucht" to "Partizip II"),
        ),
        DictEntryModel(
            id = 40, lemma = "bleiben", pos = "فعل (بی‌قاعده)", syllables = "blei·ben",
            ipa = "ˈblaɪ̯bn̩", cefrLevel = "A1", freqRank = 76,
            meaningsFa = listOf("ماندن، باقی ماندن"),
            examples = listOf(
                DictExampleSentence("Ich bleibe heute zu Hause.", "امروز در خانه می‌مانم.", "A1"),
                DictExampleSentence("Wie lange bleibt ihr hier?", "چقدر اینجا می‌مانید؟", "A1"),
            ),
            inflections = mapOf("blieb" to "Präteritum", "geblieben" to "Partizip II"),
        ),
        DictEntryModel(
            id = 41, lemma = "Wohnung", pos = "اسم", article = "die", plural = "die Wohnungen", syllables = "Woh·nung",
            ipa = "ˈvoːnʊŋ", cefrLevel = "A1", freqRank = 310,
            meaningsFa = listOf("آپارتمان، منزل مسکونی"),
            collocations = listOf("eine Wohnung mieten" to "آپارتمان اجاره کردن", "Wohnungssuche" to "جستجوی خانه"),
            examples = listOf(
                DictExampleSentence("Wir suchen eine günstige Wohnung.", "دنبال یک آپارتمان ارزان‌قیمت می‌گردیم.", "A2"),
                DictExampleSentence("Unsere Wohnung hat zwei Balkone.", "خانهٔ ما دو بالکن دارد.", "A1"),
            ),
            inflections = mapOf("wohnungen" to "Plural"),
        ),
        DictEntryModel(
            id = 42, lemma = "Bahnhof", pos = "اسم", article = "der", plural = "die Bahnhöfe", syllables = "Bahn·hof",
            ipa = "ˈbaːnˌhoːf", cefrLevel = "A1", freqRank = 420,
            meaningsFa = listOf("ایستگاه قطار"),
            relatedLemmas = listOf("Zug", "Gleis"),
            examples = listOf(
                DictExampleSentence("Wo ist der Bahnhof?", "ایستگاه قطار کجاست؟", "A1"),
                DictExampleSentence("Der Bahnhof liegt am Fluss.", "ایستگاه قطار کنار رودخانه است.", "A1"),
            ),
            inflections = mapOf("bahnhöfe" to "Plural"),
        ),
        DictEntryModel(
            id = 43, lemma = "Flughafen", pos = "اسم", article = "der", plural = "die Flughäfen", syllables = "Flug·ha·fen",
            ipa = "ˈfluːkˌhaːfn̩", cefrLevel = "A1", freqRank = 580,
            meaningsFa = listOf("فرودگاه"),
            examples = listOf(
                DictExampleSentence("Unser Flugzeug startet am Flughafen Frankfurt.", "هواپیمای ما از فرودگاه فرانکفورت بلند می‌شود.", "A2"),
                DictExampleSentence("Der Bus fährt direkt zum Flughafen.", "اتوبوس مستقیم به فرودگاه می‌رود.", "A1"),
            ),
            inflections = mapOf("flughäfen" to "Plural"),
        ),
        DictEntryModel(
            id = 44, lemma = "Arzt", pos = "اسم", article = "der", plural = "die Ärzte", syllables = "Arzt",
            ipa = "aːɐ̯t͡st", cefrLevel = "A1", freqRank = 290,
            meaningsFa = listOf("پزشک، دکتر"),
            synonyms = listOf("Doktor", "Mediziner"),
            examples = listOf(
                DictExampleSentence("Ich muss heute zum Arzt gehen.", "امروز باید به پزشک مراجعه کنم.", "A1"),
                DictExampleSentence("Der Arzt hat heute keine Zeit.", "پزشک امروز وقت ندارد.", "A1"),
            ),
            inflections = mapOf("ärzte" to "Plural", "ärztin" to "Feminin"),
        ),
        DictEntryModel(
            id = 45, lemma = "Apotheke", pos = "اسم", article = "die", plural = "die Apotheken", syllables = "A·po·the·ke",
            ipa = "apoˈteːkə", cefrLevel = "A1", freqRank = 890,
            meaningsFa = listOf("داروخانه"),
            examples = listOf(
                DictExampleSentence("Das Medikament bekommen Sie in der Apotheke.", "این دارو را می‌توانید از داروخانه بگیرید.", "A2"),
                DictExampleSentence("Die Apotheke ist neben der Post.", "داروخانه کنار ادارهٔ پست است.", "A1"),
            ),
            inflections = mapOf("apotheken" to "Plural"),
        ),
        DictEntryModel(
            id = 46, lemma = "Schule", pos = "اسم", article = "die", plural = "die Schulen", syllables = "Schu·le",
            ipa = "ˈʃuːlə", cefrLevel = "A1", freqRank = 175,
            meaningsFa = listOf("مدرسه، آموزشگاه"),
            examples = listOf(
                DictExampleSentence("Die Kinder gehen um 8 Uhr in die Schule.", "بچه‌ها ساعت ۸ به مدرسه می‌روند.", "A1"),
                DictExampleSentence("Unsere Schule hat einen Garten.", "مدرسهٔ ما یک باغچه دارد.", "A1"),
            ),
            inflections = mapOf("schulen" to "Plural"),
        ),
        DictEntryModel(
            id = 47, lemma = "Universität", pos = "اسم", article = "die", plural = "die Universitäten", syllables = "U·ni·ver·si·tät",
            ipa = "univɛʁziˈtɛːt", cefrLevel = "A2", freqRank = 330,
            meaningsFa = listOf("دانشگاه"),
            synonyms = listOf("Hochschule", "Uni"),
            examples = listOf(
                DictExampleSentence("Sie studiert Informatik an der Universität.", "او در دانشگاه علوم کامپیوتر می‌خواند.", "A2"),
                DictExampleSentence("Wie komme ich zur Universität?", "چطور به دانشگاه بروم؟", "A2"),
            ),
            inflections = mapOf("universitäten" to "Plural"),
        ),
        DictEntryModel(
            id = 48, lemma = "Geld", pos = "اسم", article = "das", syllables = "Geld",
            ipa = "ɡɛlt", cefrLevel = "A1", freqRank = 132,
            meaningsFa = listOf("پول، وجه"),
            collocations = listOf("Geld abheben" to "پول برداشت کردن", "Geld sparen" to "پس‌انداز کردن"),
            examples = listOf(
                DictExampleSentence("Ich muss noch Geld abheben.", "هنوز باید پول برداشت کنم.", "A2"),
                DictExampleSentence("Das Geld liegt auf dem Tisch.", "پول روی میز است.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 49, lemma = "Termin", pos = "اسم", article = "der", plural = "die Termine", syllables = "Ter·min",
            ipa = "tɛʁˈmiːn", cefrLevel = "A1", freqRank = 370,
            meaningsFa = listOf("قرار ملاقات، نوبت"),
            collocations = listOf("einen Termin vereinbaren" to "نوبت گرفتن", "einen Termin absagen" to "قرار را لغو کردن"),
            examples = listOf(
                DictExampleSentence("Ich habe morgen einen Termin beim Bürgeramt.", "فردا یک قرار در اداره‌ی شهروندی دارم.", "A2"),
                DictExampleSentence("Können wir den Termin verschieben?", "می‌توانیم قرار را جابه‌جا کنیم؟", "A1"),
            ),
            inflections = mapOf("termine" to "Plural"),
        ),
        DictEntryModel(
            id = 50, lemma = "Vertrag", pos = "اسم", article = "der", plural = "die Verträge", syllables = "Ver·trag",
            ipa = "fɛɐ̯ˈtʁaːk", cefrLevel = "B1", freqRank = 460,
            meaningsFa = listOf("قرارداد، پیمان"),
            collocations = listOf("einen Vertrag unterschreiben" to "قرارداد امضا کردن", "einen Vertrag kündigen" to "قرارداد را فسخ کردن"),
            examples = listOf(DictExampleSentence("Bitte lesen Sie den Vertrag vor der Unterschrift.", "لطفاً قرارداد را قبل از امضا بخوانید.", "B1")),
            inflections = mapOf("verträge" to "Plural"),
        ),
        DictEntryModel(
            id = 51, lemma = "Sprache", pos = "اسم", article = "die", plural = "die Sprachen", syllables = "Spra·che",
            ipa = "ˈʃpʁaːxə", cefrLevel = "A1", freqRank = 205,
            meaningsFa = listOf("زبان، گویش"),
            examples = listOf(
                DictExampleSentence("Deutsch ist eine interessante Sprache.", "آلمانی زبان جالبی است.", "A1"),
                DictExampleSentence("Welche Sprachen sprichst du?", "به چه زبان‌هایی صحبت می‌کنی؟", "A1"),
            ),
            inflections = mapOf("sprachen" to "Plural"),
        ),
        DictEntryModel(
            id = 52, lemma = "Wort", pos = "اسم", article = "das", plural = "die Wörter", syllables = "Wort",
            ipa = "vɔʁt", cefrLevel = "A1", freqRank = 180,
            meaningsFa = listOf("کلمه، واژه"),
            examples = listOf(
                DictExampleSentence("Was bedeutet dieses Wort?", "معنی این واژه چیست؟", "A1"),
                DictExampleSentence("Schreib das Wort bitte an die Tafel.", "لطفاً کلمه را روی تخته بنویس.", "A1"),
            ),
            inflections = mapOf("wörter" to "Plural", "worte" to "Plural (گفته)"),
        ),
        DictEntryModel(
            id = 53, lemma = "Frage", pos = "اسم", article = "die", plural = "die Fragen", syllables = "Fra·ge",
            ipa = "ˈfʁaːɡə", cefrLevel = "A1", freqRank = 94,
            meaningsFa = listOf("سؤال، پرسش"),
            antonyms = listOf("Antwort"),
            examples = listOf(
                DictExampleSentence("Ich habe eine Frage zur Aufgabe.", "درباره‌ی تمرین یک سؤال دارم.", "A1"),
                DictExampleSentence("Darf ich noch eine Frage stellen?", "می‌توانم یک سؤال دیگر بپرسم؟", "A1"),
            ),
            inflections = mapOf("fragen" to "Plural / Verb"),
        ),
        DictEntryModel(
            id = 54, lemma = "Antwort", pos = "اسم", article = "die", plural = "die Antworten", syllables = "Ant·wort",
            ipa = "ˈantvɔʁt", cefrLevel = "A1", freqRank = 250,
            meaningsFa = listOf("پاسخ، جواب"),
            antonyms = listOf("Frage"),
            examples = listOf(
                DictExampleSentence("Danke für deine schnelle Antwort.", "ممنون بابت پاسخ سریع تو.", "A1"),
                DictExampleSentence("Ich warte auf eine Antwort.", "منتظر جواب هستم.", "A1"),
            ),
            inflections = mapOf("antworten" to "Plural / Verb"),
        ),
        DictEntryModel(
            id = 55, lemma = "Stadt", pos = "اسم", article = "die", plural = "die Städte", syllables = "Stadt",
            ipa = "ʃtat", cefrLevel = "A1", freqRank = 108,
            meaningsFa = listOf("شهر"),
            antonyms = listOf("Dorf"),
            examples = listOf(
                DictExampleSentence("Die Stadt hat einen schönen Park.", "شهر یک پارک زیبا دارد.", "A1"),
                DictExampleSentence("In welcher Stadt wohnst du?", "در کدام شهر زندگی می‌کنی؟", "A1"),
            ),
            inflections = mapOf("städte" to "Plural"),
        ),
        DictEntryModel(
            id = 56, lemma = "Land", pos = "اسم", article = "das", plural = "die Länder", syllables = "Land",
            ipa = "lant", cefrLevel = "A1", freqRank = 116,
            meaningsFa = listOf("کشور", "روستا / حومه"),
            examples = listOf(
                DictExampleSentence("Deutschland ist ein Land in Europa.", "آلمان کشوری در اروپا است.", "A1"),
                DictExampleSentence("Aus welchem Land kommst du?", "اهل کدام کشور هستی؟", "A1"),
            ),
            inflections = mapOf("länder" to "Plural"),
        ),
        DictEntryModel(
            id = 57, lemma = "neu", pos = "صفت", syllables = "neu",
            ipa = "nɔɪ̯", cefrLevel = "A1", freqRank = 48,
            meaningsFa = listOf("جدید، نو، تازه"),
            antonyms = listOf("alt"),
            examples = listOf(
                DictExampleSentence("Ich habe ein neues Handy.", "یک گوشی جدید دارم.", "A1"),
                DictExampleSentence("Wie gefällt dir die neue Schule?", "مدرسهٔ جدید را چطور می‌بینی؟", "A1"),
            ),
            inflections = mapOf("neue" to "Fem/Pl", "neuen" to "Akk/Dat", "neues" to "Neutrum"),
        ),
        DictEntryModel(
            id = 58, lemma = "alt", pos = "صفت", syllables = "alt",
            ipa = "alt", cefrLevel = "A1", freqRank = 64,
            meaningsFa = listOf("پیر", "قدیمی، کهنه"),
            antonyms = listOf("jung", "neu"),
            examples = listOf(
                DictExampleSentence("Der alte Mann liest ein Buch.", "پیرمرد کتاب می‌خواند.", "A1"),
                DictExampleSentence("Unser Hund ist schon sehr alt.", "سگمان خیلی پیر شده است.", "A1"),
                DictExampleSentence("Wie alt bist du?", "چند سالت است؟", "A1"),
                DictExampleSentence("Das Haus ist fast hundert Jahre alt.", "این خانه نزدیک به صد سال قدمت دارد.", "A1"),
            ),
            inflections = mapOf("älter" to "Komparativ", "ältesten" to "Superlativ", "alte" to "Fem/Pl"),
        ),
        DictEntryModel(
            id = 59, lemma = "schnell", pos = "صفت / قید", syllables = "schnell",
            ipa = "ʃnɛl", cefrLevel = "A1", freqRank = 142,
            meaningsFa = listOf("سریع، تند"),
            antonyms = listOf("langsam"),
            examples = listOf(
                DictExampleSentence("Bitte sprechen Sie nicht so schnell.", "لطفاً این‌قدر تند صحبت نکنید.", "A1"),
                DictExampleSentence("Der Zug ist schneller als der Bus.", "قطار از اتوبوس سریع‌تر است.", "A1"),
            ),
            inflections = mapOf("schneller" to "Komparativ"),
        ),
        DictEntryModel(
            id = 60, lemma = "langsam", pos = "صفت / قید", syllables = "lang·sam",
            ipa = "ˈlaŋzaːm", cefrLevel = "A1", freqRank = 265,
            meaningsFa = listOf("آهسته، آرام"),
            antonyms = listOf("schnell"),
            examples = listOf(
                DictExampleSentence("Können Sie langsamer sprechen?", "می‌توانید آهسته‌تر صحبت کنید؟", "A1"),
                DictExampleSentence("Wir gehen langsam zum Bahnhof.", "آرام به طرف ایستگاه قطار می‌رویم.", "A1"),
            ),
            inflections = mapOf("langsamer" to "Komparativ"),
        ),
        DictEntryModel(
            id = 61, lemma = "einfach", pos = "صفت / قید", syllables = "ein·fach",
            ipa = "ˈaɪ̯nfax", cefrLevel = "A1", freqRank = 104,
            meaningsFa = listOf("ساده، آسان", "فقط، به سادگی"),
            antonyms = listOf("schwer", "kompliziert"),
            examples = listOf(
                DictExampleSentence("Die Übung ist ganz einfach.", "این تمرین خیلی ساده است.", "A1"),
                DictExampleSentence("Der Weg zum Park ist einfach zu finden.", "پیدا کردن راه پارک آسان است.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 62, lemma = "schwer", pos = "صفت", syllables = "schwer",
            ipa = "ʃveːɐ̯", cefrLevel = "A1", freqRank = 158,
            meaningsFa = listOf("سخت، دشوار", "سنگین"),
            antonyms = listOf("einfach", "leicht"),
            examples = listOf(
                DictExampleSentence("Der Text ist zu schwer für mich.", "این متن برایم بیش از حد دشوار است.", "A1"),
                DictExampleSentence("Die Aufgabe ist sehr schwer.", "تمرین خیلی سخت است.", "A1"),
                DictExampleSentence("Der Koffer ist sehr schwer.", "چمدان خیلی سنگین است.", "A1"),
                DictExampleSentence("Die Tasche ist zu schwer für mich.", "کیف برای من زیادی سنگین است.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 63, lemma = "richtig", pos = "صفت / قید", syllables = "rich·tig",
            ipa = "ˈʁɪçtɪç", cefrLevel = "A1", freqRank = 114,
            meaningsFa = listOf("درست، صحیح"),
            antonyms = listOf("falsch"),
            examples = listOf(
                DictExampleSentence("Deine Antwort ist richtig!", "پاسخ تو درست است!", "A1"),
                DictExampleSentence("Ist die Adresse richtig?", "نشانی درست است؟", "A1"),
            ),
        ),
        DictEntryModel(
            id = 64, lemma = "falsch", pos = "صفت", syllables = "falsch",
            ipa = "falʃ", cefrLevel = "A1", freqRank = 232,
            meaningsFa = listOf("غلط، اشتباه"),
            antonyms = listOf("richtig"),
            examples = listOf(
                DictExampleSentence("Das ist leider falsch.", "متأسفانه این اشتباه است.", "A1"),
                DictExampleSentence("Diese Nummer ist falsch.", "این شماره اشتباه است.", "A1"),
            ),
        ),
        DictEntryModel(
            id = 65, lemma = "heute", pos = "قید", syllables = "heu·te",
            ipa = "ˈhɔɪ̯tə", cefrLevel = "A1", freqRank = 52,
            meaningsFa = listOf("امروز"),
            examples = listOf(
                DictExampleSentence("Heute lerne ich zwanzig neue Wörter.", "امروز بیست واژه‌ی جدید یاد می‌گیرم.", "A1"),
                DictExampleSentence("Heute kocht mein Bruder.", "امروز برادرم آشپزی می‌کند.", "A1"),
            ),
        ),
    ) + transportEntries + cafeEntries + contrastEntries + weekendEntries + advancedEntries + workshopEntries + clinicEntries

    fun relatedTo(entry: DictEntryModel): List<DictEntryModel> =
        (entry.relatedLemmas + entry.synonyms + entry.antonyms)
            .mapNotNull { lookupExactOrInflected(it)?.entry }
            .filterNot { it.id == entry.id }
            .distinctBy { it.id }
            .take(3)

    private fun persianSearchKey(text: String) =
        GermanLinguistics.normalizePersian(text).filterNot { it == '\u200C' || it.isWhitespace() }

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
        if (trimmed.isEmpty()) return base.sortedBy { it.freqRank ?: Int.MAX_VALUE }.map { DictionarySearchHit(it) }

        val normQuery = GermanLinguistics.normalizeSearchQuery(trimmed)
        val normPersian = persianSearchKey(trimmed)
        if (normQuery.isBlank() || normPersian.isBlank()) return emptyList()

        val hits = mutableListOf<DictionarySearchHit>()
        for (entry in base) {
            val lemmaFolded = GermanLinguistics.foldGermanUmlauts(entry.lemma)
            val faMatch = entry.meaningsFa.any { persianSearchKey(it).contains(normPersian) }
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
                    it.entry.lemma.equals(trimmed, true) -> -2
                    it.entry.meaningsFa.any { meaning -> persianSearchKey(meaning) == normPersian } -> -1
                    f == normQuery -> 0
                    f.startsWith(normQuery) -> 1
                    it.matchedInflectionTag != null -> 2
                    else -> 3
                }
            }.thenBy { it.entry.freqRank ?: Int.MAX_VALUE }
        )
    }

    fun lookupExactOrInflected(token: String): DictionarySearchHit? =
        lookupCandidates(token).singleOrNull()

    fun lookupCandidates(token: String): List<DictionarySearchHit> {
        val clean = token.trim().trim('.', ',', '!', '?', ';', ':', '"', '«', '»', '(', ')')
        if (clean.isEmpty()) return emptyList()
        val exact = entries.filter { it.lemma.equals(clean, true) }
        if (exact.isNotEmpty()) return exact.map { DictionarySearchHit(it) }
        val norm = GermanLinguistics.foldGermanUmlauts(clean)
        val folded = entries.filter { GermanLinguistics.foldGermanUmlauts(it.lemma) == norm }
        if (folded.isNotEmpty()) return folded.map { DictionarySearchHit(it) }
        return entries.mapNotNull { entry ->
            val form = entry.inflections.entries.firstOrNull {
                GermanLinguistics.foldGermanUmlauts(it.key) == norm
            } ?: return@mapNotNull null
            DictionarySearchHit(entry, "${form.key} (${form.value})")
        }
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
