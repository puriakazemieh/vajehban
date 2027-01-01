package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun biography() = workshop(
    number = 201,
    title = "زندگی‌نامه",
    grammar = "در روایت نوشتاری می‌توان از Präteritum استفاده کرد. برای یک رخداد گذشته als و برای رخدادهای تکرارشونده wenn بیاور. فعل صرف‌شده در جملهٔ وابسته در پایان می‌آید.",
    goal = "چهار رویداد فرضی را از کودکی تا کار مرتب کن و پیوند زمانی آن‌ها را توضیح بده.",
    content = """
        die Kindheit|دوران کودکی|In meiner Kindheit [wohnte] ich in einer kleinen Stadt.|در کودکی در شهری کوچک زندگی می‌کردم.|wohnst|wohnen|Später zog meine Familie nach Hamburg.|بعدها خانواده‌ام به هامبورگ نقل مکان کرد.
        der Schulabschluss|مدرک پایان مدرسه|Nach ihrem Schulabschluss [begann] sie eine Ausbildung.|پس از پایان مدرسه دوره‌ای حرفه‌ای را آغاز کرد.|beginnt|beginnen|Die Ausbildung dauerte drei Jahre.|آموزش حرفه‌ای سه سال طول کشید.
        das Praktikum|دورهٔ کارآموزی|[Als] ich das Praktikum machte, lernte ich ein neues Team kennen.|وقتی کارآموزی می‌کردم، با گروه تازه‌ای آشنا شدم.|Ob|Obwohl|Die Kollegen zeigten mir ihre Werkstatt.|همکاران کارگاهشان را به من نشان دادند.
        die Ausbildung|آموزش حرفه‌ای|Während der Ausbildung [arbeitete] Lea jeden zweiten Samstag.|در دوران آموزش حرفه‌ای، لئا یک هفته در میان، روز شنبه کار می‌کرد.|arbeitet|arbeiten|Dafür hatte sie am Montag frei.|در عوض دوشنبه تعطیل بود.
        die Bewerbung|درخواست استخدام|Zuerst [schrieb] Amir eine Bewerbung an ein kleines Hotel.|امیر ابتدا درخواست استخدامی برای هتلی کوچک نوشت.|schreibt|schreiben|Eine Woche später erhielt er eine Einladung.|یک هفته بعد دعوت‌نامه‌ای دریافت کرد.
        der Lebenslauf|سوابق کاری و تحصیلی|In ihrem Lebenslauf [nannte] sie zwei frühere Arbeitgeber.|در رزومه‌اش از دو کارفرمای قبلی نام برد.|nennen|nennst|Sie ergänzte auch ihre Sprachkenntnisse.|مهارت‌های زبانی‌اش را هم اضافه کرد.
        der Umzug|اسباب‌کشی|[Als] der Umzug vorbei war, suchte ich einen Abendkurs.|وقتی اسباب‌کشی تمام شد، دنبال کلاس عصرانه گشتم.|Ob|Damit|In der Bibliothek fand ich einen Aushang.|در کتابخانه یک آگهی پیدا کردم.
        die Erfahrung|تجربه|Dort [sammelte] er erste Erfahrungen im Verkauf.|آنجا نخستین تجربه‌ها را در فروش به دست آورد.|sammelt|sammeln|Später betreute er neue Mitarbeiter.|بعدها کارمندان تازه را راهنمایی کرد.
        der Wechsel|تغییر|Vor dem Wechsel [besprach] sie ihre Pläne mit dem Team.|پیش از تغییر، برنامه‌هایش را با گروه در میان گذاشت.|bespricht|besprechen|Nach dem Gespräch entschied sie sich für die neue Stelle.|پس از گفت‌وگو شغل جدید را انتخاب کرد.
        die Entscheidung|تصمیم|Wenn er vor einer Entscheidung [stand], schrieb er seine Gründe auf.|هر بار که باید تصمیمی می‌گرفت، دلایلش را یادداشت می‌کرد.|steht|standen|So konnte er die Möglichkeiten vergleichen.|این‌طوری می‌توانست گزینه‌ها را مقایسه کند.
        der Anfang|آغاز|Am Anfang [verstand] ich wenig von den Gesprächen im Büro.|اوایل از گفت‌وگوهای دفتر چیز زیادی نمی‌فهمیدم.|verstehe|verstehen|Mit der Zeit wurde es leichter.|به‌مرور آسان‌تر شد.
        die Weiterbildung|آموزش تکمیلی|Ein Jahr später [meldete] sie sich zu einer Weiterbildung an.|یک سال بعد برای دورهٔ آموزش تکمیلی ثبت‌نام کرد.|meldet|melden|Sie wollte mehr über Projektplanung lernen.|می‌خواست دربارهٔ برنامه‌ریزی پروژه بیشتر بداند.
    """,
    level = "B1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14202L),
    StudyResource(StudyResourceType.Reading, 12201L),
    StudyResource(StudyResourceType.Listening, 13201L),
))
