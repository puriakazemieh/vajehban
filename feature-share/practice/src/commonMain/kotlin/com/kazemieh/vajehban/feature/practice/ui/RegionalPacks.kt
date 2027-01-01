package com.kazemieh.vajehban.feature.practice.ui

private val regionalVocabulary = """
    @at_produce|اتریش · میوه و سبزی
    die Marille|die Aprikose|زردآلو
    der Paradeiser|die Tomate|گوجه‌فرنگی
    der Erdapfel|die Kartoffel|سیب‌زمینی
    die Ribisel|die Johannisbeere|انگورفرنگی
    der Kren|der Meerrettich|ترب کوهی
    der Karfiol|der Blumenkohl|گل‌کلم
    die Fisole|die grüne Bohne|لوبیاسبز
    die Melanzani|die Aubergine|بادمجان
    der Vogerlsalat|der Feldsalat|سبزی سالادیِ نوسلی
    das Eierschwammerl|der Pfifferling|قارچ خوراکی شانترل
    @at_kitchen|اتریش · آشپزخانه و نانوایی
    der Topfen|der Quark|پنیر تازهٔ کوارک
    das Obers|die Sahne|خامه
    das Schlagobers|die Schlagsahne|خامهٔ هم‌زدنی یا زده‌شده
    das Faschierte|das Hackfleisch|گوشت چرخ‌کرده
    die Germ|die Hefe|خمیرمایه
    die Palatschinke|der dünne Pfannkuchen|پنکیک نازک
    die Semmel|das Brötchen|نان گرد کوچک
    der Krapfen|der Berliner|شیرینی خمیری گردِ سرخ‌شده
    die Jause|der Imbiss|میان‌وعده
    der Powidl|das Pflaumenmus|خمیر یا مربای غلیظ آلو
    @at_home|اتریش · خانه و ساختمان
    die Stiege|die Treppe|پلکان
    das Stiegenhaus|das Treppenhaus|راه‌پلهٔ ساختمان
    der Kasten|der Schrank|کمد
    der Sessel|der Stuhl|صندلی معمولی
    der Polster|das Kissen|بالش یا کوسن
    das Sackerl|die Tüte|کیسه
    der Mistkübel|der Mülleimer|سطل زباله
    das Häferl|der Becher|ماگ یا فنجان
    das Vorzimmer|der Eingangsflur|راهروی ورودی خانه
    ein Zimmer ausmalen|ein Zimmer streichen|رنگ زدن دیوارهای اتاق
    @at_services|اتریش · خرید و خدمات
    der Jänner|der Januar|ژانویه
    die Kassa|die Kasse|صندوق پرداخت
    das Pickerl|der Aufkleber|برچسب، گاهی برچسب معاینهٔ خودرو
    die Trafik|der Tabakladen|دکه یا مغازهٔ مجاز فروش دخانیات
    der Meldezettel|das Wohnsitz-Meldeformular|فرم اعلام نشانی محل سکونت
    die Matura|das Abitur|مدرک یا آزمون پایان دبیرستان با کارکرد مشابه
    der Vorrang|die Vorfahrt|حق تقدم در عبور
    die Bim|die Straßenbahn|تراموا، محاوره‌ای
    der Gehsteig|der Gehweg|پیاده‌رو
    der Geschirrspüler|die Spülmaschine|ماشین ظرف‌شویی
    @at_language|اتریش · مدرسه و گفت‌وگو
    der Beistrich|das Komma|ویرگول
    das Rufzeichen|das Ausrufezeichen|علامت تعجب
    das Federpennal|das Federmäppchen|جامدادی
    der Einser|die Eins|نمرهٔ یک
    der Bub|der Junge|پسر
    heuer|dieses Jahr|امسال
    sich ausgehen|ausreichen|کافی بودن یا جواب دادن
    anläuten|an der Tür klingeln|زنگ درِ خانه را زدن
    das Anbot|das Angebot|پیشنهاد یا پیش‌فاکتور
    auf Urlaub fahren|in den Urlaub fahren|به تعطیلات رفتن
    @ch_traffic|سوئیس · رفت‌وآمد
    das Velo|das Fahrrad|دوچرخه
    das Billett|die Fahrkarte|بلیت وسیلهٔ نقلیه
    das Perron|der Bahnsteig|سکوی قطار
    das Trottoir|der Gehweg|پیاده‌رو
    parkieren|parken|پارک کردن
    die Reservation|die Reservierung|رزرو
    das Tram|die Straßenbahn|تراموا
    das Postauto|der Postbus|اتوبوس مسیرهای شبکهٔ پست سوئیس
    der Vortritt|die Vorfahrt|حق تقدم در عبور
    der Fussgängerstreifen|der Zebrastreifen|خط عابر پیاده
    @ch_food|سوئیس · خوردنی‌ها
    das Rüebli|die Karotte|هویج
    das Gipfeli|das Croissant|نان کره‌ای هلالی
    der Rahm|die Sahne|خامه
    die Glace|das Speiseeis|بستنی
    der Nüsslisalat|der Feldsalat|سبزی سالادیِ نوسلی
    das Znüni|die Vormittagspause mit Imbiss|میان‌وعدهٔ پیش از ظهر
    das Zvieri|der Nachmittagsimbiss|میان‌وعدهٔ بعدازظهر
    das Weggli|das Milchbrötchen|نان گرد و نرم شیری
    die Rande|die Rote Bete|چغندر قرمز
    die Zucchetti|die Zucchini|کدو سبز
    @ch_home|سوئیس · خانه و محله
    der Abwart|der Hausmeister|سرایدار ساختمان
    das Lavabo|das Waschbecken|روشویی
    der Estrich|der Dachboden|اتاقک زیر شیروانی
    zügeln|umziehen|اسباب‌کشی کردن
    die Storen|die Rollläden oder Markisen|کرکره یا سایه‌بان
    die Kehrichtabfuhr|die Müllabfuhr|جمع‌آوری زباله
    der Pöstler|der Briefträger|نامه‌رسان
    die Parterrewohnung|die Erdgeschosswohnung|آپارتمان طبقهٔ همکف
    das Couvert|der Briefumschlag|پاکت نامه
    das Quartier|das Stadtviertel|محله
    @ch_work|سوئیس · خرید و کار
    das Natel|das Handy|تلفن همراه، تعبیر قدیمی‌تر سوئیسی
    Ferien nehmen|Urlaub nehmen|مرخصی گرفتن
    das Salär|das Gehalt|حقوق کار
    die Lehre|die Berufsausbildung|کارآموزی حرفه‌ای
    der Lernende|der Auszubildende|کارآموز حرفه‌ای
    der Detailhandel|der Einzelhandel|خرده‌فروشی
    das Occasionsauto|der Gebrauchtwagen|خودروی دست‌دوم
    die Offerte|das Angebot|پیشنهاد قیمت
    der Einzahlungsschein|der Zahlschein|برگهٔ پرداخت، اصطلاح رایج قدیمی‌تر
    das Poulet|das Hähnchen|مرغ یا گوشت مرغ
    @ch_services|سوئیس · اداره و خدمات
    das Spital|das Krankenhaus|بیمارستان
    der Kanton|das Bundesland|کانتون، واحد تشکیل‌دهندهٔ سوئیس
    der Gemeindeammann|der Gemeindepräsident|رئیس اجرایی شهرداری در برخی کاربردهای سوئیسی
    die Einwohnerkontrolle|das Einwohnermeldeamt|ادارهٔ ثبت نشانی ساکنان
    das Zivilstandsamt|das Standesamt|ادارهٔ ثبت احوال
    die Betreibung|die Vollstreckung einer Geldforderung|روند قانونی پیگیری بدهی در سوئیس
    die Traktandenliste|die Tagesordnung|دستور جلسه
    die Vernehmlassung|die öffentliche Konsultation|مشورت عمومی در فرایند تدوین مقررات
    der Voranschlag|der Haushaltsentwurf|پیش‌نویس بودجه
    die Schulpflege|das örtliche Schulaufsichtsgremium|نهاد محلی نظارت مدرسه در برخی کانتون‌ها
""".trimIndent()

internal val regionalPacks: List<SituationPack> = regionalVocabulary.split('@')
    .filter { it.isNotBlank() }
    .map { section ->
        val (heading, entries) = section.trim().split('\n', limit = 2)
        val (id, title) = heading.split('|')
        val forms = linkedMapOf<String, String>()
        val words = entries.lineSequence().filter { it.isNotBlank() }.map { line ->
            val (regional, comparison, meaning) = line.split('|').also { require(it.size == 3) }
            val article = regional.substringBefore(' ').takeIf { it in setOf("der", "die", "das") }
            val term = if (article == null) regional else regional.substringAfter(' ')
            check(forms.put(term, comparison) == null)
            Triple(term, meaning, article)
        }.toList()
        SituationPack("regional_$id", title, "", words, comparisonForms = forms)
    }
