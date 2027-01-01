package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun irony() = workshop(
    number = 501,
    title = "طنز و کنایه",
    grammar = "برداشت کنایی را از بافت، تضاد گفته و رویداد و لحن استنباط کن. یک واژه یا نشانه به‌تنهایی دلیل کافی نیست. اگر بافت ناقص است دو برداشت محتمل را با شاهد توضیح بده.",
    goal = "یکی از گفته‌ها را ابتدا لفظی و سپس کنایی بخوان و برای هر برداشت یک شاهد بیاور.",
    content = """
        die Anspielung|اشارهٔ ضمنی|Als der Drucker erneut streikte, meinte Jana: „Das ist ja [zuverlässig].“|وقتی چاپگر دوباره از کار افتاد، یانا گفت «واقعاً قابل اعتماد است!»|schweigsam|pünktlich|Ihre Bemerkung kritisierte die wiederholte Störung.|حرفش انتقادی به خرابی مکرر بود.
        die Untertreibung|کم‌گویی عمدی|Nach drei Stunden im Stau sagte er: „Es hat ein [bisschen] länger gedauert.“|پس از سه ساعت ترافیک گفت «کمی بیشتر طول کشید».|neulich|geradeaus|Er stellte die Verspätung absichtlich kleiner dar.|او عمداً تأخیر را کمتر از واقع نشان داد.
        die Pointe|نکتهٔ غافلگیرکنندهٔ طنز|Die Geschichte schien vom Hund zu handeln. Erst der letzte Satz [enthüllte], dass der Erzähler den Nachbarn beschrieb.|به نظر می‌آمد داستان دربارهٔ سگ است. فقط جملهٔ آخر فاش کرد که راوی همسایه را توصیف می‌کرد.|verneinte|verschob|Der Schluss zwang das Publikum, den Anfang neu zu deuten.|پایان، مخاطب را واداشت آغاز را دوباره تفسیر کند.
        der Spott|طعنهٔ تمسخرآمیز|Nachdem die App wieder abgestürzt war, rief er: „[Großartig], genau das hat noch gefehlt.“|پس از بسته شدن دوبارهٔ برنامه گفت «عالی شد، فقط همین کم بود.»|Vorläufig|Angeblich|Er machte sich über die zusätzliche Schwierigkeit lustig.|او مشکل تازه را به طعنه دست می‌انداخت.
        die Doppeldeutigkeit|دوپهلو بودن|„Ich sah den Mann mit dem Fernglas“ kann bedeuten, dass ich das Fernglas [benutzte].|«مرد را با دوربین دوچشمی دیدم» می‌تواند یعنی من دوربین را به کار بردم.|verkaufte|vergaß|In der anderen Lesart trug der Mann das Fernglas.|در برداشت دیگر، مرد دوربین را همراه داشت.
        der Seitenhieb|کنایهٔ انتقادی غیرمستقیم|„Pünktlichkeit scheint hier ein [dehnbarer] Begriff zu sein“, sagte er, ohne jemanden anzusehen.|بی‌آنکه به کسی نگاه کند گفت «وقت‌شناسی اینجا انگار مفهوم کشداری است.»|messbarer|eindeutiger|Die Kritik galt den Verspätungen, auch wenn er keine Namen nannte.|انتقادش از تأخیرها بود، هرچند نامی نبرد.
        der Tonfall|لحن|Ihr „Das hast du fein gemacht“ klang nach dem Missgeschick betont [übertrieben].|پس از خرابکاری، «چه خوب انجامش دادی» را با لحنی آشکارا اغراق‌آمیز گفت.|unhörbar|zufällig|Lob und Kritik ließen sich hier nur mit dem Kontext unterscheiden.|اینجا تشخیص تحسین از انتقاد فقط با توجه به بافت ممکن بود.
        die Überzeichnung|اغراق در توصیف|„Für dieses Formular braucht man drei [Doktortitel]“, witzelte sie nach dem dritten Fehlversuch.|بعد از سومین تلاش ناموفق به شوخی گفت «برای این فرم سه مدرک دکتری لازم است.»|Straßennamen|Trinkgläser|Die Übertreibung machte sich über die komplizierte Anmeldung lustig.|اغراق او پیچیدگی ثبت‌نام را به شوخی نقد می‌کرد.
        der Wink|اشارهٔ غیرمستقیم|„Hier zieht es ganz schön“, sagte sie. Dabei blickte sie zum [offenen] Fenster.|گفت «اینجا حسابی باد می‌آید» و هم‌زمان به پنجرهٔ باز نگاه کرد.|bemalten|geputzten|Die Bemerkung konnte als Bitte verstanden werden, das Fenster zu schließen.|می‌شد حرفش را خواهشی برای بستن پنجره فهمید.
        die Lesart|برداشت تفسیری|Ohne den letzten Absatz bleibt unklar, ob das Lob aufrichtig oder [ironisch] gemeint ist.|بدون بند آخر معلوم نیست تحسین از ته دل است یا کنایه‌آمیز.|schriftlich|einsprachig|Der Schluss liefert den Kontext, der eine Lesart stützt.|بخش پایانی بافت لازم برای تقویت یکی از برداشت‌ها را می‌دهد.
        der Widerspruch|تناقض|Der Redner versprach Ruhe und schaltete im selben Moment das [Megafon] ein.|گوینده وعدهٔ آرامش داد و همان لحظه بلندگوی دستی را روشن کرد.|Fenster|Notizbuch|Die Komik entsteht aus dem Gegensatz zwischen Ansage und Handlung.|طنز از تضاد گفته و عمل پدید می‌آید.
        die Distanz|فاصله‌گذاری|Die Autorin setzte das Wort „Service“ in [Anführungszeichen], nachdem sie die endlose Warteschleife beschrieben hatte.|نویسنده بعد از شرح انتظار بی‌پایان تلفنی، واژهٔ «خدمات» را در گیومه گذاشت.|Zeilenumbrüche|Absätze|Die Zeichensetzung signalisiert Zweifel daran, dass die Bezeichnung passt.|نشانه‌گذاری نشان می‌دهد نویسنده در مناسب بودن این عنوان تردید دارد.
    """,
    level = "C2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14501L),
    StudyResource(StudyResourceType.Reading, 12501L),
    StudyResource(StudyResourceType.Listening, 13501L),
))
