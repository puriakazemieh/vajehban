package com.kazemieh.vajehban.feature.lessons.ui

enum class LessonStatus { DONE, CURRENT, LOCKED }

data class LessonStepUi(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val tipFa: String,
    val audioDe: String? = null,
    val skill: PlacementSkill = PlacementSkill.Grammar,
)

data class LessonNodeUi(
    val id: Long,
    val title: String,
    val level: String,
    val grammarTipFa: String,
    val status: LessonStatus,
    val vocabToSave: List<Triple<String, String, String?>>,
    val steps: List<LessonStepUi>,
)

data class LearningUnitUi(
    val id: Long,
    val level: String,
    val title: String,
    val subtitle: String,
    val lessons: List<LessonNodeUi>,
    val resources: List<com.kazemieh.vajehban.common.model.StudyResource> = emptyList(),
)

data class PhoneticRuleUi(
    val grapheme: String,
    val ipa: String,
    val persianGuide: String,
    val exampleDe: String,
    val exampleFa: String,
)

data class TextbookChapterUi(
    val id: String,
    val bookTitle: String,
    val level: String,
    val chapterTitle: String,
    val words: List<Triple<String, String, String?>>,
    val examples: Map<String, String> = emptyMap(),
)

data class OfficialExamItemUi(
    val id: String,
    val examName: String,
    val level: String,
    val section: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationFa: String,
    val audioDe: String? = null,
)

internal val OfficialExamItemUi.family: String get() = examName.removeSuffix(" $level")

internal fun examQuestions(family: String?, level: String? = null) =
    LessonsCatalog.officialExams.filter { (family == null || it.family == family) && (level == null || it.level == level) }

object LessonsCatalog {
    fun examFamily(name: String, level: String): String? {
        val requested = name.trim()
        if (requested.isBlank()) return null
        return officialExams.firstOrNull {
            it.level.equals(level, ignoreCase = true) &&
                (it.family.equals(requested, true) || it.examName.equals(requested, true) ||
                    it.id.substringBefore('_').equals(requested, true))
        }?.family
    }

    val initialUnits = listOf(
        LearningUnitUi(
            id = 1, level = "A1.1", title = "واحد ۱ · سلام، معرفی و الفبا", subtitle = "شروع از صفر مطابق سرفصل گوته A1",
            lessons = listOf(
                LessonNodeUi(
                    id = 101, title = "سلام و احوال‌پرسی", level = "A1", status = LessonStatus.CURRENT,
                    grammarTipFa = "در آلمانی «Guten Tag» رسمی و «Hallo» دوستانه است. برای حال‌پرسی رسمی از «Wie geht es Ihnen?» استفاده می‌شود.",
                    vocabToSave = listOf(Triple("Hallo", "سلام", null), Triple("Guten Tag", "روز بخیر", null), Triple("Tschüss", "خداحافظ", null)),
                    steps = listOf(
                        LessonStepUi("Guten Morgen!", "معنی این عبارت چیست؟", listOf("صبح بخیر!", "شب بخیر!", "خدانگهدار!", "ببخشید!"), 0, "Morgen به معنی صبح است.", "Guten Morgen!"),
                        LessonStepUi("Wie geht es ___?", "جای خالی (دوستانه) را پر کن", listOf("dir", "du", "dich", "dein"), 0, "در عبارت Wie geht es dir، ضمیر در حالت Dativ (dir) می‌آید.", "Wie geht es dir?"),
                    ),
                ),
                LessonNodeUi(
                    id = 102, title = "معرفی خود و فعل sein", level = "A1", status = LessonStatus.CURRENT,
                    grammarTipFa = "فعل sein (بودن) بی‌قاعده‌ترین فعل آلمانی است: ich bin / du bist / er-sie-es ist / wir sind / ihr seid / sie sind.",
                    vocabToSave = listOf(Triple("heißen", "نامیده شدن", null), Triple("kommen", "آمدن", null), Triple("wohnen", "زندگی کردن", null)),
                    steps = listOf(
                        LessonStepUi("Ich ___ Ali und komme aus dem Iran.", "فعل درست را انتخاب کن", listOf("heiße", "heißt", "heißen", "bist"), 0, "برای اول‌شخص مفرد (ich) پایانه‌ی -e می‌آید: ich heiße.", "Ich heiße Ali und komme aus dem Iran."),
                        LessonStepUi("Wo ___ du?", "کجا زندگی می‌کنی؟", listOf("wohnst", "wohne", "wohnt", "wohnen"), 0, "برای دوم‌شخص مفرد (du) پایانه‌ی -st می‌آید.", "Wo wohnst du?"),
                        LessonStepUi("Wir ___ Studenten.", "ما دانشجو هستیم.", listOf("sind", "seid", "ist", "bin"), 0, "صرف sein برای wir می‌شود sind.", "Wir sind Studenten."),
                    ),
                ),
                LessonNodeUi(
                    id = 103, title = "اسم‌ها و حروف تعریف (der/die/das)", level = "A1", status = LessonStatus.LOCKED,
                    grammarTipFa = "در آلمانی همه‌ی اسم‌ها با حرف بزرگ نوشته می‌شوند و یکی از ۳ جنسیت مذکر (der)، مؤنث (die) یا خنثی (das) را دارند.",
                    vocabToSave = listOf(Triple("Tisch", "میز", "der"), Triple("Lampe", "چراغ", "die"), Triple("Buch", "کتاب", "das")),
                    steps = listOf(
                        LessonStepUi("___ Buch liegt hier.", "حرف تعریف کتاب چیست؟", listOf("Das", "Der", "Die", "Den"), 0, "Buch خنثی است: das Buch.", "Das Buch liegt hier."),
                        LessonStepUi("___ Zeitung ist neu.", "حرف تعریف روزنامه چیست؟", listOf("Die", "Der", "Das", "Dem"), 0, "اسم‌های مختوم به -ung همیشه die هستند.", "Die Zeitung ist neu."),
                    ),
                ),
            ),
        ),
        LearningUnitUi(
            id = 2, level = "A2", title = "واحد ۲ · زندگی روزمره، خرید و گذشته Perfekt", subtitle = "مکالمات عملی + زمان گذشته‌ی محاوره‌ای",
            lessons = listOf(
                LessonNodeUi(
                    id = 201, title = "زمان گذشته‌ی Perfekt", level = "A2", status = LessonStatus.LOCKED,
                    grammarTipFa = "ساختار Perfekt: فعل کمکی haben یا sein در جایگاه دوم + Partizip II در آخر جمله (مثال: Ich habe Deutsch gelernt).",
                    vocabToSave = listOf(Triple("gelernt", "یاد گرفته (Partizip II)", null), Triple("gegangen", "رفته (Partizip II)", null)),
                    steps = listOf(
                        LessonStepUi("Ich ___ gestern ins Kino gegangen.", "فعل کمکی درست برای gehen چیست؟", listOf("bin", "habe", "war", "werde"), 0, "افعال حرکتی با تغییر مکان مثل gehen در Perfekt با sein می‌آیند.", "Ich bin gestern ins Kino gegangen."),
                        LessonStepUi("Er hat ein Buch ___.", "شکل صحیح Partizip II فعل lesen", listOf("gelesen", "gelest", "liest", "las"), 0, "Partizip II فعل بی‌قاعده‌ی lesen می‌شود gelesen.", "Er hat ein Buch gelesen."),
                    ),
                ),
            ),
        ),
        LearningUnitUi(
            id = 3, level = "B1–B2", title = "واحد ۳ · جملات پیرو، کار (Beruf) و مهاجرت", subtitle = "آمادگی مکالمه‌ی رسمی، ادارات و آزمون B1/B2",
            lessons = listOf(
                LessonNodeUi(
                    id = 301, title = "جملات پیرو با weil / dass / obwohl", level = "B1", status = LessonStatus.LOCKED,
                    grammarTipFa = "پس از حروف ربط وابسته‌ساز (weil, dass, obwohl, wenn) فعل صرف‌شده همیشه به انتهای جمله منتقل می‌شود.",
                    vocabToSave = listOf(Triple("obwohl", "اگرچه", null), Triple("Entscheidung", "تصمیم", "die")),
                    steps = listOf(
                        LessonStepUi("Ich lerne Deutsch, weil ich in Deutschland arbeiten ___.", "جایگاه و شکل فعل", listOf("möchte", "möchtest", "willst", "kannst"), 0, "فعل صرف‌شده پس از weil به انتهای جمله می‌رود و با ich تطابق دارد.", "Ich lerne Deutsch, weil ich in Deutschland arbeiten möchte."),
                    ),
                ),
            ),
        ),
    )

    val phonetics = listOf(
        PhoneticRuleUi("ä", "/ɛː/", "شبیه «اِ» کشیده با دهان کمی بازتر", "Mädchen / spät", "دختربچه / دیر"),
        PhoneticRuleUi("ö", "/øː/", "لب‌ها گرد مثل «او» ولی صدای «اِ» بدهید", "schön / hören", "زیبا / شنیدن"),
        PhoneticRuleUi("ü", "/yː/", "لب‌ها گرد مثل «او» ولی صدای «ای» بدهید", "über / Bücher", "بالای / کتاب‌ها"),
        PhoneticRuleUi("ß", "/s/", "همیشه صدای «س» تیز (پس از مصوت کشیده)", "Straße / groß", "خیابان / بزرگ"),
        PhoneticRuleUi("ei", "/aɪ̯/", "صدای «آی» (برعکس انگلیسی!)", "mein / Zeit", "مال من / زمان"),
        PhoneticRuleUi("ie", "/iː/", "صدای «ای» کشیده", "Liebe / spielen", "عشق / بازی کردن"),
        PhoneticRuleUi("eu / äu", "/ɔɪ̯/", "صدای «اُی»", "Freund / Häuser", "دوست / خانه‌ها"),
        PhoneticRuleUi("ch (ich)", "/ç/", "پس از i, e, ä, ö, ü نرم مثل «هـ/ش» لطیف", "ich / nicht / Milch", "من / نه / شیر"),
        PhoneticRuleUi("ch (ach)", "/x/", "پس از a, o, u, au مثل «خ» فارسی", "Buch / machen / Nacht", "کتاب / انجام دادن / شب"),
        PhoneticRuleUi("sch", "/ʃ/", "همیشه صدای «ش» فارسی", "Schule / Tisch", "مدرسه / میز"),
        PhoneticRuleUi("sp / st (ابتدا)", "/ʃp/ /ʃt/", "در ابتدای واژه «شپ / شت» خوانده می‌شود", "sprechen / Stadt", "صحبت کردن / شهر"),
        PhoneticRuleUi("z", "/t͡s/", "همیشه صدای «تس»", "Zeit / Zug", "زمان / قطار"),
    )

    private const val berlin = "داستان‌های برلین"
    // Stable destination IDs independent of chapter ordering and translated book titles.
    private val firstChapterIds = mapOf(
        1L to "vb_berlin_1", 2L to "sw_a1_1", 3L to "men_a1_2",
        4L to "sch_a2_1", 5L to "sich_b1_1",
    )

    fun bookChapter(bookId: Long, lastChapterId: String?): TextbookChapterUi? {
        val first = textbooks.find { it.id == firstChapterIds[bookId] } ?: return null
        return textbooks.find { it.id == lastChapterId && it.bookTitle == first.bookTitle } ?: first
    }

    val textbooks = listOf(
        TextbookChapterUi("vb_berlin_1", berlin, "A1", "فصل اول · شروع سفر", listOf(
            Triple("Reise", "سفر", "die"), Triple("Koffer", "چمدان", "der"),
            Triple("Ticket", "بلیط", "das"), Triple("Zug", "قطار", "der"),
        ), mapOf("Reise" to "Unsere Reise beginnt in Berlin.", "Koffer" to "Mein Koffer ist schwer.",
            "Ticket" to "Ich zeige mein Ticket.", "Zug" to "Der Zug fährt ab.")),
        TextbookChapterUi("vb_berlin_2", berlin, "A1", "فصل دوم · در شهر", listOf(
            Triple("Straße", "خیابان", "die"), Triple("Bus", "اتوبوس", "der"),
            Triple("Stadt", "شهر", "die"), Triple("Museum", "موزه", "das"),
        ), mapOf("Straße" to "Die Straße ist breit.", "Bus" to "Wir nehmen den Bus.",
            "Stadt" to "Die Stadt ist groß.", "Museum" to "Das Museum öffnet um zehn.")),
        TextbookChapterUi("vb_berlin_3", berlin, "A1", "فصل سوم · در کافه", listOf(
            Triple("Kaffee", "قهوه", "der"), Triple("Wasser", "آب", "das"),
            Triple("Milch", "شیر", "die"), Triple("Kuchen", "کیک", "der"),
            Triple("Tee", "چای", "der"),
            Triple("Tasse", "فنجان", "die"),
            Triple("Glas", "لیوان", "das"),
            Triple("Zucker", "شکر", "der"),
            Triple("Löffel", "قاشق", "der"),
            Triple("Gabel", "چنگال", "die"),
            Triple("Messer", "چاقو", "das"),
            Triple("Teller", "بشقاب", "der"),
            Triple("Brot", "نان", "das"),
            Triple("Butter", "کره", "die"),
            Triple("Käse", "پنیر", "der"),
            Triple("Ei", "تخم‌مرغ", "das"),
            Triple("Saft", "آب‌میوه", "der"),
            Triple("Zitrone", "لیموترش", "die"),
            Triple("Honig", "عسل", "der"),
            Triple("Speisekarte", "منو", "die"),
            Triple("Rechnung", "صورت‌حساب", "die"),
            Triple("Trinkgeld", "انعام", "das"),
            Triple("Bestellung", "سفارش", "die"),
            Triple("Tisch", "میز", "der"),
            Triple("Stuhl", "صندلی", "der"),
            Triple("Serviette", "دستمال سفره", "die"),
            Triple("Frühstück", "صبحانه", "das"),
            Triple("Suppe", "سوپ", "die"),
            Triple("Eis", "بستنی", "das"),
            Triple("Café", "کافه", "das"),
        ), mapOf(
            "Tee" to "Der Tee zieht fünf Minuten.",
            "Tasse" to "Meine Tasse hat einen Henkel.",
            "Glas" to "Das Glas ist aus Kristall.",
            "Zucker" to "Ich trinke meinen Kaffee ohne Zucker.",
            "Löffel" to "Mit dem Löffel rühre ich um.",
            "Gabel" to "Die Gabel hat vier Zinken.",
            "Messer" to "Das Messer ist sehr scharf.",
            "Teller" to "Auf dem Teller liegt ein Brötchen.",
            "Brot" to "Das Brot kommt frisch aus dem Ofen.",
            "Butter" to "Ich streiche Butter auf mein Brot.",
            "Käse" to "Dieser Käse kommt aus der Schweiz.",
            "Ei" to "Das Ei kocht sechs Minuten.",
            "Saft" to "Wir pressen frischen Saft aus Orangen.",
            "Zitrone" to "Ich nehme eine Scheibe Zitrone zum Tee.",
            "Honig" to "Die Bienen machen Honig.",
            "Speisekarte" to "Auf der Speisekarte stehen alle Gerichte.",
            "Rechnung" to "Können wir bitte die Rechnung haben?",
            "Trinkgeld" to "Wir geben zwei Euro Trinkgeld.",
            "Bestellung" to "Die Kellnerin nimmt unsere Bestellung auf.",
            "Tisch" to "Der Tisch am Fenster ist frei.",
            "Stuhl" to "Der Stuhl hat vier Beine und eine Lehne.",
            "Serviette" to "Ich wische mir den Mund mit der Serviette ab.",
            "Frühstück" to "Das Frühstück gibt es bis zehn Uhr.",
            "Suppe" to "Ich esse die Suppe mit einem Löffel.",
            "Eis" to "Im Sommer esse ich gern Eis.",
            "Café" to "Das Café öffnet um acht Uhr.",
            "Kaffee" to "Einen Kaffee, bitte.", "Wasser" to "Ich trinke ein Glas Wasser.",
            "Milch" to "Sie bestellt warme Milch.", "Kuchen" to "Der Kuchen ist frisch.")),
        TextbookChapterUi("vb_berlin_4", berlin, "A1", "فصل چهارم · پارک", listOf(
            Triple("Park", "پارک", "der"), Triple("Baum", "درخت", "der"),
            Triple("Bank", "نیمکت", "die"), Triple("Hund", "سگ", "der"),
        ), mapOf("Park" to "Wir gehen in den Park.", "Baum" to "Unter dem Baum ist es kühl.",
            "Bank" to "Ich sitze auf der Bank.", "Hund" to "Ein Hund spielt im Gras.")),
        TextbookChapterUi("sw_a1_1", "Starten Wir! A1", "A1", "درس ۱ · Hallo! Wie heißt du?", listOf(
            Triple("Name", "نام", "der"), Triple("Land", "کشور", "das"), Triple("Sprache", "زبان", "die"), Triple("Nummer", "شماره", "die"),
        ), mapOf(
            "Name" to "Mein Name ist Eva.",
            "Land" to "In welchem Land wohnst du?",
            "Sprache" to "Welche Sprache sprichst du?",
            "Nummer" to "Wie lautet deine Nummer?",
        )),
        TextbookChapterUi("men_a1_2", "Menschen A1", "A1", "درس ۲ · Beruf und Arbeit", listOf(
            Triple("Beruf", "شغل", "der"), Triple("Arzt", "پزشک", "der"), Triple("Lehrer", "معلم", "der"), Triple("Ingenieur", "مهندس", "der"),
        ), mapOf(
            "Beruf" to "Was bist du von Beruf?",
            "Arzt" to "Der Arzt untersucht das Kind.",
            "Lehrer" to "Mein Lehrer erklärt die Aufgabe.",
            "Ingenieur" to "Der Ingenieur plant eine Brücke.",
        )),
        TextbookChapterUi("sch_a2_1", "Schritte Plus Neu A2", "A2", "درس ۱ · Ankommen in Deutschland", listOf(
            Triple("Anmeldung", "ثبت آدرس", "die"), Triple("Behörde", "اداره", "die"), Triple("Formular", "فرم", "das"), Triple("Termin", "وقت ملاقات", "der"),
        ), mapOf(
            "Anmeldung" to "Für die Anmeldung brauche ich meinen Pass.",
            "Behörde" to "Die Behörde schließt um zwölf Uhr.",
            "Formular" to "Bitte füllen Sie das Formular aus.",
            "Termin" to "Ich vereinbare einen Termin.",
        )),
        TextbookChapterUi("sich_b1_1", "Sicher! B1+", "B1+", "درس ۱ · Freunde und Beziehungen", listOf(
            Triple("Freundschaft", "دوستی", "die"), Triple("Vertrauen", "اعتماد", "das"), Triple("Entscheidung", "تصمیم", "die"), Triple("Meinung", "نظر/دیدگاه", "die"),
        ), mapOf(
            "Freundschaft" to "Unsere Freundschaft hält seit Jahren.",
            "Vertrauen" to "Danke für dein Vertrauen.",
            "Entscheidung" to "Die Entscheidung fällt mir schwer.",
            "Meinung" to "Ich respektiere deine Meinung.",
        )),
    )

    val officialExams = listOf(
        OfficialExamItemUi(
            id = "goethe_b1_1", examName = "Goethe-Zertifikat B1", level = "B1", section = "Lesen",
            prompt = "Achtung: Wegen Bauarbeiten fährt die S-Bahn Linie S3 am Wochenende nicht zwischen Hauptbahnhof und Ostbahnhof. Bitte nutzen Sie den Ersatzbus.\n\nچرا خط S3 آخر هفته کار نمی‌کند؟",
            options = listOf("به‌دلیل عملیات ساختمانی و تعمیرات", "به‌دلیل بارش برف", "به‌دلیل اعتصاب رانندگان", "به‌دلیل تعطیلات رسمی"),
            correctIndex = 0,
            explanationFa = "عبارت «Wegen Bauarbeiten» به معنای «به‌علت عملیات عمرانی/تعمیرات» است.",
        ),
        // Original practice items. These are not published examination questions.
        OfficialExamItemUi("goethe_b1_2", "Goethe-Zertifikat B1", "B1", "Lesen",
            "Der Nähkurs beginnt wie geplant am Mittwoch. Da die Werkstatt renoviert wird, treffen wir uns in Raum 15 der Stadtbibliothek. Die Uhrzeit bleibt gleich.\n\nWas hat sich geändert?",
            listOf("Der Beginn des Kurses", "Der Kursort", "Der Wochentag"), 1,
            "زمان همان است و کلاس به اتاق ۱۵ کتابخانه منتقل شده است."),
        OfficialExamItemUi("goethe_b1_3", "Goethe-Zertifikat B1", "B1", "Lesen",
            "Wer sein Fahrrad am Bahnhof abstellt, muss es bis Montagabend abholen. Ab Dienstag wird der Platz gesperrt. Hinter der Post stehen Ersatzplätze zur Verfügung.\n\nWo kann man ab Dienstag sein Fahrrad abstellen?",
            listOf("Vor dem Bahnhof", "Auf dem Marktplatz", "Hinter der Post"), 2,
            "جایگزین محل پارک دوچرخه پشت ادارهٔ پست است."),
        OfficialExamItemUi("goethe_b1_4", "Goethe-Zertifikat B1", "B1", "Lesen",
            "Liebe Fahrgäste, die Fahrkartenautomaten werden heute gewartet. Bitte kaufen Sie Ihre Fahrkarte vor dem Einsteigen über die App oder am Schalter. Im Zug ist kein Verkauf möglich.\n\nWie bekommt man heute eine Fahrkarte?",
            listOf("Nur beim Zugpersonal", "Am Schalter oder per App", "Wie gewohnt am Automaten"), 1,
            "فروش در قطار انجام نمی‌شود و دستگاه‌ها در حال سرویس هستند."),
        OfficialExamItemUi("goethe_b1_5", "Goethe-Zertifikat B1", "B1", "Lesen",
            "Unser Lesekreis findet jeden zweiten Freitag statt. Wer neu dabei ist, braucht das Buch noch nicht gelesen zu haben. Eine kurze Anmeldung per E-Mail genügt.\n\nWas müssen neue Mitglieder vor dem ersten Treffen tun?",
            listOf("Eine E-Mail schreiben", "Das Buch zu Ende lesen", "Eine Gebühr bezahlen"), 0,
            "اعضای تازه فقط باید با ایمیل ثبت‌نام کنند."),
        OfficialExamItemUi(
            id = "telc_b1_1", examName = "Telc Deutsch B1", level = "B1", section = "Sprachbausteine",
            prompt = "Sehr geehrte Damen und Herren, ich interessiere mich ___ Ihre Stellenanzeige als Softwareentwickler.",
            options = listOf("für", "über", "an", "auf"),
            correctIndex = 0,
            explanationFa = "فعل sich interessieren همیشه با حرف اضافه‌ی für + Akkusativ می‌آید.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_1", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Wie heißt die deutsche Verfassung? (قانون اساسی آلمان چه نام دارد؟)",
            options = listOf("Grundgesetz", "Volksgesetz", "Bundesvertrag", "Deutsches Gesetz"),
            correctIndex = 0,
            explanationFa = "قانون اساسی جمهوری فدرال آلمان «Grundgesetz» نامیده می‌شود (مصوب ۱۹۴۹).",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_2", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Wie viele Bundesländer hat die Bundesrepublik Deutschland? (آلمان چند ایالت فدرال دارد؟)",
            options = listOf("16", "14", "15", "18"),
            correctIndex = 0,
            explanationFa = "آلمان دارای ۱۶ ایالت فدرال (Bundesländer) است.",
        ),
        OfficialExamItemUi(
            id = "goethe_a1_1", examName = "Goethe-Zertifikat A1", level = "A1", section = "Lesen",
            prompt = "Öffnungszeiten der Apotheke: Mo–Fr 08:30–19:00 Uhr, Sa 09:00–13:00 Uhr. Sonntag geschlossen.\n\nداروخانه شنبه‌ها تا چه ساعتی باز است؟",
            options = listOf("تا ساعت ۱۳:۰۰", "تا ساعت ۱۹:۰۰", "تعطیل است", "تا ساعت ۱۷:۰۰"),
            correctIndex = 0,
            explanationFa = "در متن نوشته شده: Sa 09:00–13:00 Uhr یعنی شنبه از ۹ تا ۱۳.",
        ),
        OfficialExamItemUi(
            id = "goethe_a2_1", examName = "Goethe-Zertifikat A2", level = "A2", section = "Lesen",
            prompt = "Lieber Ali, ich komme morgen erst um 18 Uhr nach Hause. Kannst du bitte schon Milch und Brot kaufen? Danke, Sara.\n\nسارا از علی چه درخواستی دارد؟",
            options = listOf("شیر و نان بخرد", "ساعت ۱۸ به ایستگاه برود", "غذا بپزد", "ایمیل بفرستد"),
            correctIndex = 0,
            explanationFa = "عبارت «Kannst du bitte schon Milch und Brot kaufen?» درخواست خرید شیر و نان است.",
        ),
        OfficialExamItemUi(
            id = "goethe_b2_1", examName = "Goethe-Zertifikat B2", level = "B2", section = "Lesen",
            prompt = "Trotz der steigenden Energiepreise setzen immer mehr Unternehmen auf nachhaltige Produktionsmethoden.\n\nاین جمله چه مفهومی دارد؟",
            options = listOf("با وجود افزایش قیمت انرژی، شرکت‌های بیشتری به روش‌های پایدار روی می‌آورند.", "به‌دلیل قیمت انرژی، شرکت‌ها تولید را متوقف کردند.", "قیمت انرژی کاهش یافته است.", "روش‌های پایدار همیشه گران‌تر هستند."),
            correctIndex = 0,
            explanationFa = "حرف اضافه‌ی «Trotz + Genitiv» به معنای «با وجودِ / علی‌رغمِ» است.",
        ),
        OfficialExamItemUi(
            id = "telc_a2_1", examName = "Telc Deutsch A2", level = "A2", section = "Sprachbausteine",
            prompt = "Ich fahre jeden Tag ___ dem Bus zur Universität.",
            options = listOf("mit", "auf", "für", "ohne"),
            correctIndex = 0,
            explanationFa = "برای وسایل نقلیه در آلمانی از حرف اضافه‌ی «mit + Dativ» استفاده می‌شود.",
        ),
        OfficialExamItemUi(
            id = "osd_b1_1", examName = "ÖSD Zertifikat B1", level = "B1", section = "Grammatik",
            prompt = "Das ist der Kollege, ___ mir gestern geholfen hat.",
            options = listOf("der", "den", "dem", "dessen"),
            correctIndex = 0,
            explanationFa = "ضمیر موصولی فاعل جمله پیرو (Nominativ مفرد مذکر) برای der Kollege می‌شود «der».",
        ),
        OfficialExamItemUi(
            id = "testdaf_1", examName = "TestDaF (دانشگاهی)", level = "B2/C1", section = "Leseverstehen",
            prompt = "Im Vergleich zum Vorjahr ist die Zahl der internationalen Studierenden um zwölf Prozent gestiegen.\n\nدرصد تغییر تعداد دانشجویان بین‌المللی چقدر بوده؟",
            options = listOf("۱۲ درصد افزایش", "۱۲ درصد کاهش", "بدون تغییر", "۲۰ درصد افزایش"),
            correctIndex = 0,
            explanationFa = "«um zwölf Prozent gestiegen» به معنای «۱۲ درصد افزایش یافته» است.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_3", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Welches Wappen gehört zur Bundesrepublik Deutschland? (نماد رسمی آلمان کدام حیوان است؟)",
            options = listOf("عقاب (Bundesadler)", "شیر (Löwe)", "خرس (Bär)", "گوزن (Hirsch)"),
            correctIndex = 0,
            explanationFa = "نشان رسمی جمهوری فدرال آلمان عقاب سیاه (Bundesadler) است.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_4", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Wann wurde die Bundesrepublik Deutschland gegründet? (جمهوری فدرال آلمان چه سالی تأسیس شد؟)",
            options = listOf("1949", "1945", "1989", "1990"),
            correctIndex = 0,
            explanationFa = "جمهوری فدرال آلمان در ۲۳ مه ۱۹۴۹ با تصویب Grundgesetz تأسیس شد.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_5", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Wer wählt in Deutschland den Bundeskanzler? (صدراعظم آلمان توسط چه نهادی انتخاب می‌شود؟)",
            options = listOf("مجلس فدرال (Bundestag)", "مردم به‌صورت مستقیم", "رئیس‌جمهور", "دادگاه قانون اساسی"),
            correctIndex = 0,
            explanationFa = "صدراعظم (Bundeskanzler) توسط اعضای Bundestag انتخاب می‌شود.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_6", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Was bedeutet „Meinungsfreiheit“ in Deutschland? (آزادی بیان در آلمان به چه معناست؟)",
            options = listOf("هر کس می‌تواند آزادانه نظر خود را بیان کند.", "فقط رسانه‌ها می‌توانند نظر بدهند.", "هیچ قانونی درباره توهین وجود ندارد.", "فقط شهروندان بالای ۳۰ سال حق نظر دارند."),
            correctIndex = 0,
            explanationFa = "بر اساس ماده‌ی ۵ قانون اساسی، آزادی بیان و عقیده یکی از حقوق بنیادین در آلمان است.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_7", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Welche Farben hat die deutsche Flagge? (رنگ‌های پرچم آلمان به ترتیب از بالا کدامند؟)",
            options = listOf("سیاه، قرمز، طلایی (Schwarz-Rot-Gold)", "قرمز، سفید، آبی", "سیاه، سفید، قرمز", "سبز، سفید، قرمز"),
            correctIndex = 0,
            explanationFa = "پرچم آلمان از بالا به پایین سیاه، قرمز و طلایی (Schwarz-Rot-Gold) است.",
        ),
        OfficialExamItemUi(
            id = "einbuergerung_8", examName = "Einbürgerungstest (شهروندی آلمان)", level = "B1", section = "Leben in Deutschland",
            prompt = "Wann feiert Deutschland den Tag der Deutschen Einheit? (روز اتحاد آلمان چه تاریخی است؟)",
            options = listOf("۳ اکتبر (3. Oktober)", "۹ نوامبر", "۱ مه", "۲۴ دسامبر"),
            correctIndex = 0,
            explanationFa = "روز اتحاد دوباره‌ی آلمان (Tag der Deutschen Einheit) در ۳ اکتبر ۱۹۹۰ جشن گرفته می‌شود.",
        ),
    ) + additionalReading

    val placementQuestions = listOf(
        LessonStepUi("Ich ___ aus dem Iran.", "تعیین سطح · A1", listOf("komme", "kommst", "kommt", "kommen"), 0, "A1"),
        LessonStepUi("Gestern ___ ich mit meinen Freunden ins Restaurant gegangen.", "تعیین سطح · A2", listOf("bin", "habe", "war", "werde"), 0, "A2"),
        LessonStepUi("Obwohl es stark regnete, ___ wir spazieren.", "تعیین سطح · B1", listOf("gingen", "gehen", "gegangen", "ging"), 0, "B1"),
        LessonStepUi("Hätte ich mehr Zeit gehabt, ___ ich das Buch zu Ende gelesen.", "تعیین سطح · B2", listOf("hätte", "würde", "wäre", "hatte"), 0, "B2"),
    )
}
