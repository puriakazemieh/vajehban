package com.kazemieh.vajehban.feature.library.ui
internal val a2WeekendGrammar = listOf(
    GrammarTopicUi(
        14101, "A2", "تجربهٔ گذشته با هابن (Perfekt mit haben)",
        "وقتی از کار انجام‌شده‌ای مثل دیدن یک نمایشگاه حرف می‌زنی، haben را صرف کن و صورت گذشتهٔ فعل اصلی را به پایان ببر. برای er شکل hat و برای wir شکل haben را به کار ببر. معنی جمله را با جای فعل کمکی اشتباه نگیر.",
        listOf(
            "Wir haben am Samstag ein Museum besucht." to "شنبه از یک موزه دیدن کردیم.",
            "Lea hat den Schirm nicht vergessen." to "لئا چتر را فراموش نکرد.",
            "Hast du den Eintritt bezahlt?" to "هزینهٔ ورود را پرداخت کردی؟",
            "Zu Hause habe ich die Fotos angeschaut." to "در خانه عکس‌ها را تماشا کردم.",
        ),
        "pastAux",
    ),
    GrammarTopicUi(
        14102, "A2", "جابه‌جایی در گذشته (Perfekt mit sein)",
        "برای حرکت به مقصد، فعل‌هایی مثل fahren بدون مفعول مستقیم، gehen و kommen معمولاً با sein می‌آیند. در روایت از ich bin یا wir sind استفاده کن. bleiben با وجود دلالت بر ماندن نیز sein می‌گیرد.",
        listOf(
            "Wir sind zum See gefahren." to "به کنار دریاچه رفتیم.",
            "Ich bin nicht mit dem Rad gekommen." to "با دوچرخه نیامدم.",
            "Seid ihr bis zum Ufer gelaufen?" to "تا ساحل پیاده رفتید؟",
            "Wegen des Regens sind wir im Café geblieben." to "به خاطر باران در کافه ماندیم.",
        ),
        "pastAux",
    ),
    GrammarTopicUi(
        14103, "A2", "ساخت صورت گذشتهٔ فعل (Partizip II)",
        "فعل باقاعده مثل kaufen معمولاً gekauft می‌شود. با فعل جداشدنی مثل mitbringen، ge میان پیشوند و ریشه می‌آید. فعل‌های دارای پیشوند جدانشدنی مثل besuchen صورت besucht دارند. شکل بی‌قاعده را با نمونه یاد بگیر.",
        listOf(
            "Ich habe ein Souvenir gekauft." to "یک یادگاری خریدم.",
            "Wir haben die Ausstellung nicht besucht." to "از نمایشگاه بازدید نکردیم.",
            "Hast du einen Schirm mitgebracht?" to "چتر آورده‌ای؟",
            "Am Ufer haben wir eine halbe Stunde gewartet." to "کنار ساحل نیم ساعت منتظر ماندیم.",
        ),
        "participle",
    ),
)

internal val a2WeekendReadings = listOf(
    ReadingStoryUi(12101L, "A2", "Ein Picknick mit Umweg", "پیک‌نیک با یک مسیر طولانی‌تر", listOf(
        "Leyla und Tom haben am Sonntag ihr Frühstück eingepackt und sind mit dem Rad zum See gefahren." to "لیلا و تام یکشنبه صبحانه‌شان را بسته‌بندی کردند و با دوچرخه به کنار دریاچه رفتند.",
        "Der direkte Weg war wegen einer Baustelle gesperrt. Die beiden sind deshalb durch den Wald gefahren." to "راه مستقیم به خاطر کارگاه ساختمانی بسته بود. برای همین آن دو از میان جنگل رفتند.",
        "Am Ufer haben sie einen freien Tisch gefunden. Tom hat Brot geschnitten und Leyla hat Tee eingeschenkt." to "کنار ساحل یک میز خالی پیدا کردند. تام نان برید و لیلا چای ریخت.",
        "Es hat kurz geregnet, aber unter einem großen Baum sind sie trocken geblieben." to "کمی باران بارید، ولی زیر درختی بزرگ خیس نشدند.",
        "Auf der Rückfahrt haben sie den längeren Weg noch einmal genommen. Im Wald war es angenehm kühl." to "در راه برگشت دوباره از مسیر طولانی‌تر رفتند. در جنگل هوا به‌طرز دلپذیری خنک بود.",
    )),
)

internal val a2WeekendListening = listOf(
    AudioSongOrPodcastUi(13101L, "گفت‌وگو", "A2", "Das Museum am Sonntag", "واژه‌بان · TTS", listOf(
        "Wie war euer Besuch im Museum?" to "بازدیدتان از موزه چطور بود؟",
        "Gut. Wir haben an einer Führung über alte Fahrräder teilgenommen." to "خوب بود. در بازدیدی با راهنما دربارهٔ دوچرخه‌های قدیمی شرکت کردیم.",
        "Hat die Führung lange gedauert?" to "بازدید طول کشید؟",
        "Etwa vierzig Minuten. Danach haben wir uns noch die Fotos angesehen." to "حدود چهل دقیقه. بعد هم عکس‌ها را تماشا کردیم.",
    ), lyricsBlankWord = "Führung", titleFa = "بازدید موزه در یکشنبه"),
    AudioSongOrPodcastUi(13102L, "گفت‌وگو", "A2", "Ein anderer Rückweg", "واژه‌بان · TTS", listOf(
        "Seid ihr gestern am Fluss entlang zurückgefahren?" to "دیروز از مسیر کنار رودخانه برگشتید؟",
        "Nein. Die Brücke war gesperrt. Wir haben einen Umweg genommen." to "نه. پل بسته بود. از راه دیگری رفتیم.",
        "Seid ihr trotzdem vor dem Regen angekommen?" to "با این حال قبل از باران رسیدید؟",
        "Fast. Wir sind die letzten fünf Minuten im Regen gefahren." to "تقریباً. پنج دقیقهٔ آخر در باران رکاب زدیم.",
    ), lyricsBlankWord = "Umweg", titleFa = "یک مسیر دیگر برای برگشت"),
)

internal val a2MovingGrammar = listOf(
    GrammarTopicUi(14104, "A2", "محل وسیله و مقصد آن (wo / wohin)",
        "برای مکان ثابت بپرس wo و برای مقصد حرکت بپرس wohin. با حروف اضافهٔ دوحالته، حالت مکان داتیو و حالت مقصد آکوزاتیو است. حرکت درون یک مکان، مثل قدم زدن در پارک، همچنان می‌تواند داتیو بگیرد.",
        listOf(
            "Wo steht der Schrank? Neben der Tür." to "کمد کجاست؟ کنار در.",
            "Wohin stellst du ihn? Neben die Tür." to "کمد را کجا می‌گذاری؟ کنار در.",
            "Die Kinder laufen im Garten." to "بچه‌ها در باغ می‌دوند.",
            "Die Kinder laufen in den Garten." to "بچه‌ها به داخل باغ می‌دوند.",
        ), "cases"),
    GrammarTopicUi(14105, "A2", "گذاشتن و قرار داشتن (legen / liegen)",
        "legen عمل گذاشتن را توصیف می‌کند و مفعول دارد. liegen وضعیت چیزی را که قرار دارد بیان می‌کند. اگر مکان جدید را با حرف اضافهٔ دوحالته بگویی، جملهٔ اول مقصد و جملهٔ دوم مکان ثابت دارد.",
        listOf(
            "Ich lege die Schlüssel auf die Kommode." to "کلیدها را روی دراور می‌گذارم.",
            "Die Schlüssel liegen auf der Kommode." to "کلیدها روی دراورند.",
            "Leg die Schere nicht auf den Boden." to "قیچی را کف اتاق نگذار.",
            "Wo liegt das Lineal?" to "خط‌کش کجاست؟",
        ), "prep"),
    GrammarTopicUi(14106, "A2", "ایستادن و گذاشتن (stehen / stellen)",
        "stellen برای گذاشتن و stehen برای قرار داشتن چیزی در وضعیت قائم به کار می‌رود. دستور Stell … برای خطاب دوستانه به یک نفر است. برای چند نفر Stellt … و برای خطاب رسمی Stellen Sie … بگو.",
        listOf(
            "Stell die Leiter hinter die Kommode." to "نردبان را پشت دراور بگذار.",
            "Die Leiter steht hinter der Kommode." to "نردبان پشت دراور است.",
            "Stellt die Kartons bitte in den Flur." to "لطفاً جعبه‌ها را در راهرو بگذارید.",
            "Steht das Regal schon an der Wand?" to "قفسه حالا کنار دیوار است؟",
        ), "sentenceBuild"),
)

internal val a2MovingReadings = listOf(
    ReadingStoryUi(12102L, "A2", "Platz für zwei", "جا برای دو نفر", listOf(
        "Nima und Nora ziehen in eine kleine Wohnung. Im Flur stehen schon sechs Kartons." to "نیما و نورا به آپارتمانی کوچک اسباب‌کشی می‌کنند. شش جعبه از قبل در راهروست.",
        "Nima möchte das Regal neben das Fenster stellen. Nora misst den Platz und merkt, dass es dort nicht passt." to "نیما می‌خواهد قفسه را کنار پنجره بگذارد. نورا جا را اندازه می‌گیرد و می‌بیند قفسه آنجا جا نمی‌شود.",
        "Sie stellen das Regal deshalb an die Wand neben der Tür." to "برای همین قفسه را به دیوار کنار در تکیه می‌دهند.",
        "Nora legt den Teppich unter den Tisch. Die leeren Kartons bringen beide in den Abstellraum." to "نورا قالی را زیر میز می‌اندازد. هر دو جعبه‌های خالی را به انباری می‌برند.",
        "Am Abend sitzen sie am Fenster. Auf der Kommode liegt ein Zettel mit den Aufgaben für morgen." to "عصر کنار پنجره می‌نشینند. روی دراور برگه‌ای با کارهای فردا قرار دارد.",
    )),
)

internal val a2MovingListening = listOf(
    AudioSongOrPodcastUi(13103L, "گفت‌وگو", "A2", "Alles an seinem Platz", "واژه‌بان · TTS", listOf(
        "Wohin soll ich den kleinen Tisch stellen?" to "میز کوچک را کجا بگذارم؟",
        "Bitte neben das Sofa. Das Regal bleibt an der Wand." to "لطفاً کنار کاناپه. قفسه کنار دیوار می‌ماند.",
        "Und wo ist die Lampe?" to "چراغ کجاست؟",
        "Sie steht noch im Flur." to "هنوز در راهروست.",
    ), lyricsBlankWord = "Sofa", titleFa = "هر وسیله سر جایش"),
    AudioSongOrPodcastUi(13104L, "گفت‌وگو", "A2", "Der Schlüssel zum Keller", "واژه‌بان · TTS", listOf(
        "Hast du den Schlüssel zum Keller gesehen?" to "کلید زیرزمین را دیده‌ای؟",
        "Ja. Ich habe ihn auf die Kommode gelegt." to "بله. آن را روی دراور گذاشتم.",
        "Da liegt nur die Schere." to "آنجا فقط قیچی است.",
        "Dann schau bitte in der oberen Schublade nach." to "پس لطفاً کشوی بالا را نگاه کن.",
    ), lyricsBlankWord = "Schublade", titleFa = "کلید زیرزمین"),
)
