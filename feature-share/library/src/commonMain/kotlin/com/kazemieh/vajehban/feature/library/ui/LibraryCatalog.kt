package com.kazemieh.vajehban.feature.library.ui

data class GrammarTopicUi(
    val id: Long,
    val level: String,
    val title: String,
    val summaryFa: String,
    val examples: List<Pair<String, String>>,
    val relatedDrillId: String,
    val context: com.kazemieh.vajehban.linguistics.DictExampleSentence? = null,
)

data class ReadingStoryUi(
    val id: Long,
    val level: String,
    val titleDe: String,
    val titleFa: String,
    val paragraphs: List<Pair<String, String>>,
    val detectChapters: Boolean = false,
    val chapterStarts: List<Int> = emptyList(),
) {
    init {
        require(chapterStarts.isEmpty() || (
            chapterStarts.first() == 0 &&
                chapterStarts.last() in paragraphs.indices &&
                chapterStarts.zipWithNext().all { (start, end) -> start < end }
            ))
    }

    internal val chapterCount get() = chapterStarts.size.coerceAtLeast(1)
    internal val readerPages by lazy { readerSections(paragraphs, detectChapters) }

    internal fun chapterRange(chapter: Int): IntRange {
        require(chapter in 0 until chapterCount)
        return (chapterStarts.getOrNull(chapter) ?: 0) until
            (chapterStarts.getOrNull(chapter + 1) ?: paragraphs.size)
    }
}

data class AudioSongOrPodcastUi(
    val id: Long,
    val kind: String, // "آهنگ" | "پادکست آهسته" | "اخبار ساده"
    val level: String,
    val title: String,
    val artistOrSource: String,
    val lines: List<Pair<String, String>>,
    val lyricsBlankWord: String,
    val titleFa: String = "",
)

data class VideoLessonUi(
    val id: Long,
    val level: String,
    val title: String,
    val duration: String,
    val descFa: String,
    val subtitles: List<Pair<String, String>>,
    val timedClip: TimedClip? = null,
) {
    init {
        require(timedClip == null || timedClip.cueDurationsMs.size == subtitles.size)
    }
}

object LibraryCatalog {
    // A compact foundation path. IDs remain stable for saved references and search.
    val foundations = listOf(1L, 2L, 7L, 11L)
    val grammarTopics = (listOf(
        GrammarTopicUi(
            1, "A1", "حروف تعریف و جنسیت اسم‌ها (der / die / das)",
            "در آلمانی هر اسم یکی از سه جنسیت مذکر (der)، مؤنث (die) یا خنثی (das) را دارد. پایانه‌های -ung/-heit/-keit همیشه die و -chen/-lein همیشه das هستند.",
            listOf("der Mann / die Frau / das Kind" to "مرد / زن / کودک", "die Zeitung / das Mädchen" to "روزنامه / دختربچه"),
            "gender",
            com.kazemieh.vajehban.linguistics.DictExampleSentence(
                "Das Kind liest die Zeitung.", "کودک روزنامه می‌خواند.", "A1",
            ),
        ),
        GrammarTopicUi(
            2, "A1", "جایگاه فعل در جمله‌ی خبری و پرسشی (Verbposition)",
            "در جمله‌ی خبری آلمانی فعل صرف‌شده همیشه در جایگاه دوم (Position 2) قرار می‌گیرد — حتی اگر قید زمان در ابتدای جمله بیاید.",
            listOf("Ich gehe heute ins Kino." to "امروز به سینما می‌روم.", "Heute gehe ich ins Kino." to "امروز من به سینما می‌روم."),
            "sentenceBuild",
        ),
        GrammarTopicUi(
            3, "A2", "حالت‌های چهارگانه (Nominativ / Akkusativ / Dativ / Genitiv)",
            "در آلمانی نقش دستوری اسم با تغییر حرف تعریف نشان داده می‌شود. در Akkusativ فقط مذکر تغییر می‌کند (der → den)؛ در Dativ همه تغییر می‌کنند (der/das → dem، die → der).",
            listOf("Ich sehe den Freund." to "دوست را می‌بینم (Akkusativ).", "Ich helfe der Frau." to "به زن کمک می‌کنم (Dativ)."),
            "cases",
        ),
        GrammarTopicUi(
            4, "A2", "حروف اضافه‌ی دوحالته (Wechselpräpositionen)",
            "حروف اضافه‌ی in, auf, an, über, unter, vor, hinter, neben, zwischen با پرسش «کجا؟ (Wo?)» حالت Dativ و با «به کجا؟ (Wohin?)» حالت Akkusativ می‌گیرند.",
            listOf("Das Buch liegt auf dem Tisch." to "کتاب روی میز است (ثابت = Dativ).", "Ich lege das Buch auf den Tisch." to "کتاب را روی میز می‌گذارم (حرکت = Akkusativ)."),
            "prep",
        ),
        GrammarTopicUi(
            5, "B1", "جملات پیرو با weil / dass / obwohl (Nebensätze)",
            "حروف ربط وابسته‌ساز فعل صرف‌شده را به آخرین جایگاه جمله می‌فرستند. پیش از حرف ربط همیشه ویرگول قرار می‌گیرد.",
            listOf("Ich bleibe zu Hause, weil ich krank bin." to "در خانه می‌مانم چون بیمارم.", "Er sagt, dass er morgen kommt." to "او می‌گوید که فردا می‌آید."),
            "cloze",
        ),
        GrammarTopicUi(
            6, "A1", "صرف افعال حال ساده (Präsens)",
            "ریشه‌ی فعل + پایانه‌های ثابت: ich -e، du -st، er/sie/es -t، wir -en، ihr -t، sie/Sie -en.",
            listOf("ich lerne / du lernst / er lernt" to "یاد می‌گیرم / می‌گیری / می‌گیرد"),
            "presentVerb",
        ),
        GrammarTopicUi(
            7, "A1", "افعال جداشدنی (Trennbare Verben)",
            "پیشوندهای تأکیدی (an-, auf-, aus-, ein-, mit-, vor-, zurück-) در جمله‌ی خبری حال به انتهای جمله می‌روند.",
            listOf("Ich stehe um 7 Uhr auf." to "ساعت ۷ بیدار می‌شوم.", "Er ruft mich morgen an." to "او فردا به من زنگ می‌زند."),
            "separable",
        ),
        GrammarTopicUi(
            8, "A1", "افعال مدال (Modalverben)",
            "können، müssen، dürfen، wollen، sollen، möchten: فعل مدال صرف‌شده جایگاه ۲ و مصدر فعل اصلی در انتهای جمله.",
            listOf("Ich muss heute arbeiten." to "باید امروز کار کنم.", "Wir können Deutsch sprechen." to "می‌توانیم آلمانی صحبت کنیم."),
            "modalVerb",
        ),
        GrammarTopicUi(
            9, "A1", "ساختن جمع اسم‌ها (Pluralbildung)",
            "حرف تعریف جمع برای همه‌ی اسم‌ها «die» است. الگوهای رایج: -e، -er، -n/-en، -s و تغییر اوملائوت.",
            listOf("der Tag → die Tage" to "روز → روزها", "das Haus → die Häuser" to "خانه → خانه‌ها"),
            "pluralForm",
        ),
        GrammarTopicUi(
            10, "A2", "زمان گذشته‌ی کامل محاوره‌ای (Perfekt)",
            "haben/sein (جایگاه ۲) + Partizip II (آخر جمله). افعال حرکتی و تغییر حالت با sein ساخته می‌شوند.",
            listOf("Ich habe Deutsch gelernt." to "آلمانی یاد گرفتم.", "Wir sind nach Berlin gefahren." to "به برلین رفتیم."),
            "pastAux",
        ),
        GrammarTopicUi(
            11, "A2", "گذشته‌ی ساده (Präteritum) برای sein/haben/Modalverben",
            "در مکالمه‌ی روزمره برای sein (war)، haben (hatte) و افعال مدال (konnte، musste) معمولاً Präteritum به‌کار می‌رود.",
            listOf("Ich war gestern müde." to "دیروز خسته بودم.", "Er hatte keine Zeit." to "او وقت نداشت."),
            "cloze",
        ),
        GrammarTopicUi(
            12, "A2", "ضمایر شخصی و ملکی در Akkusativ و Dativ",
            "ضمیر mich/dich/ihn/uns در مفعول بی‌واسطه و mir/dir/ihm/ihr/uns در مفعول باواسطه (Dativ).",
            listOf("Er hilft mir." to "او به من کمک می‌کند.", "Ich sehe dich." to "تو را می‌بینم."),
            "pronouns",
        ),
        GrammarTopicUi(
            13, "A2", "صفت تفضیلی و عالی (Komparativ & Superlativ)",
            "برای مقایسه: Komparativ + als (schneller als)؛ برای برابری: so ... wie؛ برای عالی: am ...-sten.",
            listOf("Berlin ist größer als Bonn." to "برلین بزرگ‌تر از بن است.", "gut → besser → am besten" to "خوب → بهتر → بهترین"),
            "comparison",
        ),
        GrammarTopicUi(
            14, "B1", "آینده‌ی ساده (Futur I)",
            "فعل کمکی werden (جایگاه ۲) + مصدر فعل اصلی در انتهای جمله. برای برنامه یا پیش‌بینی آینده.",
            listOf("Ich werde morgen lernen." to "فردا درس خواهم خواند."),
            "sentenceBuild",
        ),
        GrammarTopicUi(
            15, "B1", "صرف صفت پیش از اسم (Adjektivdeklination)",
            "پایانه‌ی صفت بر اساس حرف تعریف (معرف، نامعرف، بدون حرف تعریف)، جنسیت و Kasus تغییر می‌کند.",
            listOf("der gute Freund / einen guten Freund" to "دوست خوب (Nom / Akk)"),
            "cases",
        ),
        GrammarTopicUi(
            16, "B1", "جملات موصولی (Relativsätze)",
            "ضمیر موصولی جنسیت و شمار را از اسم مرجع و Kasus را از نقش خود در جمله‌ی پیرو می‌گیرد.",
            listOf("Das Buch, das ich lese, ist spannend." to "کتابی که می‌خوانم هیجان‌انگیز است."),
            "cases",
        ),
        GrammarTopicUi(
            17, "B1", "مصدر با zu (Infinitiv mit zu)",
            "پس از افعال و عباراتی مثل versuchen، planen، vergessen، es ist wichtig ساختار zu + Infinitiv می‌آید.",
            listOf("Ich versuche, pünktlich zu kommen." to "سعی می‌کنم سر وقت بیایم."),
            "sentenceBuild",
        ),
        GrammarTopicUi(
            18, "B2", "جملات مجهول (Passiv)",
            "werden + Partizip II برای Passiv عملی (Vorgangspassiv) و sein + Partizip II برای حالت (Zustandspassiv).",
            listOf("Das Haus wird gebaut." to "خانه در حال ساخته شدن است.", "Die Tür ist geöffnet." to "در باز است."),
            "cloze",
        ),
        GrammarTopicUi(
            19, "B2", "وجه شرطی و مؤدبانه (Konjunktiv II)",
            "برای آرزو، شرط غیرواقعی و درخواست بسیار مؤدبانه: wäre، hätte، könnte، würde + Infinitiv.",
            listOf("Wenn ich Zeit hätte, würde ich reisen." to "اگر وقت داشتم، سفر می‌کردم."),
            "cloze",
        ),
        GrammarTopicUi(
            20, "C1", "اسمی‌سازی و نقل‌قول غیرمستقیم (Nominalisierung & Konjunktiv I)",
            "در متون علمی، خبری و اداری آلمان به‌جای جمله‌ی پیرو از ساختار اسمی و برای نقل‌قول از Konjunktiv I استفاده می‌شود.",
            listOf("Wegen des Regens bleiben wir hier." to "به‌علت باران اینجا می‌مانیم.", "Er sagte, er habe keine Zeit." to "او گفت وقت ندارد."),
            "cloze",
        ),
        GrammarTopicUi(
            21, "A1", "پرسیدن زمان و مکان (Fragewörter)",
            "در سؤال با واژهٔ پرسشی، واژهٔ پرسشی پیش از فعل صرف‌شده می‌آید. برای مبدأ از woher، برای مقصد از wohin و برای محل از wo استفاده می‌کنیم.",
            listOf("Wo ist das Gleis?" to "خط قطار کجاست؟", "Wohin fährst du?" to "کجا می‌روی؟"),
            "questionWord",
        ),
        GrammarTopicUi(
            22, "A1", "منفی کردن اسم (kein)",
            "اگر اسم با حرف تعریف نامعین یا بدون حرف تعریف آمده باشد، معمولاً آن را با kein منفی می‌کنیم. پایان آن به جنس، شمار و حالت اسم وابسته است.",
            listOf("Ich habe keine Fahrkarte." to "بلیت ندارم.", "Das ist kein Zug." to "این قطار نیست."),
            "negativeForm",
        ),
        GrammarTopicUi(
            23, "A2", "فعل‌های انعکاسی (Reflexive Verben)",
            "وقتی فاعل کاری را روی خودش انجام می‌دهد، ضمیر انعکاسی با فاعل هماهنگ می‌شود. در جملهٔ دوم، چون دندان‌ها مفعول مستقیم‌اند، از mir استفاده می‌کنیم.",
            listOf("Ich wasche mich." to "خودم را می‌شویم.", "Ich putze mir die Zähne." to "دندان‌هایم را مسواک می‌زنم."),
            "reflexive",
        ),
        GrammarTopicUi(
            24, "A2", "ساخت اسم مفعول (Partizip II)",
            "در بسیاری از فعل‌های باقاعده، ge به آغاز ریشه و t به پایان آن اضافه می‌شود. در فعل‌های قوی، ریشه می‌تواند تغییر کند و معمولاً پایان en داریم.",
            listOf("Ich habe Brot gekauft." to "نان خریدم.", "Wir haben viel gelesen." to "زیاد مطالعه کردیم."),
            "participle",
        ),
    ) + a1Grammar + a2WeekendGrammar + a2MovingGrammar + a2AdditionalGrammar + b1BiographyGrammar + b1AdditionalGrammar + b2MeetingGrammar + b2AdditionalGrammar + advancedGrammar + c1AdditionalGrammar + c2AdditionalGrammar + workshopGrammar).sortedBy { topic -> foundations.indexOf(topic.id).takeIf { it >= 0 } ?: foundations.size }

    val stories = listOf(
        ReadingStoryUi(
            1, "A1", "Ein Tag in Berlin", "یک روز در برلین",
            listOf(
                "Am Morgen trinke ich Kaffee und esse frisches Brot." to "صبح قهوه می‌نوشم و نان تازه می‌خورم.",
                "Dann gehe ich zu Fuß in die Bibliothek und lerne Deutsch." to "سپس پیاده به کتابخانه می‌روم و آلمانی می‌خوانم.",
                "Am Abend treffe ich meinen Freund im Café. Das Wetter ist sehr schön." to "عصر دوستم را در کافه می‌بینم. هوا خیلی خوب است.",
            ),
        ),
        ReadingStoryUi(
            4, "A1", "Frühstück im Café", "صبحانه در کافه",
            listOf(
                "Heute gehe ich mit meinem Freund ins Café. Wir sitzen am Fenster." to "امروز با دوستم به کافه می‌روم. کنار پنجره می‌نشینیم.",
                "Ich bestelle Kaffee und ein Brot mit Käse. Mein Freund trinkt Wasser." to "قهوه و نان و پنیر سفارش می‌دهم. دوستم آب می‌نوشد.",
                "Auf dem Tisch liegt ein Buch. Wir lesen die erste Seite zusammen." to "کتابی روی میز است. صفحهٔ اول را با هم می‌خوانیم.",
            ),
        ),
        ReadingStoryUi(
            5, "A2", "Der Zug nach München", "قطار مونیخ",
            listOf(
                "Am Bahnhof kaufe ich eine Fahrkarte nach München. Mein Zug fährt erst in einer Stunde." to "در ایستگاه بلیتی به مقصد مونیخ می‌خرم. تا حرکت قطارم هنوز یک ساعت مانده است.",
                "Auf dem Fahrplan steht Gleis drei. Dann höre ich eine Durchsage und gehe zu Gleis fünf." to "در برنامهٔ حرکت خط سه نوشته شده است. سپس اطلاعیه‌ای می‌شنوم و به خط پنج می‌روم.",
                "Eine Frau auf dem Bahnsteig fragt mich nach der Zeit. Wir fahren mit demselben Zug." to "خانمی روی سکو از من ساعت را می‌پرسد. هر دو با یک قطار می‌رویم.",
            ),
        ),
        ReadingStoryUi(
            6, "A2", "Am See", "کنار دریاچه",
            listOf(
                "Heute ist das Wetter schön. Meine Schwester und ich fahren mit der Bahn an einen See." to "امروز هوا خوب است. من و خواهرم با قطار کنار دریاچه می‌رویم.",
                "Am Wasser steht ein kleines Haus. Auf einer Bank liegt ein rotes Buch." to "کنار آب خانهٔ کوچکی است. یک کتاب قرمز روی نیمکتی است.",
                "Ein Kind kommt zurück und holt das Buch. Wir bleiben bis zum Abend." to "کودکی برمی‌گردد و کتاب را برمی‌دارد. ما تا عصر می‌مانیم.",
            ),
        ),
        ReadingStoryUi(
            2, "A2", "Die Anmeldung beim Bürgeramt", "ثبت آدرس در اداره‌ی شهروندی",
            listOf(
                "Ali wohnt seit einer Woche in einer neuen Wohnung in München." to "علی یک هفته است در آپارتمان جدیدی در مونیخ زندگی می‌کند.",
                "Heute hat er einen Termin für die Anmeldung. Er nimmt seinen Reisepass mit." to "امروز وقت ثبت آدرس دارد. گذرنامه‌اش را با خود می‌برد.",
                "Die Arbeit im Büro geht schnell und Ali bekommt seine Bestätigung." to "کار در اداره سریع پیش می‌رود و علی برگه‌ی تأییدیه‌اش را می‌گیرد.",
            ),
        ),
        ReadingStoryUi(
            3, "B1", "Eine wichtige Entscheidung", "یک تصمیم مهم",
            listOf(
                "Sara möchte in Deutschland arbeiten, weil sie dort neue Erfahrungen sammeln will." to "سارا می‌خواهد در آلمان کار کند چون می‌خواهد تجربه‌های جدیدی به‌دست آورد.",
                "Sie spricht schon gut Deutsch und bereitet sich auf das Vorstellungsgespräch vor." to "او همین الان هم خوب آلمانی صحبت می‌کند و برای مصاحبه‌ی کاری آماده می‌شود.",
            ),
        ),
    ) + a1Readings + a2WeekendReadings + a2MovingReadings + b1BiographyReadings + b1ContinuationReadings + b2MeetingReadings + b2ContinuationReadings + advancedReadings + c1ContinuationReadings + c2ContinuationReadings + chapterReadings + workshopReadings

    val audioItems = listOf(
        AudioSongOrPodcastUi(
            id = 4, kind = "گفت‌وگو", level = "A1", title = "Am Bahnhof", artistOrSource = "واژه‌بان",
            lines = listOf(
                "Entschuldigung, fährt dieser Zug nach Rostock?" to "ببخشید، این قطار به روستوک می‌رود؟",
                "Nein, Sie müssen in Lübeck umsteigen." to "نه، باید در لوبک قطار عوض کنید.",
                "Wie viel Zeit habe ich zum Umsteigen?" to "چقدر برای عوض کردن قطار وقت دارم؟",
                "Sie haben zwölf Minuten." to "دوازده دقیقه وقت دارید.",
            ),
            lyricsBlankWord = "umsteigen",
        ),
        AudioSongOrPodcastUi(
            5, "گفت‌وگو", "A2", "Ein Zimmer reservieren", "واژه‌بان",
            listOf(
                "Haben Sie noch ein Zimmer für zwei Nächte?" to "برای دو شب اتاق خالی دارید؟",
                "Ja, ein Doppelzimmer mit Blick auf den Park." to "بله، یک اتاق دونفره رو به پارک.",
                "Ist das Frühstück im Preis enthalten?" to "صبحانه در قیمت اتاق حساب شده است؟",
                "Ja, wir servieren es ab sieben Uhr." to "بله، از ساعت هفت صبحانه می‌دهیم.",
                "Dann nehme ich das Zimmer." to "پس اتاق را می‌گیرم.",
            ), "Frühstück", "رزرو اتاق",
        ),
        AudioSongOrPodcastUi(
            6, "پادکست", "B1", "Kurznachrichten", "واژه‌بان",
            listOf(
                "Hier sind die Nachrichten aus unserer Stadt." to "این هم خبرهای شهر ما.",
                "Die neue Brücke wird am Freitag eröffnet." to "پل جدید جمعه افتتاح می‌شود.",
                "Ab Samstag fährt der Bus wieder bis zum Bahnhof." to "از شنبه اتوبوس دوباره تا ایستگاه قطار می‌رود.",
                "Am Wochenende bleibt die Stadtbibliothek wegen Bauarbeiten geschlossen." to "کتابخانهٔ شهر آخر هفته به‌دلیل عملیات ساختمانی تعطیل است.",
            ), "Brücke", "اخبار کوتاه",
        ),
        AudioSongOrPodcastUi(
            1, "آهنگ", "A2", "99 Luftballons (گزیده آموزشی)", "Nena",
            listOf(
                "Hast du etwas Zeit für mich?" to "آیا کمی وقت برای من داری؟",
                "Dann singe ich ein Lied für dich." to "پس آهنگی برایت می‌خوانم.",
                "Von neunundneunzig Luftballons auf ihrem Weg zum Horizont." to "از نودونه بادکنک در مسیرشان به‌سوی افق.",
            ),
            lyricsBlankWord = "Zeit",
        ),
        AudioSongOrPodcastUi(
            2, "پادکست آهسته", "A2", "Slow German · Kaffee und Kuchen", "پادکست فرهنگی آلمان",
            listOf(
                "In Deutschland trinkt man am Nachmittag gern Kaffee und isst Kuchen." to "در آلمان عصرها با علاقه قهوه می‌نوشند و کیک می‌خورند.",
                "Das ist eine schöne Tradition für Familie und Freunde." to "این یک سنت زیبا برای خانواده و دوستان است.",
            ),
            lyricsBlankWord = "Kaffee",
        ),
        AudioSongOrPodcastUi(
            3, "اخبار ساده", "B1", "Nachrichtenleicht · Neues Deutschlandticket", "اخبار آهسته",
            listOf(
                "Mit dem Deutschlandticket können Menschen viele Züge und Busse nutzen." to "با بلیط سراسری آلمان مردم می‌توانند از بسیاری قطارها و اتوبوس‌ها استفاده کنند.",
                "Das Ticket hilft beim Sparen von Geld und Zeit." to "این بلیط به صرفه‌جویی در پول و زمان کمک می‌کند.",
            ),
            lyricsBlankWord = "Ticket",
        ),
    ) + a1Listening + a2WeekendListening + a2MovingListening + b1BiographyListening + b1ContinuationListening + b2MeetingListening + b2ContinuationListening + advancedListening + c1ContinuationListening + c2ContinuationListening + workshopListening + listeningSupplement

    val videos = listOf(
        VideoLessonUi(
            id = 3, level = "A1", title = "سفارش در کافه", duration = "متن درس",
            descFa = "درخواست مؤدبانه و پرسیدن قیمت",
            subtitles = listOf(
                "Ich hätte gern einen Tee mit Zitrone." to "یک چای با لیمو می‌خواهم.",
                "Möchten Sie auch ein Stück Kuchen?" to "یک تکه کیک هم میل دارید؟",
                "Ja, bitte. Wie viel kostet das zusammen?" to "بله، لطفاً. روی هم چقدر می‌شود؟",
                "Das macht sechs Euro." to "می‌شود شش یورو.",
            ),
        ),
        VideoLessonUi(
            4, "A1", "خرید بلیت", "متن درس", "سفر با قطار",
            listOf(
                "Eine Fahrkarte nach Dresden, bitte." to "یک بلیت به درسدن، لطفاً.",
                "Nur hin oder hin und zurück?" to "یک‌طرفه یا رفت‌وبرگشت؟",
                "Nur hin. Von welchem Gleis fährt der Zug ab?" to "یک‌طرفه. قطار از کدام خط حرکت می‌کند؟",
                "Heute fährt er von Gleis acht ab." to "امروز از خط هشت حرکت می‌کند.",
            ),
        ),
        VideoLessonUi(
            5, "B1", "مصاحبه کاری", "متن درس", "تجربهٔ کاری و زمان شروع",
            listOf(
                "Welche Aufgaben hatten Sie in Ihrer letzten Stelle?" to "در شغل قبلی‌تان چه وظایفی داشتید؟",
                "Ich habe Kunden beraten und Bestellungen bearbeitet." to "به مشتریان مشاوره می‌دادم و سفارش‌ها را بررسی می‌کردم.",
                "Wann könnten Sie bei uns anfangen?" to "چه زمانی می‌توانید کارتان را پیش ما شروع کنید؟",
                "Ab dem ersten März bin ich verfügbar." to "از اول مارس در دسترس هستم.",
            ),
        ),
        VideoLessonUi(
            6, "A2", "پرسیدن آدرس", "متن درس", "مسیریابی در شهر",
            listOf(
                "Wie komme ich von hier zum Museum?" to "از اینجا چطور به موزه بروم؟",
                "Gehen Sie geradeaus bis zur Ampel." to "تا چراغ راهنمایی مستقیم بروید.",
                "Muss ich dort links abbiegen?" to "آنجا باید به چپ بپیچم؟",
                "Genau, das Museum liegt gleich neben der Bank." to "دقیقاً، موزه درست کنار بانک است.",
            ),
        ),
        VideoLessonUi(
            1, "A1", "تلفظ حروف صدادار آلمانی (ä, ö, ü)", "۰۴:۳۰",
            "آموزش عملی نحوه‌ی قرارگیری لب‌ها برای تلفظ دقیق اوملائوت‌ها با مثال‌های روزمره.",
            listOf(
                "Hören Sie genau zu: schön, groß, über, Mädchen." to "دقت کنید و گوش دهید: زیبا، بزرگ، بالای، دختربچه.",
                "Sprechen Sie jedes Wort laut nach!" to "هر واژه را با صدای بلند تکرار کنید!",
            ),
        ),
        VideoLessonUi(
            2, "A2", "مکالمه واقعی در فروشگاه و نانوایی", "۰۵:۵۰",
            "سفارش نان، پرسیدن قیمت و پرداخت در صندوق با زیرنویس دوزبانه‌ی کلیک‌پذیر.",
            listOf(
                "Guten Tag! Ich hätte gern ein Brot und zwei Brötchen." to "روز بخیر! یک نان و دو نان کوچک می‌خواهم.",
                "Das macht zusammen vier Euro fünfzig. Bar oder mit Karte?" to "جمعاً می‌شود چهار یورو و پنجاه سنت. نقد یا با کارت؟",
            ),
        ),
    ) + animatedDialogues
}

internal fun AudioSongOrPodcastUi.displayTitle(station: String) =
    if (id == 4L) station else titleFa.ifBlank { title }

internal fun AudioSongOrPodcastUi.matches(filter: String?, query: String, station: String) =
    matchesLesson(level, filter, query, listOf(title, displayTitle(station), kind, artistOrSource), lines)

internal fun AudioSongOrPodcastUi.passage(start: Int, end: Int?, repeat: Boolean): String {
    if (start !in lines.indices) return ""
    val last = if (repeat) (end ?: start).coerceIn(start, lines.lastIndex) else lines.lastIndex
    val text = lines.subList(start, last + 1).joinToString(" ") { it.first }
    return if (repeat) "$text $text" else text
}
