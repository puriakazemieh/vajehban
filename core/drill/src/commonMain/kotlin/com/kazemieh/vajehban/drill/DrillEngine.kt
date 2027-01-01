package com.kazemieh.vajehban.drill

import com.kazemieh.vajehban.common.model.Word
import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
enum class ExamSkill(val labelFa: String) {
    TRANSLATION("ترجمه"),
    SPELLING("املا"),
    LISTENING("شنیداری"),
    GENDER("جنسیت"),
}

@Serializable
data class ExamQuestion(
    val id: String,
    val skill: ExamSkill,
    val prompt: String,
    val subtitle: String,
    val germanWord: String,
    val persianWord: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = -1,
    val expectedInput: String? = null,
    val audioText: String? = null,
    val explanationFa: String? = null,
)

@Serializable
data class VocabPair(val de: String, val fa: String, val article: String? = null)

@Serializable
data class MultipleChoiceDrillItem(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationFa: String,
    val germanKey: String,
    val persianHint: String = "",
    val audioText: String? = null,
)

@Serializable
data class SentenceArrangeItem(
    val tokens: List<String>,
    val fa: String,
    val illustrationTerm: String? = null,
    val wordOrder: SentenceWordOrder? = null,
)

@Serializable
enum class SentenceWordOrder { MainClause, Question, SubordinateClause }

@Serializable
data class ImageWordItem(
    val article: String,
    val emoji: String,
    val de: String,
    val fa: String,
)

object GermanDrillPools {
    val practicePool = listOf(
        VocabPair("Haus", "خانه", "das"),
        VocabPair("Wasser", "آب", "das"),
        VocabPair("Freund", "دوست", "der"),
        VocabPair("Zeit", "زمان", "die"),
        VocabPair("gehen", "رفتن", null),
        VocabPair("schön", "زیبا", null),
        VocabPair("Buch", "کتاب", "das"),
        VocabPair("Tag", "روز", "der"),
        VocabPair("Bibliothek", "کتابخانه", "die"),
        VocabPair("Reise", "سفر", "die"),
        VocabPair("Arbeit", "کار", "die"),
        VocabPair("Schule", "مدرسه", "die"),
    )

    val genderPool = listOf(
        VocabPair("Haus", "خانه", "das"),
        VocabPair("Frau", "زن", "die"),
        VocabPair("Mann", "مرد", "der"),
        VocabPair("Buch", "کتاب", "das"),
        VocabPair("Tisch", "میز", "der"),
        VocabPair("Lampe", "چراغ", "die"),
        VocabPair("Kind", "کودک", "das"),
        VocabPair("Stadt", "شهر", "die"),
        VocabPair("Apfel", "سیب", "der"),
        VocabPair("Blume", "گل", "die"),
        VocabPair("Auto", "خودرو", "das"),
        VocabPair("Hund", "سگ", "der"),
        VocabPair("Zeitung", "روزنامه", "die"),
        VocabPair("Mädchen", "دختربچه", "das"),
        VocabPair("Lehrer", "معلم", "der"),
        VocabPair("Freiheit", "آزادی", "die"),
    )

    val prepositionPool = listOf(
        MultipleChoiceDrillItem("Ich gehe ___ die Schule.", "به مدرسه می‌روم.", listOf("in", "auf", "an", "zu"), 0, "حرکت به داخل مکان (Wohin?) با in + Akkusativ می‌آید.", "in"),
        MultipleChoiceDrillItem("Das Buch liegt ___ dem Tisch.", "کتاب روی میز است.", listOf("auf", "in", "über", "zu"), 0, "قرار گرفتن ثابت روی سطح (Wo?) با auf + Dativ می‌آید.", "auf"),
        MultipleChoiceDrillItem("Wir warten ___ den Bus.", "منتظر اتوبوس هستیم.", listOf("auf", "für", "an", "mit"), 0, "فعل warten همیشه با حرف اضافه‌ی auf + Akkusativ می‌آید.", "auf"),
        MultipleChoiceDrillItem("Sie fährt ___ dem Auto.", "با ماشین می‌رود.", listOf("mit", "seit", "aus", "zu"), 0, "حرف اضافه‌ی mit همیشه Dativ می‌گیرد.", "mit"),
        MultipleChoiceDrillItem("Ich denke ___ dich.", "به تو فکر می‌کنم.", listOf("an", "auf", "für", "über"), 0, "فعل denken با an + Akkusativ می‌آید.", "an"),
        MultipleChoiceDrillItem("Der Zug kommt ___ Berlin.", "قطار از برلین می‌آید.", listOf("aus", "mit", "nach", "zu"), 0, "برای مبدأ شهر/کشور از aus + Dativ استفاده می‌شود.", "aus"),
        MultipleChoiceDrillItem("Ich fahre ___ dem Zug.", "با قطار می‌روم.", listOf("mit", "für", "ohne", "durch"), 0,
            "برای بیان وسیلهٔ سفر از mit و داتیو استفاده می‌کنیم.", "mit"),
        MultipleChoiceDrillItem("Sie wohnt ___ drei Jahren hier.", "سه سال است اینجا زندگی می‌کند.", listOf("seit", "für", "um", "bis"), 0,
            "مدت زمانی که از گذشته تا حال ادامه دارد با seit می‌آید.", "seit"),
        MultipleChoiceDrillItem("Wir interessieren uns ___ Musik.", "به موسیقی علاقه داریم.", listOf("für", "bei", "mit", "zu"), 0,
            "ساختار sich interessieren für با آکوزاتیو می‌آید.", "für"),
        MultipleChoiceDrillItem("Das Geschenk ist ___ meine Schwester.", "هدیه برای خواهرم است.", listOf("für", "bei", "aus", "mit"), 0,
            "گیرندهٔ هدیه را با für و آکوزاتیو معرفی می‌کنیم.", "für"),
        MultipleChoiceDrillItem("Nach der Besprechung spricht Lara ___ ihrer Kollegin über die geänderten Arbeitszeiten.",
            "لارا پس از جلسه با همکارش دربارهٔ ساعت‌های کاری تغییرکرده صحبت می‌کند.",
            listOf("mit", "ohne", "durch", "gegen"), 0, "طرف گفت‌وگو با mit و داتیو می‌آید.", "mit"),
    )

    val clozePool = listOf(
        MultipleChoiceDrillItem("Ich ___ einen Kaffee, bitte.", "یک قهوه می‌خواهم، لطفاً.", listOf("möchte", "gehe", "sehe", "komme"), 0, "möchte شکل مؤدبانه‌ی «می‌خواهم» برای سفارش است.", "möchte"),
        MultipleChoiceDrillItem("Am Morgen ___ ich Brot.", "صبح نان می‌خورم.", listOf("esse", "trinke", "schlafe", "laufe"), 0, "فعل essen (خوردن) برای اول‌شخص مفرد esse می‌شود.", "esse"),
        MultipleChoiceDrillItem("Er ___ sehr gut Deutsch.", "او خیلی خوب آلمانی صحبت می‌کند.", listOf("spricht", "isst", "geht", "liegt"), 0, "فعل sprechen بی‌قاعده است: er/sie/es spricht.", "spricht"),
        MultipleChoiceDrillItem("Das Wetter ist heute ___.", "هوا امروز خوب است.", listOf("schön", "schnell", "laut", "teuer"), 0, "صفت schön به معنی زیبا/خوب برای توصیف هوا به‌کار می‌رود.", "schön"),
        MultipleChoiceDrillItem("Wir ___ am Wochenende ins Kino.", "آخر هفته به سینما می‌رویم.", listOf("gehen", "essen", "lesen", "kaufen"), 0, "برای رفتن به سینما از فعل gehen + ins Kino استفاده می‌شود.", "gehen"),
        MultipleChoiceDrillItem("Ich bleibe zu Hause, ___ ich krank bin.", "در خانه می‌مانم چون بیمارم.", listOf("weil", "aber", "oder", "und"), 0, "حرف ربط weil جمله‌ی پیرو می‌سازد و فعل را به آخر جمله می‌برد.", "weil"),
        MultipleChoiceDrillItem("Gestern ___ ich in Berlin.", "دیروز در برلین بودم.", listOf("war", "bin", "werde", "bist"), 0,
            "گذشتهٔ سادهٔ sein برای ich به صورت war است.", "war"),
        MultipleChoiceDrillItem("Sie hat den Brief schon ___.", "او نامه را قبلاً نوشته است.", listOf("geschrieben", "schreibt", "schreiben", "schrieb"), 0,
            "در پرفکت پس از hat به اسم مفعول geschrieben نیاز داریم.", "geschrieben"),
        MultipleChoiceDrillItem("Wenn es regnet, ___ wir zu Hause.", "اگر باران ببارد در خانه می‌مانیم.", listOf("bleiben", "bleibt", "bleibe", "geblieben"), 0,
            "پس از جملهٔ وابسته، فعل صرف‌شدهٔ اصلی پیش از فاعل می‌آید.", "bleiben"),
        MultipleChoiceDrillItem("Kannst du das Fenster ___?", "می‌توانی پنجره را باز کنی؟", listOf("öffnen", "öffnest", "öffnet", "geöffnet"), 0,
            "پس از فعل وجهی، مصدر در انتهای جمله قرار می‌گیرد.", "öffnen"),
        MultipleChoiceDrillItem("Ruf bitte an, ___ du am Bahnhof angekommen bist.",
            "لطفاً به‌محض رسیدن به ایستگاه تماس بگیر.", listOf("sobald", "trotzdem", "denn", "sondern"), 0,
            "sobald آغاز بند وابسته و به معنی «به‌محض اینکه» است.", "sobald"),
        MultipleChoiceDrillItem("Die Lieferung ist ___ erfolgt als angekündigt.", "تحویل زودتر از زمان اعلام‌شده انجام شد.",
            listOf("früher", "früh", "früheste", "am frühesten"), 0,
            "پیش از als برای مقایسهٔ دو زمان از صورت مقایسه‌ای früher استفاده می‌کنیم.", "früher"),
        MultipleChoiceDrillItem("Der Termin wurde gestern auf Dienstag ___.", "قرار دیروز به سه‌شنبه منتقل شد.",
            listOf("verschoben", "verschiebt", "verschieben", "verschob"), 0,
            "در گذشتهٔ مجهول، پس از wurde اسم مفعول verschoben در پایان می‌آید.", "verschoben"),
    )

    val collocationPool = listOf(
        MultipleChoiceDrillItem("eine Entscheidung ___", "تصمیم گرفتن", listOf("treffen", "machen", "geben", "nehmen"), 0, "در آلمانی با Entscheidung فعل treffen به‌کار می‌رود.", "treffen"),
        MultipleChoiceDrillItem("einen Fehler ___", "اشتباه کردن", listOf("machen", "treffen", "tun", "geben"), 0, "هم‌آیند طبیعی آلمانی: einen Fehler machen.", "machen"),
        MultipleChoiceDrillItem("eine Frage ___", "سؤال پرسیدن", listOf("stellen", "machen", "geben", "legen"), 0, "سؤال پرسیدن در آلمانی eine Frage stellen است.", "stellen"),
        MultipleChoiceDrillItem("Sport ___", "ورزش کردن", listOf("treiben", "machen", "tun", "spielen"), 0, "Sport treiben ترکیب استاندارد ورزش کردن است.", "treiben"),
        MultipleChoiceDrillItem("eine Pause ___", "استراحت کردن", listOf("machen", "treffen", "geben", "stellen"), 0, "eine Pause machen یعنی استراحت کردن.", "machen"),
        MultipleChoiceDrillItem("einen Termin ___", "وقت ملاقات تعیین کردن", listOf("vereinbaren", "trinken", "wohnen", "laufen"), 0,
            "برای هماهنگ کردن زمان ملاقات از einen Termin vereinbaren استفاده می‌شود.", "einen Termin vereinbaren"),
        MultipleChoiceDrillItem("eine Bewerbung ___", "درخواست استخدام نوشتن", listOf("schreiben", "schlafen", "laufen", "stehen"), 0,
            "برای نوشتن درخواست شغلی می‌گوییم eine Bewerbung schreiben.", "eine Bewerbung schreiben"),
        MultipleChoiceDrillItem("Rücksicht auf andere ___", "مراعات دیگران را کردن", listOf("nehmen", "bringen", "fahren", "sehen"), 0,
            "ترکیب Rücksicht nehmen با auf و آکوزاتیو می‌آید.", "Rücksicht auf andere nehmen"),
        MultipleChoiceDrillItem("einen Antrag ___", "درخواست رسمی دادن", listOf("stellen", "trinken", "schlafen", "wohnen"), 0,
            "برای ارائهٔ درخواست رسمی می‌گوییم einen Antrag stellen.", "einen Antrag stellen"),
        MultipleChoiceDrillItem("ein Gespräch ___", "گفت‌وگو کردن", listOf("führen", "kochen", "essen", "wohnen"), 0,
            "ترکیب ein Gespräch führen یعنی گفت‌وگو کردن.", "ein Gespräch führen"),
    )

    val casePool = listOf(
        MultipleChoiceDrillItem("Ich sehe ___ Mann. (der Mann)", "مرد را می‌بینم (Akkusativ).", listOf("den", "dem", "der", "des"), 0, "اسم مذکر در حالت مفعول مستقیم (Akkusativ) از der به den تغییر می‌کند.", "den"),
        MultipleChoiceDrillItem("Ich helfe ___ Frau. (die Frau)", "به زن کمک می‌کنم (Dativ).", listOf("der", "die", "den", "dem"), 0, "فعل helfen همیشه Dativ می‌گیرد؛ die در Dativ به der تبدیل می‌شود.", "der"),
        MultipleChoiceDrillItem("Das ist das Auto ___ Lehrers. (der Lehrer)", "این ماشین معلم است (Genitiv).", listOf("des", "dem", "den", "der"), 0, "در حالت ملکی (Genitiv) مذکر، der به des و به اسم s/es اضافه می‌شود.", "des"),
        MultipleChoiceDrillItem("Wir fahren mit ___ Zug. (der Zug)", "با قطار می‌رویم (Dativ).", listOf("dem", "den", "der", "das"), 0, "پس از mit همیشه Dativ می‌آید؛ der به dem تبدیل می‌شود.", "dem"),
        MultipleChoiceDrillItem("___ Kind spielt im Garten. (das Kind)", "کودک در باغ بازی می‌کند.", listOf("Das", "Dem", "Den", "Des"), 0,
            "فاعل خنثی در نومیناتیو آرتیکل das می‌گیرد.", "Das"),
        MultipleChoiceDrillItem("Wir danken ___ Gästen. (die Gäste)", "از مهمانان تشکر می‌کنیم.", listOf("den", "die", "dem", "des"), 0,
            "فعل danken داتیو می‌گیرد و آرتیکل جمع در داتیو den است.", "den"),
        MultipleChoiceDrillItem("Sie kauft ___ Tasche. (eine Tasche)", "او کیفی می‌خرد.", listOf("eine", "einer", "einen", "einem"), 0,
            "مفعول مستقیم مؤنث در آکوزاتیو با eine می‌آید.", "eine"),
        MultipleChoiceDrillItem("Das Dach ___ Hauses ist rot. (das Haus)", "سقف خانه قرمز است.", listOf("des", "der", "dem", "den"), 0,
            "در گنیتیو خنثی از des و پسوند es استفاده می‌کنیم.", "des"),
        MultipleChoiceDrillItem("Ich suche ___ Schlüssel. (der Schlüssel)", "دنبال کلید می‌گردم.", listOf("den", "dem", "der", "des"), 0,
            "مفعول مستقیم مذکر در آکوزاتیو den می‌گیرد.", "den"),
        MultipleChoiceDrillItem("___ Bücher gehören mir. (die Bücher)", "کتاب‌ها مال من هستند.", listOf("Die", "Den", "Der", "Dem"), 0,
            "کتاب‌ها فاعل جمع در نومیناتیو هستند.", "Die"),
        MultipleChoiceDrillItem("Die Trainerin lobt ___ Kinder.", "مربی از بچه‌ها تعریف می‌کند (Akkusativ، جمع).",
            listOf("die", "den", "der", "dem"), 0, "حرف تعریف جمع در آکوزاتیو die است.", "die Kinder"),
        MultipleChoiceDrillItem("Die Taschen ___ Reisenden stehen im Flur.", "کیف‌های مسافران در راهرو هستند (Genitiv، جمع).",
            listOf("der", "die", "den", "des"), 0, "حرف تعریف جمع در حالت ملکی der است.", "der Reisenden"),
        MultipleChoiceDrillItem("Ich schreibe ___ Freunden eine Nachricht.", "به دوستان پیام می‌نویسم (Dativ، جمع).",
            listOf("den", "die", "der", "des"), 0, "در داتیو جمع از den استفاده می‌کنیم. Freunde هم به Freunden تبدیل می‌شود.", "den Freunden"),
    )

    val numbersPool = listOf(
        MultipleChoiceDrillItem("der dritte Oktober", "سوم اکتبر", listOf("۰۳.۱۰", "۱۰.۰۳", "۱۳.۱۰", "۰۳.۱۱"), 0,
            "در تاریخ آلمانی روز را پیش از ماه می‌نویسیم. Oktober ماه دهم است.", "der dritte Oktober", audioText = "der dritte Oktober"),
        MultipleChoiceDrillItem("der einundzwanzigste März", "بیست و یکم مارس", listOf("۲۱.۰۳", "۱۲.۰۳", "۲۱.۰۵", "۰۱.۰۳"), 0,
            "einundzwanzigste یعنی بیست و یکم و März ماه سوم است.", "der einundzwanzigste März", audioText = "der einundzwanzigste März"),
        MultipleChoiceDrillItem("der zwölfte Mai", "دوازدهم مه", listOf("۱۲.۰۵", "۰۵.۱۲", "۱۲.۰۳", "۰۲.۰۵"), 0,
            "zwölfte عدد ترتیبی دوازدهم است و Mai ماه پنجم است.", "der zwölfte Mai", audioText = "der zwölfte Mai"),
        MultipleChoiceDrillItem("siebzehn", "هفده", listOf("۱۷", "۷۰", "۷", "۷۱"), 0, "siebzehn = 7 + 10 = ۱۷ (هفتاد می‌شود siebzig).", "siebzehn", audioText = "siebzehn"),
        MultipleChoiceDrillItem("dreiundvierzig", "چهل‌وسه", listOf("۴۳", "۳۴", "۴۴", "۳۳"), 0, "در آلمانی یکان قبل از دهگان خوانده می‌شود: drei-und-vierzig = ۴۳.", "dreiundvierzig", audioText = "dreiundvierzig"),
        MultipleChoiceDrillItem("neunzig", "نود", listOf("۹۰", "۱۹", "۹", "۹۹"), 0, "پسوند -zig نشانه‌ی دهگان است: neunzig = ۹۰.", "neunzig", audioText = "neunzig"),
        MultipleChoiceDrillItem("hundertfünf", "صد و پنج", listOf("۱۰۵", "۱۵", "۵۰۰", "۱۵۰"), 0, "hundert (۱۰۰) + fünf (۵) = ۱۰۵.", "hundertfünf", audioText = "hundertfünf"),
        MultipleChoiceDrillItem("Es ist Viertel nach drei.", "ساعت سه و ربع است.", listOf("۰۳:۱۵", "۰۲:۴۵", "۰۳:۳۰", "۰۳:۴۵"), 0, "Viertel nach یعنی یک ربع گذشته از ساعت.", "Viertel nach drei", audioText = "Es ist Viertel nach drei"),
        MultipleChoiceDrillItem("der erste Januar", "اول ژانویه", listOf("۰۱.۰۱", "۱۱.۰۱", "۰۱.۱۱", "۱۰.۰۱"), 0,
            "erste یعنی نخستین و Januar ماه اول است.", "der erste Januar", audioText = "der erste Januar"),
        MultipleChoiceDrillItem("der dreißigste April", "سی‌ام آوریل", listOf("۳۰.۰۴", "۰۳.۰۴", "۳۰.۰۸", "۱۳.۰۴"), 0,
            "dreißigste روز سی‌ام و April ماه چهارم است.", "der dreißigste April", audioText = "der dreißigste April"),
    )

    val sentencePool = listOf(
        SentenceArrangeItem(listOf("Wo", "ist", "der", "Bahnhof?"), "ایستگاه قطار کجاست؟", "Bahnhof", SentenceWordOrder.Question),
        SentenceArrangeItem(listOf("Das", "Buch", "liegt", "auf", "dem", "Tisch"), "کتاب روی میز است.", "Buch", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Wie", "spät", "ist", "es?"), "ساعت چند است؟", "Uhr", SentenceWordOrder.Question),
        SentenceArrangeItem(listOf("Wir", "fahren", "an", "den", "See"), "به کنار دریاچه می‌رویم.", "See", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Das", "Auto", "steht", "vor", "dem", "Haus"), "ماشین جلوی خانه است.", "Auto", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Der", "Hund", "schläft", "im", "Garten"), "سگ در باغ خوابیده است.", "Hund", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Ich", "kaufe", "Brot", "und", "Milch"), "نان و شیر می‌خرم.", "Brot", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Ich", "gehe", "heute", "ins", "Kino"), "امروز به سینما می‌روم.", "Kino", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Wir", "lernen", "jeden", "Tag", "Deutsch"), "ما هر روز آلمانی یاد می‌گیریم.", "lernen", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Sie", "trinkt", "gern", "grünen", "Tee"), "او دوست دارد چای سبز بنوشد.", "Tee", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Der", "Zug", "kommt", "um", "acht"), "قطار ساعت هشت می‌آید.", "Zug", SentenceWordOrder.MainClause),
        SentenceArrangeItem(listOf("Ich", "bleibe", "hier,", "weil", "es", "regnet"), "اینجا می‌مانم چون باران می‌بارد.", "Regen", SentenceWordOrder.SubordinateClause),
    )

    val imagePool = listOf(
        ImageWordItem("der", "🏞️", "See", "دریاچه"),
        ImageWordItem("der", "🚉", "Bahnhof", "ایستگاه قطار"),
        ImageWordItem("das", "☕", "Café", "کافه"),
        ImageWordItem("der", "🍎", "Apfel", "سیب"),
        ImageWordItem("das", "🏠", "Haus", "خانه"),
        ImageWordItem("der", "🐕", "Hund", "سگ"),
        ImageWordItem("die", "☀️", "Sonne", "خورشید"),
        ImageWordItem("das", "📚", "Buch", "کتاب"),
        ImageWordItem("das", "🚗", "Auto", "خودرو"),
        ImageWordItem("der", "🌧️", "Regen", "باران"),
        ImageWordItem("das", "🍞", "Brot", "نان"),
        ImageWordItem("die", "⏰", "Uhr", "ساعت"),
    )
}

object DrillEngine {
    fun practiceSet(
        pool: List<MultipleChoiceDrillItem>,
        random: Random = Random.Default,
    ): List<MultipleChoiceDrillItem> = pool.shuffled(random).map { item ->
        require(item.correctIndex in item.options.indices)
        val order = item.options.indices.shuffled(random)
        item.copy(options = order.map(item.options::get), correctIndex = order.indexOf(item.correctIndex))
    }


    /**
     * Builds the exact 4-skill WordBag exam from design spec:
     * 2 Translation MC + 2 Spelling Input + 2 Listening MC + 2 Gender MC = 8 questions.
     */
    fun buildBagExam(
        bagWords: List<Word>,
        random: Random = Random.Default,
    ): List<ExamQuestion> {
        val personal = bagWords.filter { it.de.isNotBlank() && it.fa.isNotBlank() }
            .map { VocabPair(it.de.trim(), it.fa.trim(), it.article?.trim()?.lowercase()) }
            .distinctBy { it.de.lowercase() }
        val merged = (personal + GermanDrillPools.practicePool).distinctBy { it.de.lowercase() }

        // Use the shared pool for distractors and fill only missing targets with practice words.
        fun targets(preferred: List<VocabPair>, fallback: List<VocabPair>): List<VocabPair> {
            val chosen = preferred.shuffled(random).take(2)
            if (chosen.size == 2) return chosen
            val extra = fallback.filter { candidate ->
                chosen.none { it.de.equals(candidate.de, ignoreCase = true) }
            }.distinctBy { it.de.lowercase() }.shuffled(random)
            return chosen + extra.take(2 - chosen.size)
        }

        val questions = mutableListOf<ExamQuestion>()
        var qNum = 1

        // 2 Translation MC
        targets(personal, GermanDrillPools.practicePool).forEach { target ->
            val distractors = merged.map { it.fa }.distinct().filterNot { it == target.fa }.shuffled(random).take(3)
            val opts = (listOf(target.fa) + distractors).shuffled(random)
            questions += ExamQuestion(
                id = "q_${qNum++}",
                skill = ExamSkill.TRANSLATION,
                prompt = target.de,
                subtitle = "معنی درست واژه‌ی آلمانی را انتخاب کن",
                germanWord = target.de,
                persianWord = target.fa,
                options = opts,
                correctIndex = opts.indexOf(target.fa),
                explanationFa = "«${target.de}» به معنی «${target.fa}» است.",
            )
        }

        // 2 Spelling Input
        targets(personal, GermanDrillPools.practicePool).forEach { target ->
            questions += ExamQuestion(
                id = "q_${qNum++}",
                skill = ExamSkill.SPELLING,
                prompt = target.fa,
                subtitle = "معادل آلمانی را تایپ کن",
                germanWord = target.de,
                persianWord = target.fa,
                expectedInput = target.de,
                explanationFa = "املای درست: ${target.de}",
            )
        }

        // 2 Listening MC
        targets(personal, GermanDrillPools.practicePool).forEach { target ->
            val distractors = merged.filter { it.de != target.de }.shuffled(random).take(3).map { it.de }
            val opts = (listOf(target.de) + distractors).shuffled(random)
            questions += ExamQuestion(
                id = "q_${qNum++}",
                skill = ExamSkill.LISTENING,
                prompt = "به تلفظ گوش بده",
                subtitle = "کدام واژه پخش شد؟",
                germanWord = target.de,
                persianWord = target.fa,
                options = opts,
                correctIndex = opts.indexOf(target.de),
                audioText = target.de,
                explanationFa = "واژه‌ی پخش‌شده «${target.de}» (${target.fa}) بود.",
            )
        }

        // 2 Gender MC
        val opts = listOf("der", "die", "das")
        val nouns = personal.filter { it.article in opts }
        targets(nouns, GermanDrillPools.genderPool.filter { it.article in opts }).forEach { target ->
            val art = requireNotNull(target.article)
            questions += ExamQuestion(
                id = "q_${qNum++}",
                skill = ExamSkill.GENDER,
                prompt = target.de,
                subtitle = "حرف تعریف درست (${target.fa}) را انتخاب کن",
                germanWord = target.de,
                persianWord = target.fa,
                options = opts,
                correctIndex = opts.indexOf(art),
                explanationFa = "جنسیت درست: $art ${target.de} (${target.fa})",
            )
        }

        return questions
    }

    fun isSpellingCorrect(userInput: String, expected: String): Boolean {
        val normUser = userInput.trim().lowercase()
        val normExp = expected.trim().lowercase()
        if (normUser == normExp) return true
        val noUmlautExp = normExp.replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
        return normUser == noUmlautExp
    }

    fun buildGenderDrill(count: Int = 8, random: Random = Random.Default): List<MultipleChoiceDrillItem> =
        GermanDrillPools.genderPool.shuffled(random).take(count).map { item ->
            val opts = listOf("der", "die", "das")
            val art = item.article ?: "der"
            val ruleHint = when {
                item.de.endsWith("ung") || item.de.endsWith("heit") || item.de.endsWith("keit") ->
                    "اسم‌های با پایانه‌ی -ung / -heit / -keit همیشه مؤنث (die) هستند."
                item.de.endsWith("chen") || item.de.endsWith("lein") ->
                    "اسم‌های تصغیری با پایانه‌ی -chen / -lein همیشه خنثی (das) هستند."
                item.de.endsWith("er") && art == "der" ->
                    "بسیاری از اسم‌های شغلی و فاعلی با -er مذکر (der) هستند."
                else -> "حرف تعریف درست: $art ${item.de} (${item.fa})"
            }
            MultipleChoiceDrillItem(
                prompt = item.de,
                subtitle = item.fa,
                options = opts,
                correctIndex = opts.indexOf(art).coerceAtLeast(0),
                explanationFa = ruleHint,
                germanKey = item.de,
                persianHint = item.fa,
            )
        }

    fun buildImageMatchDrill(count: Int = 6, random: Random = Random.Default): List<MultipleChoiceDrillItem> =
        GermanDrillPools.imagePool.shuffled(random).take(count).map { item ->
            val choices = GermanDrillPools.imagePool.filter { it.de != item.de }.shuffled(random).take(2)
            val opts = (choices + item).shuffled(random)
            MultipleChoiceDrillItem(
                prompt = item.emoji,
                subtitle = "واژه‌ی آلمانی این تصویر چیست؟",
                options = opts.map { "${it.article} ${it.de}" },
                correctIndex = opts.indexOf(item),
                explanationFa = "${item.emoji} = ${item.de} (${item.fa})",
                germanKey = item.de,
                persianHint = item.fa,
            )
        }
}
