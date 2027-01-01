package com.kazemieh.vajehban.feature.library.ui

internal val b2MeetingGrammar = listOf(
    GrammarTopicUi(14301, "B2", "موضوع جمله در جایگاه اول (Vorfeld)",
        "جایگاه اول جملهٔ خبری می‌تواند به فاعل، مفعول یا قید اختصاص یابد. هرکدام از این گروه‌ها یک جایگاه می‌گیرند. فعل صرف‌شده در جایگاه دوم می‌ماند. انتخاب گروه اول مشخص می‌کند جمله به کدام بخش از بحث قبلی وصل می‌شود.",
        listOf(
            "Den Vorschlag prüfen wir morgen." to "پیشنهاد را فردا بررسی می‌کنیم.",
            "Über die Kosten sprechen wir zuerst." to "اول دربارهٔ هزینه‌ها صحبت می‌کنیم.",
            "Bis Freitag reichen beide Teams ihre Pläne ein." to "هر دو گروه تا جمعه برنامه‌هایشان را تحویل می‌دهند.",
            "Am Ende der Sitzung fasst die Leiterin die Beschlüsse zusammen." to "در پایان جلسه مدیر تصمیم‌ها را جمع‌بندی می‌کند.",
        ), "sentenceBuild"),
    GrammarTopicUi(14302, "B2", "ترتیب قیدها در میانه (Mittelfeld)",
        "در ترتیب خنثی، قید زمان معمولاً پیش از علت، شیوه و مکان می‌آید. این یک گرایش است. قید برجسته می‌تواند جابه‌جا شود. ضمیرها و اطلاعاتی که مخاطب می‌شناسد نیز در ترتیب اثر دارند.",
        listOf(
            "Wir arbeiten morgen wegen des Umbaus im Nebenraum." to "فردا به‌خاطر بازسازی در اتاق کناری کار می‌کنیم.",
            "Die Leiterin erläuterte uns gestern den Beschluss." to "مدیر دیروز مصوبه را برایمان توضیح داد.",
            "Die Unterlagen haben wir heute ausnahmsweise per Post verschickt." to "اسناد را امروز به‌طور استثنایی با پست فرستادیم.",
            "Wir besprechen den Entwurf morgen gemeinsam im Büro." to "فردا پیش‌نویس را با هم در دفتر بررسی می‌کنیم.",
        ), "sentenceBuild"),
    GrammarTopicUi(14303, "B2", "برجسته کردن ترجیح و تضاد (Kontrast)",
        "برای مقایسه می‌توان موضوع را اول آورد و عامل تمایز را در ادامه روشن کرد. با zwar … aber ابتدا نکته‌ای را بپذیر و سپس محدودیت را بیان کن. پس از aber، ترتیب معمول جملهٔ مستقل به کار می‌رود.",
        listOf(
            "Den Termin können wir halten, die Kosten müssen wir noch klären." to "می‌توانیم به موعد برسیم، ولی هنوز باید هزینه‌ها را روشن کنیم.",
            "Der Entwurf ist zwar günstiger, aber er braucht mehr Personal." to "پیش‌نویس ارزان‌تر است، اما نیروی انسانی بیشتری می‌خواهد.",
            "Am Dienstag können alle kommen, am Mittwoch fehlt die Leiterin." to "سه‌شنبه همه می‌توانند بیایند، چهارشنبه مدیر حضور ندارد.",
            "Heute sammeln wir Einwände. Über den Beschluss stimmen wir morgen ab." to "امروز ایرادها را جمع می‌کنیم. فردا دربارهٔ مصوبه رأی می‌دهیم.",
        ), "sentenceBuild"),
)

internal val b2MeetingReadings = listOf(
    ReadingStoryUi(12301L, "B2", "Protokoll der Teamsitzung", "صورت‌جلسهٔ گروه", listOf(
        "Die Projektgruppe traf sich am Dienstag, um den Entwurf für das neue Schulungsprogramm zu besprechen." to "گروه پروژه سه‌شنبه جلسه گذاشت تا پیش‌نویس برنامهٔ آموزشی جدید را بررسی کند.",
        "Den Zeitplan nahm die Gruppe an. Über die Kosten stimmte sie noch nicht ab, da eine Schätzung für die Technik fehlte." to "گروه زمان‌بندی را پذیرفت. چون برآورد هزینهٔ فنی موجود نبود، هنوز دربارهٔ هزینه‌ها رأی نداد.",
        "Die Verwaltung soll bis Donnerstag zwei Angebote einholen und sie in den gemeinsamen Ordner legen." to "اداره باید تا پنجشنبه دو پیشنهاد قیمت بگیرد و آن‌ها را در پوشهٔ مشترک بگذارد.",
        "Die Projektleitung prüft die Angebote am Freitag. Falls beide zu teuer sind, wird eine kürzere Schulung vorbereitet." to "مدیریت پروژه جمعه پیشنهادها را بررسی می‌کند. اگر هر دو بیش از حد گران باشند، آموزش کوتاه‌تری آماده می‌شود.",
        "Einwände zum Protokoll nimmt die Assistentin bis Mittwochmittag entgegen. Der endgültige Beschluss folgt in der nächsten Sitzung." to "دستیار تا ظهر چهارشنبه ایرادهای صورت‌جلسه را می‌پذیرد. تصمیم قطعی در جلسهٔ بعد گرفته می‌شود.",
    )),
)

internal val b2MeetingListening = listOf(
    AudioSongOrPodcastUi(13301L, "گفت‌وگو", "B2", "Der Kostenpunkt bleibt offen", "واژه‌بان · TTS", listOf(
        "Können wir den Entwurf heute freigeben?" to "می‌توانیم امروز پیش‌نویس را تأیید کنیم؟",
        "Den Zeitplan schon. Bei den Kosten fehlt uns noch eine verlässliche Schätzung." to "زمان‌بندی را بله. دربارهٔ هزینه‌ها هنوز برآورد قابل اتکایی نداریم.",
        "Wer kümmert sich darum, und bis wann?" to "چه کسی پیگیری می‌کند و تا چه زمانی؟",
        "Die Verwaltung holt bis Donnerstag zwei Angebote ein." to "اداره تا پنجشنبه دو پیشنهاد قیمت می‌گیرد.",
    ), lyricsBlankWord = "Schätzung", titleFa = "هزینه هنوز قطعی نیست"),
    AudioSongOrPodcastUi(13302L, "گفت‌وگو", "B2", "Änderung am Protokoll", "واژه‌بان · TTS", listOf(
        "Im Protokoll steht, die Schulung sei schon beschlossen." to "در صورت‌جلسه آمده که آموزش تصویب شده است.",
        "Das stimmt so nicht. Beschlossen wurde bisher nur der Termin." to "این تعبیر دقیق نیست. تا حالا فقط زمان تصویب شده است.",
        "Soll ich daraus einen offenen Punkt machen?" to "آن را به‌عنوان مورد باز ثبت کنم؟",
        "Ja, und ergänze bitte, wer den nächsten Entwurf vorbereitet." to "بله، لطفاً اضافه کن چه کسی پیش‌نویس بعدی را آماده می‌کند.",
    ), lyricsBlankWord = "Termin", titleFa = "اصلاح صورت‌جلسه"),
)
