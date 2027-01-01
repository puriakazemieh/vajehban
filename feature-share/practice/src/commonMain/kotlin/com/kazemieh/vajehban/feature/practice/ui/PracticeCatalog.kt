package com.kazemieh.vajehban.feature.practice.ui

data class PracticeFeatureItem(
    val id: String,
    val icon: String,
    val title: String,
    val sub: String,
)

data class PracticeFeatureGroup(
    val title: String,
    val colorIndex: Int,
    val items: List<PracticeFeatureItem>,
)

data class WordFamily(
    val root: String,
    val fa: String,
    val members: List<Triple<String, String, String?>>,
)

data class SituationPack(
    val id: String,
    val title: String,
    val icon: String,
    val words: List<Triple<String, String, String?>>,
    val summary: String? = null,
    val comparisonForms: Map<String, String> = emptyMap(),
    val phrases: List<Triple<String, String, String?>> = emptyList(),
)

// Suggested practice bands for these sets, not official CEFR classifications.
internal val dailyBands = linkedMapOf(
    "sp_cafe" to "A1", "sp_transit" to "A2", "sp_hotel" to "A1", "sp_doctor" to "A2",
    "sp_directions" to "A1",
    "sp_airport" to "A2",
    "sp_luggage" to "A2",
    "sp_museum" to "A2",
    "sp_weather" to "A1",
    "sp_taxi" to "A2",
    "sp_return" to "A2",
    "sp_shop" to "A1", "sp_job" to "B1",
)

internal val dailyTopics = mapOf(
    "sp_cafe" to ("در کافه" to "سفارش غذا و نوشیدنی"),
    "sp_transit" to ("ایستگاه قطار" to "خرید بلیت"),
    "sp_hotel" to ("هتل" to "تحویل اتاق"),
    "sp_doctor" to ("داروخانه" to "شرح علائم"),
    "sp_directions" to ("پرسیدن آدرس" to "پیدا کردن مسیر"),
    "sp_airport" to ("در فرودگاه" to "پیدا کردن گیت"),
    "sp_luggage" to ("تحویل بار" to "پیگیری چمدان"),
    "sp_museum" to ("بازدید از موزه" to "ساعت بازدید و ورودی"),
    "sp_weather" to ("وضعیت هوا" to "آماده شدن برای گردش"),
    "sp_taxi" to ("گرفتن تاکسی" to "گفتن مقصد و کرایه"),
    "sp_return" to ("بازگشت از سفر" to "هماهنگ کردن زمان بازگشت"),
    "sp_shop" to ("فروشگاه" to "خرید و پرداخت"),
    "sp_job" to ("مصاحبهٔ کاری" to "معرفی سابقهٔ کار"),
)

private val migrationPackIds = listOf("sp_auslaender", "sp_doctor", "sp_housing", "sp_job", "sp_bank")

internal fun situationList(
    daily: Boolean,
    level: String?,
    search: String,
    workplace: Boolean = false,
    migrationOnly: Boolean = false,
    regional: Boolean = false,
): List<SituationPack> {
    val all = PracticeCatalog.situationPacks
    val pool = when {
        regional -> regionalPacks
        workplace -> workplacePacks
        daily -> dailyBands.keys.mapNotNull { id -> all.find { it.id == id } }
        migrationOnly -> migrationPackIds.mapNotNull { id -> all.find { it.id == id } }
        else -> all.sortedBy { migrationPackIds.indexOf(it.id).takeIf { rank -> rank >= 0 } ?: migrationPackIds.size }
    }
    fun normalized(text: String) = com.kazemieh.vajehban.linguistics.GermanLinguistics
        .normalizeSearchQuery(text).filterNot { it.isWhitespace() || it == '\u200c' }
    val query = normalized(search)
    fun matches(value: String) = normalized(value).contains(query)
    return pool.filter { pack ->
        (!daily || level == null || dailyBands[pack.id] == level) &&
            (query.isEmpty() || matches(pack.title) || pack.summary?.let(::matches) == true ||
                (daily && dailyTopics[pack.id]?.let { (title, topic) -> matches(title) || matches(topic) } == true) ||
                pack.words.any { matches(it.first) || matches(it.second) } ||
                pack.phrases.any { matches(it.first) || matches(it.second) } ||
                pack.comparisonForms.values.any(::matches))
    }
}

object PracticeCatalog {
    val groups = listOf(
        PracticeFeatureGroup(
            title = "حافظه و مرور هوشمند",
            colorIndex = 0,
            items = listOf(
                PracticeFeatureItem("reverse", "⇄", "یادآوری دوطرفه", "فارسی ↔ آلمانی"),
                PracticeFeatureItem("families", "🌳", "کارت‌های هم‌خانواده", "واژه‌های هم‌ریشه"),
                PracticeFeatureItem("mistakes", "↩", "کلینیک نقاط ضعف", "اشتباهات پرتکرار"),
                PracticeFeatureItem("night", "🌙", "مرور شبانه", "۵ کارت کلیدی روز"),
            ),
        ),
        PracticeFeatureGroup(
            title = "دستور زبان و ساختار آلمانی",
            colorIndex = 3,
            items = listOf(
                PracticeFeatureItem("gender", "🎨", "جنسیت اسم‌ها", "der / die / das"),
                PracticeFeatureItem("prep", "🔗", "حروف اضافه", "در بافت جمله"),
                PracticeFeatureItem("cases", "📐", "حالت‌های چهارگانه", "Nom / Akk / Dat / Gen"),
                PracticeFeatureItem("sentenceBuild", "🧩", "پازل جمله‌سازی", "بلوک‌های جمله"),
                PracticeFeatureItem("cloze", "⬜", "خالی‌جای‌پرکن", "کلوز بسامدی"),
                PracticeFeatureItem("collocations", "🤝", "هم‌آیندها", "ترکیب‌های رایج"),
            ),
        ),
        PracticeFeatureGroup(
            title = "بازی‌ها و سرعت",
            colorIndex = 4,
            items = listOf(
                PracticeFeatureItem("match", "🔗", "بازی تطبیق", "وصل کردن جفت‌ها"),
                PracticeFeatureItem("memory", "🃏", "بازی حافظه", "پیدا کردن کارت‌ها"),
                PracticeFeatureItem("speed", "⚡", "حالت سریع ۶۰ ثانیه", "رکورد بزن"),
                PracticeFeatureItem("imageMatch", "🖼️", "تطبیق تصویر-واژه", "بدون ترجمه"),
                PracticeFeatureItem("numbers", "🔢", "اعداد و ساعت", "شنیدن و تشخیص"),
                PracticeFeatureItem("dictation", "🎧", "دیکته صوتی", "بشنو و بنویس"),
            ),
        ),
        PracticeFeatureGroup(
            title = "گفتار، تلفظ و شادوئینگ",
            colorIndex = 1,
            items = listOf(
                PracticeFeatureItem("shadow", "🔁", "شادوئینگ", "تکرار با صدای بومی"),
                PracticeFeatureItem("pronun", "🎙️", "تمرین تلفظ", "موج صوتی و A/B"),
                PracticeFeatureItem("listenArrange", "🔊", "گوش کن و بچین", "ترتیب کلمات شنیداری"),
                PracticeFeatureItem("audioOnly", "👂", "فقط‌شنیداری", "هندزفری صوتی"),
            ),
        ),
        PracticeFeatureGroup(
            title = "بافت، مهاجرت و روزانه",
            colorIndex = 2,
            items = listOf(
                PracticeFeatureItem("situations", "🎒", "بسته‌های مهاجرت", "اداره، دکتر، خرید، کار"),
                PracticeFeatureItem("wordday", "📅", "واژه و جمله‌ی روز", "هر روز یکی"),
            ),
        ),
    )

    val wordFamilies = listOf(
        WordFamily("fahren", "رفتن با وسیلهٔ نقلیه", listOf(
            Triple("Fahrt", "سفر با وسیلهٔ نقلیه", "die"),
            Triple("Fahrer", "راننده", "der"),
            Triple("abfahren", "حرکت کردن", null),
            Triple("Abfahrt", "زمان حرکت", "die"),
            Triple("Fahrrad", "دوچرخه", "das"),
        )),
        WordFamily("Arbeit", "کار", listOf(
            Triple("arbeiten", "کار کردن (فعل)", null),
            Triple("Arbeit", "کار (اسم)", "die"),
            Triple("Arbeiter", "کارگر", "der"),
            Triple("Arbeitsplatz", "محل کار", "der"),
            Triple("arbeitslos", "بیکار", null),
        )),
        WordFamily("Freund", "دوست", listOf(
            Triple("Freund", "دوست", "der"),
            Triple("Freundin", "دوست (مؤنث)", "die"),
            Triple("freundlich", "مهربان", null),
            Triple("Freundschaft", "دوستی", "die"),
        )),
        WordFamily("Sprechen", "صحبت", listOf(
            Triple("sprechen", "صحبت کردن", null),
            Triple("Gespräch", "گفتگو", "das"),
            Triple("Sprecher", "گوینده", "der"),
            Triple("Sprache", "زبان", "die"),
        )),
        WordFamily("Wohnen", "سکونت", listOf(
            Triple("wohnen", "زندگی کردن", null),
            Triple("Wohnung", "آپارتمان", "die"),
            Triple("Wohnzimmer", "اتاق نشیمن", "das"),
            Triple("Mitbewohner", "هم‌خانه", "der"),
        )),
    )

    val situationPacks = listOf(
        SituationPack("sp_auslaender", "اداره‌ی مهاجرت (Ausländerbehörde)", "📋", listOf(
            Triple("Antrag", "درخواست اداری", "der"),
            Triple("Termin", "وقت ملاقات", "der"),
            Triple("Anmeldung", "ثبت آدرس", "die"),
            Triple("Aufenthaltstitel", "اجازه‌ی اقامت", "der"),
            Triple("Reisepass", "گذرنامه", "der"),
            Triple("Unterschrift", "امضا", "die"),
        )),
        SituationPack("sp_doctor", "پزشک و داروخانه", "🩺", listOf(
            Triple("Arzt", "پزشک", "der"),
            Triple("Schmerzen", "درد", "die"),
            Triple("Rezept", "نسخه", "das"),
            Triple("Apotheke", "داروخانه", "die"),
            Triple("Krankenkasse", "بیمه‌ی درمانی", "die"),
            Triple("Fieber", "تب", "das"),
        )),
        SituationPack("sp_housing", "اجاره خانه (Wohnungssuche)", "🏠", listOf(
            Triple("Miete", "اجاره‌بها", "die"),
            Triple("Kaution", "ودیعه", "die"),
            Triple("Nebenkosten", "هزینه‌های جانبی", "die"),
            Triple("Vermieter", "صاحب‌خانه", "der"),
            Triple("Mietvertrag", "قرارداد اجاره", "der"),
        )),
        SituationPack("sp_shop", "خرید و فروشگاه", "🛒", listOf(
            Triple("Preis", "قیمت", "der"),
            Triple("Kasse", "صندوق", "die"),
            Triple("Angebot", "تخفیف/پیشنهاد", "das"),
            Triple("Quittung", "رسید", "die"),
            Triple("bezahlen", "پرداخت کردن", null),
        )),
        SituationPack("sp_job", "مصاحبه‌ی کاری (Bewerbung)", "💼", listOf(
            Triple("Lebenslauf", "رزومه", "der"),
            Triple("Erfahrung", "تجربه", "die"),
            Triple("Gehalt", "حقوق", "das"),
            Triple("Vorstellungsgespräch", "مصاحبه کاری", "das"),
            Triple("Stärken", "نقاط قوت", "die"),
        )),
        SituationPack("sp_cafe", "رستوران و کافه", "🍽️", listOf(
            Triple("Speisekarte", "منو", "die"),
            Triple("Rechnung", "صورتحساب", "die"),
            Triple("Trinkgeld", "انعام", "das"),
            Triple("bestellen", "سفارش دادن", null),
            Triple("lecker", "خوشمزه", null),
        )),
        SituationPack("sp_hotel", "هتل و تحویل اتاق", "", listOf(
            Triple("Zimmer", "اتاق", "das"),
            Triple("Schlüssel", "کلید", "der"),
            Triple("Rezeption", "پذیرش", "die"),
            Triple("Frühstück", "صبحانه", "das"),
            Triple("buchen", "رزرو کردن", null),
            Triple("übernachten", "شب ماندن", null),
        )),
        SituationPack("sp_bank", "بانک و حساب بانکی (Bank)", "🏦", listOf(
            Triple("Girokonto", "حساب جاری", "das"),
            Triple("Überweisung", "انتقال وجه", "die"),
            Triple("Kreditkarte", "کارت اعتباری", "die"),
            Triple("Kontonummer", "شماره حساب", "die"),
            Triple("abheben", "برداشت پول", null),
            Triple("Zinsen", "بهره بانکی", "die"),
        )),
        SituationPack("sp_transit", "حمل‌ونقل و قطار (ÖPNV)", "🚆", listOf(
            Triple("Fahrkarte", "بلیط", "die"),
            Triple("Bahnsteig", "سکوی قطار", "der"),
            Triple("Verspätung", "تأخیر", "die"),
            Triple("umsteigen", "تعویض خط/قطار", null),
            Triple("Anschluss", "قطار/اتوبوس اتصالی", "der"),
            Triple("Abfahrt", "حرکت / عزیمت", "die"),
        )),
        SituationPack("sp_directions", "پرسیدن آدرس", "", listOf(
            Triple("Ampel", "چراغ راهنمایی", "die"),
            Triple("Kreuzung", "تقاطع", "die"),
            Triple("Ecke", "گوشه", "die"),
            Triple("geradeaus", "مستقیم", null),
            Triple("abbiegen", "پیچیدن", null),
            Triple("gegenüber", "روبرو", null),
        )),
        SituationPack("sp_airport", "در فرودگاه", "", listOf(
            Triple("Flughafen", "فرودگاه", "der"),
            Triple("Bordkarte", "کارت پرواز", "die"),
            Triple("Ausgang", "خروجی", "der"),
            Triple("Schalter", "باجه", "der"),
            Triple("Reisepass", "گذرنامه", "der"),
            Triple("Flug", "پرواز", "der"),
        )),
        SituationPack("sp_luggage", "تحویل بار", "", listOf(
            Triple("Gepäck", "بار", "das"),
            Triple("Koffer", "چمدان", "der"),
            Triple("Rucksack", "کوله‌پشتی", "der"),
            Triple("Gepäckband", "نوار تحویل بار", "das"),
            Triple("Fundbüro", "دفتر اشیای گمشده", "das"),
            Triple("vermissen", "گم کردن", null),
        )),
        SituationPack("sp_museum", "بازدید از موزه", "", listOf(
            Triple("Museum", "موزه", "das"),
            Triple("Eintritt", "هزینهٔ ورود", "der"),
            Triple("Ausstellung", "نمایشگاه", "die"),
            Triple("Führung", "بازدید با راهنما", "die"),
            Triple("Öffnungszeiten", "ساعات کار", "die"),
            Triple("Ermäßigung", "تخفیف", "die"),
        )),
        SituationPack("sp_weather", "وضعیت هوا", "", listOf(
            Triple("Regen", "باران", "der"),
            Triple("Sonne", "خورشید", "die"),
            Triple("Wind", "باد", "der"),
            Triple("Regenschirm", "چتر", "der"),
            Triple("Wolke", "ابر", "die"),
            Triple("sonnig", "آفتابی", null),
        )),
        SituationPack("sp_taxi", "گرفتن تاکسی", "", listOf(
            Triple("Taxi", "تاکسی", "das"),
            Triple("Fahrer", "راننده", "der"),
            Triple("Ziel", "مقصد", "das"),
            Triple("Fahrpreis", "کرایه", "der"),
            Triple("Stau", "ترافیک سنگین", "der"),
            Triple("anhalten", "توقف کردن", null),
        )),
        SituationPack("sp_return", "بازگشت از سفر", "", listOf(
            Triple("Rückfahrt", "مسیر برگشت", "die"),
            Triple("Ankunft", "ورود", "die"),
            Triple("Fahrplan", "جدول حرکت", "der"),
            Triple("pünktlich", "سر وقت", null),
            Triple("abholen", "دنبال کسی رفتن", null),
            Triple("verschieben", "به تعویق انداختن", null),
        )),
        SituationPack("sp_uni", "دانشگاه و تحصیل (Studium)", "🎓", listOf(
            Triple("Vorlesung", "سخنرانی/کلاس دانشگاه", "die"),
            Triple("Immatrikulation", "ثبت‌نام دانشجویی", "die"),
            Triple("Klausur", "امتحان کتبی", "die"),
            Triple("Stipendium", "بورسیه", "das"),
            Triple("Semester", "ترم تحصیلی", "das"),
            Triple("Mensa", "سلف دانشگاه", "die"),
        )),
        SituationPack("sp_family", "مدرسه و خانواده (Schule)", "🏫", listOf(
            Triple("Kindergarten", "مهدکودک", "der"),
            Triple("Elternabend", "جلسه اولیا", "der"),
            Triple("Zeugnis", "کارنامه", "das"),
            Triple("Hausaufgaben", "تکالیف خانه", "die"),
            Triple("Ferien", "تعطیلات مدرسه", "die"),
        )),
        SituationPack("sp_telecom", "اینترنت و موبایل (Telekom)", "📱", listOf(
            Triple("Datenvolumen", "حجم اینترنت", "das"),
            Triple("Mindestlaufzeit", "مدت حداقل قرارداد", "die"),
            Triple("Kündigungsfrist", "مهلت فسخ قرارداد", "die"),
            Triple("Rechnung", "قبض / صورتحساب", "die"),
            Triple("Anschluss", "خط / اتصال اینترنت", "der"),
        )),
        SituationPack("sp_emergency", "اورژانس و پلیس (Notfall)", "🚨", listOf(
            Triple("Notruf", "شماره اضطراری (112)", "der"),
            Triple("Krankenwagen", "آمبولانس", "der"),
            Triple("Polizei", "پلیس (110)", "die"),
            Triple("Unfall", "تصادف / حادثه", "der"),
            Triple("Ausweis", "کارت شناسایی", "der"),
            Triple("sofort", "فوراً", null),
        )),
    )

    enum class Scene { PLATFORM, CITY, STATION, STUDY }

    data class ShadowingSentence(val german: String, val persian: String, val scene: Scene)

    val shadowingSentences = listOf(
        ShadowingSentence("Wo ist der Bahnhof?", "ایستگاه قطار کجاست؟", Scene.PLATFORM),
        ShadowingSentence("Guten Tag, ich hätte gern einen Termin zur Anmeldung.", "روز بخیر، یک وقت برای ثبت آدرس می‌خواهم.", Scene.CITY),
        ShadowingSentence("Entschuldigung, wie komme ich zum Hauptbahnhof?", "ببخشید، چطور به ایستگاه مرکزی قطار بروم؟", Scene.STATION),
        ShadowingSentence("Ich lerne seit sechs Monaten Deutsch und es macht mir Spaß.", "شش ماه است آلمانی یاد می‌گیرم و برایم لذت‌بخش است.", Scene.STUDY),
        ShadowingSentence("Auf welchem Gleis fährt der Zug nach Berlin ab?", "قطار برلین از کدام سکو حرکت می‌کند؟", Scene.STATION),
        ShadowingSentence("Ich hätte gern eine Fahrkarte nach München.", "یک بلیط به مقصد مونیخ می‌خواهم.", Scene.STATION),
        ShadowingSentence("Muss ich unterwegs umsteigen?", "آیا باید در مسیر قطار عوض کنم؟", Scene.STATION),
        ShadowingSentence("Wie lange dauert die Fahrt?", "سفر چقدر طول می‌کشد؟", Scene.STATION),
        ShadowingSentence("Ist dieser Platz noch frei?", "این صندلی هنوز خالی است؟", Scene.STATION),
        ShadowingSentence("Könnten Sie das bitte etwas langsamer wiederholen?", "لطفاً می‌توانید کمی آهسته‌تر تکرار کنید؟", Scene.STUDY),
    )
}
