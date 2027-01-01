package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun newsArticle() = workshop(
    number = 304,
    title = "مقالهٔ خبری",
    grammar = "نقل غیرمستقیم را با Konjunktiv I مشخص کن. وقتی صورت آن با خبری یکسان است، می‌توان از Konjunktiv II استفاده کرد. sollen خبری می‌تواند ادعایی از منبع دیگر را منتقل کند.",
    goal = "یک خبر کوتاه بنویس که گفتهٔ منبع، مشاهدهٔ گزارشگر و اطلاعات تأییدنشده را مشخص کند.",
    content = """
        laut Bericht|طبق گزارش|Laut Bericht erklärten die Behörden, die Brücke [sei] bereits überprüft worden.|طبق گزارش، مقام‌ها اعلام کردند پل پیش‌تر بازرسی شده است.|seien|habe|Die Prüfunterlagen wurden noch nicht veröffentlicht.|مدارک بازرسی هنوز منتشر نشده‌اند.
        die Augenzeugin|شاهد زن عینی|Die Augenzeugin sagte, sie [habe] kurz vor dem Ausfall ein Geräusch gehört.|شاهد عینی گفت اندکی پیش از قطعی صدایی شنیده است.|hätten|sei|Andere Reisende haben das Geräusch nicht bemerkt.|مسافران دیگر آن صدا را متوجه نشده‌اند.
        die Pressemitteilung|اطلاعیهٔ مطبوعاتی|In der Mitteilung heißt es, der Betrieb [werde] am Dienstag wieder aufgenommen.|در اطلاعیه آمده فعالیت از سه‌شنبه دوباره آغاز می‌شود.|würdet|werden|Die genaue Uhrzeit nennt die Mitteilung nicht.|اطلاعیه ساعت دقیق را ذکر نمی‌کند.
        die Stellungnahme|موضع رسمی|In der Stellungnahme erklärte die Firma, sie [könne] den Verdacht nicht bestätigen.|شرکت در موضع رسمی اعلام کرد نمی‌تواند این ظن را تأیید کند.|könnest|können|Die Untersuchung läuft nach Angaben der Firma weiter.|به گفتهٔ شرکت، بررسی ادامه دارد.
        die Quellenangabe|ذکر منبع|Die Redaktion berichtet, die Quellenangabe [fehle] im ersten Entwurf.|تحریریه گزارش می‌دهد که ذکر منبع در پیش‌نویس اول جا افتاده است.|fehlet|fehlen|Sie ergänzt den Namen vor der Veröffentlichung.|آن‌ها پیش از انتشار نام را اضافه می‌کنند.
        die unabhängige Bestätigung|تأیید مستقل|Zwei Fahrzeuge [sollen] beteiligt gewesen sein, doch unabhängig bestätigt ist das noch nicht.|گفته می‌شود دو خودرو دخیل بوده‌اند، اما هنوز این موضوع مستقلاً تأیید نشده است.|soll|sollst|Der Bericht nennt deshalb keine endgültige Zahl.|گزارش برای همین عدد قطعی نمی‌دهد.
        die Schätzung|برآورد|Die Sprecherin sagte, die Zahlen [seien] noch vorläufig.|سخنگو گفت اعداد هنوز موقت‌اند.|sei|habe|Die endgültige Schätzung wird nächste Woche veröffentlicht.|برآورد نهایی هفتهٔ آینده منتشر می‌شود.
        eine Angabe überprüfen|ادعایی را بررسی کردن|Der Reporter sagt, er [werde] die Angabe anhand der Originaldatei überprüfen.|گزارشگر می‌گوید گفته را با استفاده از فایل اصلی بررسی خواهد کرد.|werden|würdet|Dafür hat er die Redaktion um Zugriff gebeten.|برای آن از تحریریه دسترسی خواسته است.
        der Widerspruch|تناقض|Die Organisatoren sagten, sie [hätten] beide Einladungen rechtzeitig verschickt.|برگزارکنندگان گفتند هر دو دعوت‌نامه را به‌موقع فرستاده‌اند.|hättest|seien|Eine Empfängerin erinnert sich an ein anderes Datum.|یکی از گیرندگان تاریخ دیگری به خاطر دارد.
        die Beobachtung|مشاهده|Die Reporterin berichtete, vor dem Gebäude [stehe] seit sechs Uhr ein Fernsehteam.|گزارشگر زن خبر داد از ساعت شش گروهی تلویزیونی جلوی ساختمان ایستاده است.|stehen|stehet|Ein Foto zeigt das Team vor dem Haupteingang.|عکسی گروه را جلوی ورودی اصلی نشان می‌دهد.
        das Dementi|تکذیبیه|Der Minister betonte, das Gerücht [treffe] nicht zu.|وزیر تأکید کرد شایعه صحت ندارد.|treffen|treffet|Eine Begründung nannte er dabei nicht.|در آن گفته دلیلی نیاورد.
        die Berichtigung|اصلاحیه|Die Zeitung teilte mit, die falsche Jahreszahl [sei] in der Onlinefassung korrigiert worden.|روزنامه اعلام کرد سال اشتباه در نسخهٔ آنلاین اصلاح شده است.|habe|seien|In der nächsten Druckausgabe erscheint ebenfalls eine Berichtigung.|در شمارهٔ چاپی بعدی هم اصلاحیه می‌آید.
    """,
    level = "B2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14306L),
    StudyResource(StudyResourceType.Reading, 12306L),
    StudyResource(StudyResourceType.Listening, 13305L),
))
