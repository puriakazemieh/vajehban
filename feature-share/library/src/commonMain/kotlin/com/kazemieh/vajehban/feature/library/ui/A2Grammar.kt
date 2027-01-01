package com.kazemieh.vajehban.feature.library.ui

internal val a2AdditionalGrammar = listOf(
    GrammarTopicUi(
        14115L, "A2", "نقل خبر و نظر با dass",
        "بعد از فعل‌هایی مانند sagen و denken می‌توان محتوای گفته یا نظر را با dass آورد. در این بند، فعل صرف‌شده در پایان قرار می‌گیرد.",
        listOf(
            "Mila sagt, dass ihr Zug später kommt." to "میلا می‌گوید قطارش دیرتر می‌آید.",
            "Ich glaube, dass das Fenster offen ist." to "فکر می‌کنم پنجره باز است.",
            "Wir wissen, dass ihr früh losfahren müsst." to "می‌دانیم باید زود راه بیفتید.",
            "Er schreibt, dass er das Buch schon gekauft hat." to "او می‌نویسد کتاب را قبلاً خریده است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14116L, "A2", "شرط و زمان تکرارشونده با wenn",
        "wenn می‌تواند شرط یا زمان تکرارشونده را بیان کند. فعل صرف‌شدهٔ بند wenn به پایان می‌رود. اگر این بند اول بیاید، جملهٔ اصلی بعد از ویرگول با فعل صرف‌شده شروع می‌شود.",
        listOf(
            "Wenn es regnet, nehme ich den Bus." to "اگر باران ببارد، با اتوبوس می‌روم.",
            "Ich nehme den Bus, wenn es regnet." to "اگر باران ببارد، با اتوبوس می‌روم.",
            "Wenn ich frei habe, koche ich gern." to "هر وقت وقت آزاد دارم، دوست دارم آشپزی کنم.",
            "Wenn du später kommst, warte ich dort." to "اگر دیرتر بیایی، آنجا منتظرت می‌مانم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14117L, "A2", "بیان اندازه و مقدار",
        "پس از عدد، واحد مناسب را انتخاب کن. ماده‌ای مانند Milch یا Mehl می‌تواند مستقیم بعد از واحد مقدار بیاید. از ظرف یا واحدی استفاده کن که با موقعیت سازگار باشد.",
        listOf(
            "Für die Suppe brauchen wir einen Liter Wasser." to "برای سوپ یک لیتر آب لازم داریم.",
            "Nimm bitte zwei Scheiben Brot." to "لطفاً دو برش نان بردار.",
            "Die Waage zeigt fünfzig Gramm Zucker." to "ترازو پنجاه گرم شکر را نشان می‌دهد.",
            "Kann ich noch ein Glas Saft bekommen?" to "می‌توانم یک لیوان آب‌میوهٔ دیگر بگیرم؟",
        ), "numbers",
    ),
    GrammarTopicUi(
        14118L, "A2", "ترتیب کارها با zuerst، danach و zum Schluss",
        "برای توضیح ترتیب مراحل، با zuerst شروع کن، مرحلهٔ بعد را با danach و مرحلهٔ آخر را با zum Schluss بگو. اگر این عبارت‌ها اول جمله باشند، فعل صرف‌شده بلافاصله بعد از آن‌ها می‌آید.",
        listOf(
            "Zuerst lesen wir das Formular." to "اول فرم را می‌خوانیم.",
            "Danach tragen wir die Adresse ein." to "بعد نشانی را وارد می‌کنیم.",
            "Dann prüfen wir den Namen." to "سپس نام را بررسی می‌کنیم.",
            "Zum Schluss geben wir das Formular ab." to "در پایان فرم را تحویل می‌دهیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14119L, "A2", "درخواست مؤدبانه با könnte و würde",
        "برای درخواست مؤدبانه از صورت صرف‌شدهٔ könnte یا würde استفاده کن. در پرسش بله یا خیر، آن را پیش از فاعل و مصدر را در پایان بگذار.",
        listOf(
            "Könnte ich einen anderen Platz bekommen?" to "ممکن است جای دیگری بگیرم؟",
            "Könnten Sie bitte lauter sprechen?" to "ممکن است لطفاً بلندتر صحبت کنید؟",
            "Würdest du mir die Mappe reichen?" to "می‌شود پوشه را به من بدهی؟",
            "Ich würde lieber morgen kommen." to "ترجیح می‌دهم فردا بیایم.",
        ), "modalVerb",
    ),
    GrammarTopicUi(
        14120L, "A2", "پایان صفت پیش از اسم",
        "وقتی صفت پیش از اسم می‌آید، پایان آن را با جنس، شمار، حالت و حرف تعریف هماهنگ کن. صورت صفت بعد از یک گروه اسمی معین و نکره همیشه یکسان نیست.",
        listOf(
            "Der kleine Hund schläft." to "سگ کوچک خواب است.",
            "Ein kleiner Hund schläft vor dem Haus." to "یک سگ کوچک جلوی خانه خواب است.",
            "Sie kauft einen warmen Mantel." to "او یک پالتوی گرم می‌خرد.",
            "Wir sprechen mit einer neuen Kollegin." to "با یک همکار تازه صحبت می‌کنیم.",
        ), "cases",
    ),
    GrammarTopicUi(
        14121L, "A2", "فعل‌های پرکاربرد با حرف اضافهٔ ثابت",
        "حرف اضافه را همراه فعل و معنی‌اش یاد بگیر. مثل warten auf برای انتظار و sich bedanken für برای تشکر بابت چیزی. حالت اسم یا ضمیر پس از حرف اضافه هم بخشی از ساخت فعل است.",
        listOf(
            "Ich warte auf eine Antwort." to "منتظر پاسخ هستم.",
            "Er denkt an seinen Urlaub." to "به تعطیلاتش فکر می‌کند.",
            "Wir bedanken uns bei der Nachbarin für ihre Hilfe." to "از همسایه بابت کمکش تشکر می‌کنیم.",
            "Mina interessiert sich für Fotografie." to "مینا به عکاسی علاقه دارد.",
        ), "prep",
    ),
    GrammarTopicUi(
        14122L, "A2", "شروع و پایان زمان با ab و bis",
        "ab شروع اعتبار یا فعالیت را نشان می‌دهد. bis پایان بازه یا مهلت است. برای نوشتن هر دو سرِ بازه از von … bis استفاده کن.",
        listOf(
            "Ab Dienstag gelten neue Öffnungszeiten." to "از سه‌شنبه ساعت کاری تازه اجرا می‌شود.",
            "Bitte antworten Sie bis Freitag." to "لطفاً تا جمعه پاسخ بدهید.",
            "Der Laden ist von neun bis achtzehn Uhr geöffnet." to "فروشگاه از ساعت نه تا هجده باز است.",
            "Bis Ende des Monats bleibt der Preis gleich." to "قیمت تا آخر ماه ثابت می‌ماند.",
        ), "prep",
    ),
)
