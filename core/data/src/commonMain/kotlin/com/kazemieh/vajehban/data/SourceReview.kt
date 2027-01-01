package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun sourceReview() = workshop(
    number = 401,
    title = "مرور منابع",
    grammar = "برای نسبت دادن گفته به گوینده می‌توان از Konjunktiv I استفاده کرد. صورت شاخص sein برابر sei است. اگر شکل با اخباری یکسان باشد، Konjunktiv II می‌تواند تمایز را روشن کند. نسبت دادن گفته به منبع، صحت آن را ثابت نمی‌کند.",
    goal = "در خلاصهٔ دو منبع، نام گوینده، ادعای اصلی و درجهٔ اطمینان را حفظ کن.",
    content = """
        die Quellenlage|وضعیت منابع موجود|Die Redaktion erklärt, die Quellenlage [sei] noch unübersichtlich.|تحریریه می‌گوید وضعیت منابع هنوز روشن نیست.|seien|seiest|Zwei Dokumente stammen zudem aus unterschiedlichen Zeiträumen.|افزون بر این، دو سند به دوره‌های زمانی متفاوت تعلق دارند.
        die Stellungnahme|موضع‌گیری رسمی|In ihrer Stellungnahme schreibt die Behörde, sie [habe] den Bericht geprüft.|نهاد در موضع‌گیری‌اش می‌نویسد که گزارش را بررسی کرده است.|hättest|haben|Eine Entscheidung über weitere Schritte steht noch aus.|تصمیم دربارهٔ گام‌های بعدی هنوز گرفته نشده است.
        der Befund|یافتهٔ بررسی|Der Autor betont, der Befund [lasse] sich nicht auf alle Standorte übertragen.|نویسنده تأکید می‌کند که نمی‌توان یافته را به همهٔ محل‌ها تعمیم داد.|lasst|lassen|Die Stichprobe deckt lediglich zwei Einrichtungen ab.|نمونه تنها دو مؤسسه را پوشش می‌دهد.
        die Einschränkung|قید محدودکننده|Die Forschenden weisen darauf hin, die wichtigste Einschränkung [betreffe] den kurzen Zeitraum.|پژوهشگران اشاره می‌کنند که مهم‌ترین محدودیت به کوتاه بودن دوره مربوط است.|betreffen|betreffst|Über langfristige Folgen sagen die Daten wenig aus.|داده‌ها دربارهٔ پیامدهای بلندمدت چیز زیادی نمی‌گویند.
        die Gegenposition|موضع مقابل|Nach Ansicht der Initiative [müsse] zunächst die Gegenposition berücksichtigt werden.|به نظر گروه، ابتدا باید دیدگاه مقابل در نظر گرفته شود.|müssen|musst|Sie fordert deshalb eine öffentliche Anhörung.|به همین دلیل خواستار جلسهٔ استماع عمومی است.
        die Einordnung|قرار دادن در بافت|Der Kommentar hält fest, die Einordnung [erfordere] einen Blick auf die Vorgeschichte.|یادداشت تحلیلی تصریح می‌کند که تفسیر موضوع مستلزم توجه به پیشینه است.|erfordern|erforderst|Ohne diesen Hintergrund könnte das Zitat missverständlich sein.|بدون این پیش‌زمینه ممکن است نقل‌قول بد فهمیده شود.
        die Hochrechnung|برآورد بر پایهٔ تعمیم|Die Verfasserin warnt, die Hochrechnung [sei] mit erheblicher Unsicherheit verbunden.|نویسنده هشدار می‌دهد که برآورد با عدم قطعیت زیادی همراه است.|seien|seiest|Sie nennt daher eine Spanne statt einer einzelnen Zahl.|بنابراین به جای یک عدد، بازه‌ای ارائه می‌دهد.
        der Vorbehalt|قید احتیاط|Der Sprecher erläutert, der Vorbehalt [gelte] nur für den vorgeschlagenen Termin.|سخنگو توضیح می‌دهد که ملاحظه فقط دربارهٔ زمان پیشنهادی است.|gelten|geltet|Den übrigen Vorschlag unterstützt seine Gruppe weiterhin.|گروه او همچنان از بقیهٔ پیشنهاد حمایت می‌کند.
        die Übereinstimmung|هم‌خوانی|Die Auswertung kommt zu dem Schluss, es [gebe] zwischen den Quellen nur eine teilweise Übereinstimmung.|تحلیل به این نتیجه می‌رسد که میان منابع فقط هم‌خوانی نسبی وجود دارد.|geben|gebt|Beim Umfang der Maßnahme widersprechen sie sich.|دربارهٔ دامنهٔ اقدام با یکدیگر تناقض دارند.
        die Abweichung|اختلاف با مبنا|Der Bericht erklärt, die Abweichung [beruhe] auf geänderten Messbedingungen.|گزارش توضیح می‌دهد که اختلاف ناشی از تغییر شرایط اندازه‌گیری است.|beruhen|beruhst|Die Messwerte lassen sich daher nur eingeschränkt vergleichen.|از این‌رو مقایسهٔ نتایج فقط تا حد محدودی ممکن است.
        die Überprüfung|راستی‌آزمایی|Die Redaktion meldet, die unabhängige Überprüfung [werde] im Mai abgeschlossen.|تحریریه اعلام می‌کند که بررسی مستقل در ماه مه به پایان می‌رسد.|werden|werdest|Bis dahin bleibt die ursprüngliche Meldung vorläufig.|تا آن زمان خبر اولیه موقت می‌ماند.
        die Schlussfolgerung|نتیجه‌گیری|Der Gutachter hält die Schlussfolgerung für plausibel, sie [sei] jedoch noch nicht hinreichend belegt.|کارشناس نتیجه‌گیری را موجه می‌داند، اما می‌گوید هنوز شواهد کافی ندارد.|seien|seiest|Er empfiehlt, die Annahmen ausdrücklich zu kennzeichnen.|او توصیه می‌کند فرض‌ها صریحاً مشخص شوند.
    """,
    level = "C1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14401L),
    StudyResource(StudyResourceType.Reading, 12401L),
    StudyResource(StudyResourceType.Listening, 13401L),
))
