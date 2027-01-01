package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyLesson
import com.kazemieh.vajehban.common.model.StudyPack
import com.kazemieh.vajehban.common.model.StudyQuestion
import com.kazemieh.vajehban.common.model.StudySkill
import com.kazemieh.vajehban.common.model.StudyUnit
import com.kazemieh.vajehban.datacontract.StudyPackSource

internal class BundledStudySource : StudyPackSource {
    private val pack by lazy {
        StudyPack("de-fa.core", 16, introductoryUnits() + listOf(
            weekend(), movingDay(), registration(), clinicAppointment(), clothingComparison(), transitDisruption(),
            sharedMeal(), missedClass(), hotelChange(), buildingRequest(),
            biography(), jobSearch(), jobInterview(), roommateConflict(),
        ) + b1Continuation() + listOf(
            teamMeeting(), production(), negotiation(), newsArticle(),
        ) + b2FurtherUnits() + listOf(
            sourceReview(), policyBrief(),
        ) + c1Continuation() + listOf(
            irony(), appliedTranslation(),
        ) + c2Continuation())
    }
    override fun read() = pack
}

// Authored content. IDs are independent of ordering in the main path.
private fun question(
    prompt: String, instruction: String, answer: String, distractor: String, alternative: String,
    tip: String, audio: String? = null, skill: StudySkill = StudySkill.Grammar,
) = StudyQuestion(prompt, instruction, listOf(answer, distractor, alternative), 0, tip, audio, skill)

private fun lesson(
    id: Long, title: String, guide: String, words: List<Triple<String, String, String?>>,
    vararg questions: StudyQuestion,
) = StudyLesson(
    id, title, "A1", guide, words,
    questions.mapIndexed { index, q ->
        val order = q.options.indices.shuffled(kotlin.random.Random(id + index))
        q.copy(options = order.map { q.options[it] }, correctIndex = order.indexOf(q.correctIndex))
    },
)

private val listening = StudySkill.Listening
private val reading = StudySkill.Reading
private val vocabulary = StudySkill.Vocabulary

private fun ordering() = lesson(
    10001, "اولین سفارش در کافه",
    "برای سفارش مؤدبانه از ich möchte استفاده کن. در پاسخ به پیشخدمت می‌توانی نام خوراکی را همراه bitte بگویی.",
    listOf(Triple("Kaffee", "قهوه", "der"), Triple("Tee", "چای", "der"),
        Triple("Wasser", "آب", "das"), Triple("bestellen", "سفارش دادن", null)),
    question("Guten Tag! Was möchten Sie?", "پیشخدمت چه می‌پرسد؟", "چه میل دارید؟", "کی می‌آیید؟", "کجا می‌روید؟",
        "möchten Sie برای پرسیدن خواستهٔ مشتری است.", skill = vocabulary),
    question("Ich möchte einen Tee und ein Wasser.", "کدام دو نوشیدنی سفارش داده شد؟", "چای و آب", "قهوه و آب", "شیر و چای",
        "Tee یعنی چای و Wasser یعنی آب.", skill = reading),
    question("Einen Kaffee, bitte.", "مشتری کدام مورد را می‌خواهد؟", "قهوه", "آب", "کیک",
        "نام قهوه در آلمانی Kaffee است.", skill = vocabulary),
    question("Hören Sie zu.", "نوشیدنی دوم چیست؟", "آب", "شیر", "چای",
        "پس از und واژهٔ Wasser شنیده می‌شود.", "Ich hätte gern einen Tee und ein Wasser.", listening),
    question("Ich ___ einen Kaffee.", "برای بیان خواستهٔ مؤدبانه چه می‌گویی؟", "möchte", "möchtest", "möchten",
        "برای ich شکل möchte را به کار ببر."),
    question("Was ___ Sie?", "جملهٔ مؤدبانه را کامل کن.", "möchten", "möchtest", "möchte",
        "ضمیر رسمی Sie با möchten می‌آید."),
    question("Ein Wasser, ___.", "سفارش را با «لطفاً» کامل کن.", "bitte", "gestern", "hier",
        "bitte در پایان سفارش آن را مؤدبانه می‌کند."),
    question("Wir möchten jetzt ___.", "معادل «سفارش بدهیم» را پیدا کن.", "bestellen", "schlafen", "lesen",
        "بعد از möchten مصدر در پایان می‌آید.", skill = vocabulary),
    question("Einen Tee ___ einen Kaffee.", "هر دو مورد را با «و» وصل کن.", "und", "oder", "ohne",
        "und هر دو مورد را با هم می‌آورد."),
    question("Was darf es sein?", "فقط آب می‌خواهی. چه می‌گویی؟", "Ein Wasser, bitte.", "Zwei Tee, bitte.", "Einen Kaffee, bitte.",
        "برای یک آب از ein Wasser استفاده کن."),
    question("Für mich einen Kaffee. Und für dich?", "تو چای می‌خواهی. پاسخ مناسب چیست؟", "Für mich einen Tee.", "Ich bin Tee.", "Sie ist hier.",
        "Für mich سفارش خودت را معرفی می‌کند."),
    question("Sonst noch etwas?", "دیگر چیزی نمی‌خواهی. چه می‌گویی؟", "Nein, danke.", "Ja, noch ein Wasser.", "Zwei Kaffee, bitte.",
        "Nein, danke پاسخ کوتاه و مؤدبانه برای رد پیشنهاد است."),
)

private fun objects() = lesson(
    10002, "یک چای یا یک تکه کیک؟",
    "در جملهٔ Der Kuchen ist frisch، کیک فاعل است. در Ich nehme einen Kuchen، مفعول مستقیم است. برای اسم مذکر ein به einen تبدیل می‌شود. برای مؤنث eine و برای خنثی ein ثابت می‌مانند.",
    listOf(Triple("Kuchen", "کیک", "der"), Triple("Suppe", "سوپ", "die"),
        Triple("Brot", "نان", "das"), Triple("nehmen", "برداشتن یا انتخاب کردن", null)),
    question("Der Kuchen ist frisch.", "فاعل جمله کدام است؟", "der Kuchen", "frisch", "ist",
        "تازگی را به کیک نسبت می‌دهیم، پس کیک فاعل است."),
    question("Ich nehme einen Kuchen.", "مفعول مستقیم چیست؟", "einen Kuchen", "ich", "nehme",
        "چه چیزی را انتخاب می‌کنم؟ یک کیک."),
    question("Ich bestelle ___ Tee.", "der Tee، یک چای", "einen", "ein", "einem", "اسم مذکر در حالت مفعولی einen می‌گیرد."),
    question("Wir nehmen ___ Suppe.", "die Suppe، یک سوپ", "eine", "einen", "ein", "حرف تعریف نکرهٔ مؤنث در اینجا eine است."),
    question("Er kauft ___ Brot.", "das Brot، یک نان", "ein", "einen", "einer", "حرف تعریف نکرهٔ خنثی ein می‌ماند."),
    question("___ Kaffee ist heiß.", "یک قهوه فاعل است.", "Ein", "Einen", "Einem", "فاعل مذکر در حالت Nominativ است."),
    question("Sie nimmt ___ Kuchen.", "یک کیک می‌گیرد.", "einen", "ein", "einem", "مفعول مستقیم مذکر را با einen بیاور."),
    question("___ Suppe ist warm.", "سوپ مشخص است. حرف تعریف معرفه را انتخاب کن.", "Die", "Den", "Das", "Suppe مؤنث است."),
    question("Ich nehme ___ Kaffee.", "قهوهٔ مشخص را می‌خواهم.", "den", "der", "dem", "der در حالت مفعول مستقیم به den تبدیل می‌شود."),
    question("Das Brot ist frisch. Ich nehme ___ Brot.", "همان نان را انتخاب کن.", "das", "den", "die", "das برای فاعل و مفعول مستقیم یکسان است."),
    question("Ein Saft für mich!", "جمله را با Ich möchte بازگو کن. Saft مذکر است.", "Ich möchte einen Saft.", "Ich möchte ein Saft.", "Ich möchte einem Saft.", "با تغییر ساخت جمله، حالت دستوری Saft را بررسی کن."),
    question("Das ist eine Tasse.", "حالا همان فنجان را سفارش بده.", "Ich nehme die Tasse.", "Ich nehme der Tasse.", "Ich nehme den Tasse.", "Tasse مؤنث است و در حالت مفعولی die می‌گیرد."),
)

private const val firstOrder = "Zwei Kaffee, bitte. Einen mit Milch und einen ohne Milch."
private const val correction = "Entschuldigung, ich möchte doch keinen Tee. Lieber ein Glas Wasser, bitte."

private fun changes() = lesson(
    10003, "شنیدن و تغییر سفارش",
    "mit یعنی همراه و با Dativ می‌آید. ohne یعنی بدون و با Akkusativ می‌آید. در سفارش، برای اصلاح گفتهٔ قبلی می‌توانی از doch و برای بیان ترجیح از lieber استفاده کنی.",
    listOf(Triple("Milch", "شیر", "die"), Triple("Zucker", "شکر", "der"),
        Triple("Glas", "لیوان", "das"), Triple("lieber", "ترجیحاً", null)),
    question("Bestellung A", "چند قهوه می‌خواهد؟", "دو", "یک", "سه", "در شروع دو قهوه سفارش می‌دهد.", firstOrder, listening),
    question("Bestellung A", "کدام سفارش درست است؟", "یکی با شیر و یکی بدون شیر", "هر دو با شیر", "هر دو بدون شیر", "mit و ohne دو قهوه را از هم متمایز می‌کنند.", firstOrder, listening),
    question("Bestellung B", "کدام نوشیدنی را دیگر نمی‌خواهد؟", "چای", "آب", "شیر", "keinen Tee سفارش چای را لغو می‌کند.", correction, listening),
    question("Bestellung B", "انتخاب نهایی چیست؟", "یک لیوان آب", "یک فنجان قهوه", "دو چای", "پس از lieber انتخاب تازه را می‌شنوی.", correction, listening),
    question("Kaffee ___ Milch", "قهوه با شیر", "mit", "ohne", "bis", "mit همراه بودن را نشان می‌دهد."),
    question("Tee ___ Zucker", "چای بدون شکر", "ohne", "mit", "aus", "برای حذف یک افزودنی از ohne استفاده کن."),
    question("Mit ___ Löffel Zucker.", "یک قاشق شکر، der Löffel", "einem", "einen", "ein", "بعد از mit برای مذکر einem می‌آید."),
    question("Ohne ___ Löffel.", "بدون یک قاشق", "einen", "einem", "einer", "بعد از ohne برای مذکر einen می‌آید."),
    question("Ich möchte ___ Wasser.", "می‌خواهی بگویی آب را ترجیح می‌دهی.", "lieber", "gestern", "links", "lieber بیان ترجیح است."),
    question("Mit Zucker?", "شکر نمی‌خواهی.", "Nein, ohne Zucker.", "Ja, zwei Löffel.", "Ja, mit Zucker.", "درخواستت را با ohne روشن کن."),
    question("Beide mit Milch?", "فقط یکی را با شیر می‌خواهی.", "Nein, nur einen mit Milch.", "Ja, beide.", "Nein, beide ohne Milch.", "nur einen یعنی فقط یکی."),
    question("Ein Tee, richtig?", "به‌جای چای قهوه می‌خواهی.", "Nein, lieber Kaffee.", "Ja, genau.", "Ja, zwei Tee.", "با Nein و سپس ترجیح تازه، سفارش را تغییر بده."),
)

private const val readingText = "Mina bestellt einen Tee ohne Zucker. Ali nimmt einen Kaffee mit Milch. Der Kaffee ist nicht heiß. Ali möchte einen neuen Kaffee. Mina isst keinen Kuchen."

private fun negatives() = lesson(
    10004, "خواندن سفارش و بیان مشکل",
    "برای نفی اسم نکره یا بدون حرف تعریف از kein استفاده کن. برای نفی ویژگی از nicht پیش از صفت استفاده کن. «Ich möchte keinen Kaffee» یعنی قهوه نمی‌خواهم. «Der Kaffee ist nicht heiß» یعنی قهوه داغ نیست.",
    listOf(Triple("heiß", "داغ", null), Triple("kalt", "سرد", null),
        Triple("frisch", "تازه", null), Triple("neu", "جدید", null)),
    question(readingText, "مینا چه نوشیدنی‌ای سفارش می‌دهد؟", "چای بدون شکر", "چای با شیر", "آب", "در جملهٔ اول عبارت ohne Zucker آمده است.", skill = reading),
    question(readingText, "چه کسی قهوه سفارش می‌دهد؟", "علی", "مینا", "هیچ‌کدام", "فاعل جملهٔ دوم Ali است.", skill = reading),
    question(readingText, "مشکل قهوه چیست؟", "داغ نیست", "شیر ندارد", "بیش از حد شیرین است", "nicht heiß یعنی داغ نیست. ممکن است ولرم باشد.", skill = reading),
    question(readingText, "کدام جمله دربارهٔ مینا درست است؟", "کیک نمی‌خورد", "قهوهٔ تازه می‌خواهد", "شکر می‌خواهد", "در جملهٔ آخر keinen Kuchen به کار رفته است.", skill = reading),
    question("Ich möchte ___ Kaffee.", "قهوه نمی‌خواهم.", "keinen", "kein", "keine", "Kaffee مفعول مستقیم مذکر است."),
    question("Der Tee ist ___ heiß.", "چای داغ نیست.", "nicht", "kein", "keinen", "نفی صفت با nicht انجام می‌شود."),
    question("Wir haben ___ Milch.", "شیر نداریم.", "keine", "keinen", "kein", "Milch مؤنث است و با keine منفی می‌شود."),
    question("Das ist ___ Wasser.", "این آب نیست.", "kein", "keinen", "keine", "Wasser خنثی است."),
    question("Das Brot ist frisch.", "تازه بودن را نفی کن.", "Das Brot ist nicht frisch.", "Das Brot ist kein frisch.", "Das ist kein Brot.", "صفت را نفی کن، نه خود نان را."),
    question("Er bestellt einen Saft.", "سفارش آبمیوه را نفی کن.", "Er bestellt keinen Saft.", "Er bestellt kein Saft.", "Er bestellt keine Saft.", "einen در نفی به keinen تبدیل می‌شود."),
    question("Ist das Ihre Suppe?", "سوپ متعلق به تو نیست.", "Nein, das ist nicht meine Suppe.", "Ja, das ist meine Suppe.", "Nein, das ist kein meine Suppe.", "پیش از گروه اسمی دارای صفت ملکی از nicht استفاده کن."),
    question("Möchten Sie noch ein Stück Kuchen?", "کیک نمی‌خواهی، آب می‌خواهی.", "Keinen Kuchen, nur Wasser.", "Kein Wasser, nur Kuchen.", "Ja, ein Stück.", "keinen برای کیک و nur برای محدود کردن سفارش به آب است."),
)

private fun paying() = lesson(
    10005, "صورت‌حساب و پرداخت",
    "با جملهٔ Ich möchte zahlen درخواست پرداخت کن. zusammen یعنی با هم و getrennt یعنی جداگانه. در پایان یک سفارش تازه بساز، آن را تغییر بده و قیمت کل را بپرس.",
    listOf(Triple("Rechnung", "صورت‌حساب", "die"), Triple("zahlen", "پرداخت کردن", null),
        Triple("zusammen", "با هم", null), Triple("getrennt", "جداگانه", null)),
    question("Die Rechnung, bitte.", "چه چیزی درخواست شده؟", "صورت‌حساب", "منو", "آب", "Rechnung در کافه صورت‌حساب است.", skill = vocabulary),
    question("Zusammen oder getrennt?", "پیشخدمت چه می‌پرسد؟", "با هم حساب می‌کنید یا جدا؟", "نقدی یا با کارت؟", "با شیر یا بدون شیر؟", "getrennt یعنی جداگانه.", skill = vocabulary),
    question("Das macht sieben Euro fünfzig.", "مبلغ چقدر است؟", "هفت یورو و پنجاه سنت", "پنج یورو و هفت سنت", "هفتاد و پنج یورو", "عدد دوم بعد از Euro مقدار سنت است.", skill = reading),
    question("Wir zahlen getrennt.", "چند نفر می‌خواهند چگونه پرداخت کنند؟", "هر کس سهم خودش را", "همه با یک پرداخت", "فقط یک نفر برای همه", "فعل zahlen دربارهٔ پرداخت است.", skill = reading),
    question("Ich möchte ___.", "می‌خواهم پرداخت کنم.", "zahlen", "zahlt", "zahlst", "مصدر پس از möchte در انتهای جمله می‌آید."),
    question("Was ___ das zusammen?", "هزینهٔ کل چقدر است؟", "kostet", "kosten", "koste", "برای das فعل سوم شخص مفرد می‌آید."),
    question("Kann ich ___ Karte zahlen?", "پرداخت با کارت", "mit", "ohne", "bis", "برای وسیلهٔ پرداخت mit به کار می‌رود."),
    question("Ich zahle ___.", "نقدی حساب می‌کنم.", "bar", "bald", "dort", "bar یعنی نقدی.", skill = vocabulary),
    question("Tee 2 € · Kuchen 4 €", "یک چای و یک کیک. مبلغ را بگو.", "Sechs Euro.", "Vier Euro.", "Acht Euro.", "دو یورو و چهار یورو در مجموع شش یورو می‌شود."),
    question("Kaffee 3 € · Wasser 2 €", "دو قهوه و یک آب", "Acht Euro.", "Fünf Euro.", "Sieben Euro.", "دو قهوه شش یورو و با آب هشت یورو است."),
    question("Ich bezahle für uns beide.", "کدام گزینه منظور مشتری را می‌رساند؟", "Zusammen, bitte.", "Getrennt, bitte.", "Ohne Milch, bitte.", "für uns beide یعنی به حساب هر دو نفر."),
    question("Sie möchten zahlen.", "برای پرسیدن قیمت کل کدام جمله مناسب است؟", "Was kostet das zusammen?", "Wann öffnen Sie?", "Haben Sie Tee?", "با was kostet قیمت را می‌پرسیم. حالا یک سفارش تازه و یک اصلاح را با صدای خودت تمرین کن."),
)

internal fun cafeUnit() = StudyUnit(
    10005L, "A1", "کارگاه کافه و خرید", "سفارش، تغییر خواسته و پرداخت",
    listOf(ordering(), objects(), changes(), negatives(), paying()),
)
