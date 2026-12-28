package com.kazemieh.vajehban.feature.lessons.ui

enum class LessonStatus { DONE, CURRENT, LOCKED }

data class LessonStepUi(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val tipFa: String,
    val audioDe: String? = null,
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
)

object LessonsCatalog {
    val initialUnits = listOf(
        LearningUnitUi(
            id = 1, level = "A1.1", title = "واحد ۱ · سلام، معرفی و الفبا", subtitle = "شروع از صفر مطابق سرفصل گوته A1",
            lessons = listOf(
                LessonNodeUi(
                    id = 101, title = "سلام و احوال‌پرسی", level = "A1", status = LessonStatus.DONE,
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

    val textbooks = listOf(
        TextbookChapterUi("sw_a1_1", "Starten Wir! A1", "A1", "درس ۱ · Hallo! Wie heißt du?", listOf(
            Triple("Name", "نام", "der"), Triple("Land", "کشور", "das"), Triple("Sprache", "زبان", "die"), Triple("Nummer", "شماره", "die"),
        )),
        TextbookChapterUi("men_a1_2", "Menschen A1", "A1", "درس ۲ · Beruf und Arbeit", listOf(
            Triple("Beruf", "شغل", "der"), Triple("Arzt", "پزشک", "der"), Triple("Lehrer", "معلم", "der"), Triple("Ingenieur", "مهندس", "der"),
        )),
        TextbookChapterUi("sch_a2_1", "Schritte Plus Neu A2", "A2", "درس ۱ · Ankommen in Deutschland", listOf(
            Triple("Anmeldung", "ثبت آدرس", "die"), Triple("Behörde", "اداره", "die"), Triple("Formular", "فرم", "das"), Triple("Termin", "وقت ملاقات", "der"),
        )),
        TextbookChapterUi("sich_b1_1", "Sicher! B1+", "B1+", "درس ۱ · Freunde und Beziehungen", listOf(
            Triple("Freundschaft", "دوستی", "die"), Triple("Vertrauen", "اعتماد", "das"), Triple("Entscheidung", "تصمیم", "die"), Triple("Meinung", "نظر/دیدگاه", "die"),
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
    )

    val placementQuestions = listOf(
        LessonStepUi("Ich ___ aus dem Iran.", "تعیین سطح · A1", listOf("komme", "kommst", "kommt", "kommen"), 0, "A1"),
        LessonStepUi("Gestern ___ ich mit meinen Freunden ins Restaurant gegangen.", "تعیین سطح · A2", listOf("bin", "habe", "war", "werde"), 0, "A2"),
        LessonStepUi("Obwohl es stark regnete, ___ wir spazieren.", "تعیین سطح · B1", listOf("gingen", "gehen", "gegangen", "ging"), 0, "B1"),
        LessonStepUi("Hätte ich mehr Zeit gehabt, ___ ich das Buch zu Ende gelesen.", "تعیین سطح · B2", listOf("hätte", "würde", "wäre", "hatte"), 0, "B2"),
    )
}
