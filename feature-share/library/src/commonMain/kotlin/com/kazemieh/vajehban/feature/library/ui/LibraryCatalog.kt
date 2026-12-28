package com.kazemieh.vajehban.feature.library.ui

data class GrammarTopicUi(
    val id: Long,
    val level: String,
    val title: String,
    val summaryFa: String,
    val examples: List<Pair<String, String>>,
    val relatedDrillId: String,
)

data class ReadingStoryUi(
    val id: Long,
    val level: String,
    val titleDe: String,
    val titleFa: String,
    val paragraphs: List<Pair<String, String>>,
)

data class AudioSongOrPodcastUi(
    val id: Long,
    val kind: String, // "آهنگ" | "پادکست آهسته" | "اخبار ساده"
    val level: String,
    val title: String,
    val artistOrSource: String,
    val lines: List<Pair<String, String>>,
    val lyricsBlankWord: String,
)

data class VideoLessonUi(
    val id: Long,
    val level: String,
    val title: String,
    val duration: String,
    val descFa: String,
    val subtitles: List<Pair<String, String>>,
)

object LibraryCatalog {
    val grammarTopics = listOf(
        GrammarTopicUi(
            1, "A1", "حروف تعریف و جنسیت اسم‌ها (der / die / das)",
            "در آلمانی هر اسم یکی از سه جنسیت مذکر (der)، مؤنث (die) یا خنثی (das) را دارد. پایانه‌های -ung/-heit/-keit همیشه die و -chen/-lein همیشه das هستند.",
            listOf("der Mann / die Frau / das Kind" to "مرد / زن / کودک", "die Zeitung / das Mädchen" to "روزنامه / دختربچه"),
            "gender",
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
    )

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
    )

    val audioItems = listOf(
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
    )

    val videos = listOf(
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
    )
}
