package com.kazemieh.vajehban.feature.library.ui

internal val b1BiographyGrammar = listOf(
    GrammarTopicUi(14201, "B1", "گذشتهٔ روایی (Präteritum)",
        "در زندگی‌نامه یا گزارش نوشتاری می‌توان رویدادها را با Präteritum روایت کرد. شکل باقاعده مثل arbeitete به ریشه پسوند می‌گیرد. شکل بی‌قاعده مثل schrieb و zog را همراه مصدر یاد بگیر. در گفت‌وگوی روزمره Perfekt هم رایج است.",
        listOf(
            "Nach der Schule arbeitete sie in einer Werkstatt." to "بعد از مدرسه در کارگاهی کار می‌کرد.",
            "Er schrieb seine erste Bewerbung mit siebzehn." to "اولین درخواست استخدامش را در هفده‌سالگی نوشت.",
            "Meine Eltern zogen 2012 nach Bonn." to "پدر و مادرم سال ۲۰۱۲ به بن نقل مکان کردند.",
            "Ich kannte damals noch niemanden in der Stadt." to "آن زمان هنوز کسی را در شهر نمی‌شناختم.",
        ), "cloze"),
    GrammarTopicUi(14202, "B1", "یک بار یا بارها در گذشته (als / wenn)",
        "برای یک موقعیت مشخص در گذشته als و برای رخداد تکراری wenn به کار ببر. در هر دو، فعل صرف‌شده در پایان جملهٔ وابسته قرار می‌گیرد. وقتی جملهٔ وابسته اول است، فعل جملهٔ اصلی بلافاصله بعد از ویرگول می‌آید.",
        listOf(
            "Als ich mein erstes Zeugnis bekam, war ich stolz." to "وقتی اولین کارنامه‌ام را گرفتم، افتخار کردم.",
            "Wenn wir früher Besuch hatten, deckte ich den Tisch." to "قدیم هر وقت مهمان داشتیم، میز را می‌چیدم.",
            "Ich wohnte in Bremen, als ich die Ausbildung begann." to "وقتی آموزش حرفه‌ای را آغاز کردم، در برمن زندگی می‌کردم.",
            "Wenn ich einen Fehler machte, erklärte mir die Meisterin den nächsten Schritt." to "هر بار اشتباه می‌کردم، استادکار گام بعدی را توضیح می‌داد.",
        ), "sentenceBuild"),
    GrammarTopicUi(14203, "B1", "ترتیب رویدادها (zuerst / danach / schließlich)",
        "در یک روایت برای آغاز از zuerst، برای گام بعدی از danach و برای نتیجه از schließlich استفاده کن. در جملهٔ خبری، اگر قید در جایگاه اول باشد، فعل صرف‌شده در جایگاه دوم و فاعل بعد از آن می‌آید.",
        listOf(
            "Zuerst suchte ich nach einem Praktikum." to "اول دنبال دورهٔ کارآموزی گشتم.",
            "Danach überarbeitete ich meinen Lebenslauf." to "پس از آن رزومه‌ام را بازنویسی کردم.",
            "Schließlich erhielt ich eine Einladung." to "سرانجام دعوت‌نامه‌ای دریافت کردم.",
            "Was geschah danach?" to "بعد از آن چه اتفاقی افتاد؟",
        ), "sentenceBuild"),
)

internal val b1BiographyReadings = listOf(
    ReadingStoryUi(12201L, "B1", "Ein neuer Anfang in Bremen", "شروع تازه در برمن", listOf(
        "Als Farid sechzehn war, half er nach der Schule oft in der Werkstatt seines Onkels." to "وقتی فرید شانزده‌ساله بود، اغلب بعد از مدرسه در کارگاه عمویش کمک می‌کرد.",
        "Nach dem Schulabschluss zog er nach Bremen und begann eine Ausbildung. Anfangs fiel es ihm schwer, vor Kunden zu sprechen." to "بعد از پایان مدرسه به برمن رفت و آموزش حرفه‌ای را شروع کرد. اوایل صحبت کردن جلوی مشتری‌ها برایش سخت بود.",
        "Wenn ein Auftrag unklar war, schrieb er zuerst seine Fragen auf. Danach besprach er sie mit seiner Ausbilderin." to "هر وقت سفارشی روشن نبود، ابتدا پرسش‌هایش را می‌نوشت و سپس آن‌ها را با مربی‌اش در میان می‌گذاشت.",
        "Drei Jahre später leitete er selbst eine kleine Werkstatt. Er nahm sich Zeit für neue Auszubildende." to "سه سال بعد خودش کارگاهی کوچک را اداره می‌کرد. برای کارآموزهای تازه وقت می‌گذاشت.",
        "Heute erzählt er diese Geschichte, wenn ihn jemand nach seinem Beruf fragt." to "امروز هر وقت کسی دربارهٔ شغلش می‌پرسد، این داستان را تعریف می‌کند.",
    )),
)

internal val b1BiographyListening = listOf(
    AudioSongOrPodcastUi(13201L, "گفت‌وگو", "B1", "Der erste Arbeitstag", "واژه‌بان · TTS", listOf(
        "Weißt du noch, wie dein erster Arbeitstag war?" to "یادت هست اولین روز کاری‌ات چطور بود؟",
        "Ja. Ich kam zu früh und wartete vor dem Eingang." to "بله. زود رسیدم و جلوی ورودی منتظر ماندم.",
        "Wer hat dich dann hereingelassen?" to "بعد چه کسی تو را به داخل راه داد؟",
        "Meine Ausbilderin. Sie zeigte mir gleich die Werkstatt." to "مربی‌ام. همان اول کارگاه را به من نشان داد.",
    ), lyricsBlankWord = "Werkstatt", titleFa = "اولین روز کاری"),
    AudioSongOrPodcastUi(13202L, "گفت‌وگو", "B1", "Zurück in die Schule", "واژه‌بان · TTS", listOf(
        "Warum hast du nach der Ausbildung noch einen Kurs besucht?" to "چرا بعد از آموزش حرفه‌ای باز هم به کلاس رفتی؟",
        "Ich wollte lernen, wie man ein Team leitet." to "می‌خواستم یاد بگیرم چطور یک گروه را اداره کنم.",
        "War es schwer, Arbeit und Kurs zu verbinden?" to "هماهنگ کردن کار و کلاس سخت بود؟",
        "Am Anfang schon. Später plante ich feste Lernzeiten ein." to "اوایل بله. بعداً زمان‌های ثابتی برای درس خواندن تعیین کردم.",
    ), lyricsBlankWord = "Lernzeiten", titleFa = "بازگشت به کلاس"),
)
