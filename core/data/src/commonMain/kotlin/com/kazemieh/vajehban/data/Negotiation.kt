package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun negotiation() = workshop(
    number = 303,
    title = "مذاکره",
    grammar = "برای پیشنهاد فرضی در حال از würde + مصدر استفاده کن. برای شرط تحقق‌نیافته در گذشته، hätte یا wäre را با Partizip II همراه کن. تصمیم واقعی را از سناریوی فرضی جدا نگه دار.",
    goal = "در مذاکره یک گزینهٔ جایگزین با هزینه و پیامد مشخص پیشنهاد بده و در پایان توافق را خلاصه کن.",
    content = """
        die Verhandlungsposition|موضع مذاکره|Mit einer längeren Frist [wären] wir in einer besseren Verhandlungsposition.|با مهلت طولانی‌تر در موضع مذاکرهٔ بهتری بودیم.|wärest|wäre|Dann könnten wir Angebote mehrerer Firmen vergleichen.|آن‌وقت می‌توانستیم پیشنهاد چند شرکت را مقایسه کنیم.
        der Verhandlungsspielraum|دامنهٔ اختیار در مذاکره|Wenn der Preis gleich bliebe, [hätten] wir beim Termin noch Verhandlungsspielraum.|اگر قیمت ثابت می‌ماند، دربارهٔ زمان هنوز جای مذاکره داشتیم.|hättet|gehabt|Ein Termin in der zweiten Woche wäre für uns möglich.|موعدی در هفتهٔ دوم برایمان ممکن بود.
        ein Zugeständnis machen|امتیاز دادن|Ich würde ein Zugeständnis [machen], wenn Sie dafür die Lieferzeit garantierten.|اگر در مقابل زمان تحویل را تضمین می‌کردید، امتیازی می‌دادم.|gemacht|zu machen|Die Garantie können wir schriftlich festhalten.|می‌توانیم تضمین را کتبی ثبت کنیم.
        die Preisobergrenze|حداکثر قیمت|Hätten wir die Preisobergrenze früher genannt, [hätten] beide Teams weniger Zeit verloren.|اگر زودتر سقف قیمت را گفته بودیم، هر دو گروه وقت کمتری از دست می‌دادند.|hättet|wären|Beim nächsten Gespräch legen wir die Grenze gleich zu Beginn fest.|در گفت‌وگوی بعدی همان اول سقف را مشخص می‌کنیم.
        die Vorleistung|پرداخت یا کار پیش از تعهد طرف مقابل|Ohne schriftliche Zusage [wären] wir mit der Vorleistung ein unnötiges Risiko eingegangen.|بدون تعهد کتبی با انجام کار پیشاپیش خطر بی‌موردی می‌کردیم.|hätten|wäret|Die Zusage liegt inzwischen als unterschriebener Brief vor.|تعهد اکنون به‌صورت نامهٔ امضا‌شده موجود است.
        den Auftrag aufteilen|سفارش را تقسیم کردن|Ich [würde] den Auftrag aufteilen, wenn eine einzelne Lieferung zu teuer wäre.|اگر تحویل یک‌جا زیادی گران بود، سفارش را تقسیم می‌کردم.|würdest|würdet|Dann müssten wir allerdings zwei Termine koordinieren.|اما آن‌وقت باید دو موعد را هماهنگ می‌کردیم.
        die Vertragslaufzeit|مدت اعتبار قرارداد|Bei kürzerer Vertragslaufzeit [müssten] wir früher über eine Verlängerung entscheiden.|اگر مدت قرارداد کوتاه‌تر بود، باید زودتر دربارهٔ تمدید تصمیم می‌گرفتیم.|müsstet|müsste|Wir könnten die Prüfung gleich für November einplanen.|می‌توانستیم همان حالا بررسی را برای نوامبر برنامه‌ریزی کنیم.
        unter Vorbehalt|مشروط به تأیید|An Ihrer Stelle [würde] ich dem Vorschlag nur unter Vorbehalt zustimmen.|جای شما بودم، فقط مشروط با پیشنهاد موافقت می‌کردم.|würdest|würden|Die Finanzabteilung hat noch keine Freigabe erteilt.|بخش مالی هنوز مجوز نداده است.
        die Nachverhandlung|مذاکرهٔ دوباره|Ohne die geänderten Stückzahlen [wäre] eine Nachverhandlung nicht nötig geworden.|اگر تعداد اقلام عوض نشده بود، مذاکرهٔ دوباره لازم نمی‌شد.|hätte|wären|Wir schicken Ihnen daher eine neue Kalkulation.|ازاین‌رو محاسبهٔ تازه‌ای برایتان می‌فرستیم.
        der Gegenentwurf|پیشنهاد متقابل مکتوب|Der Gegenentwurf [wäre] eher akzeptiert worden, wenn er die Folgekosten genannt hätte.|اگر پیشنهاد متقابل هزینه‌های بعدی را ذکر کرده بود، احتمال پذیرشش بیشتر می‌شد.|hätte|wären|Im nächsten Entwurf ergänzen wir eine Kostentabelle.|در پیش‌نویس بعدی جدول هزینه را اضافه می‌کنیم.
        die Zahlungsfrist|مهلت پرداخت|Sie [könnten] die Zahlungsfrist verlängern, ohne den Gesamtpreis zu ändern.|می‌توانید مهلت پرداخت را بدون تغییر قیمت کل طولانی‌تر کنید.|könntest|könntet|Wir prüfen, ob dreißig Tage für beide Seiten ausreichen.|بررسی می‌کنیم آیا سی روز برای هر دو طرف کافی است.
        eine Einigung erzielen|به توافق رسیدن|Wenn beide Teams gestern anwesend gewesen wären, [hätten] sie eine Einigung erzielen können.|اگر دیروز هر دو گروه حاضر بودند، می‌توانستند به توافق برسند.|wären|hättet|Heute halten wir wenigstens die offenen Punkte fest.|امروز دست‌کم موارد باز را ثبت می‌کنیم.
    """,
    level = "B2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14305L),
    StudyResource(StudyResourceType.Reading, 12305L),
    StudyResource(StudyResourceType.Listening, 13304L),
))
