package com.kazemieh.vajehban.feature.library.ui

internal val advancedGrammar = listOf(
    GrammarTopicUi(
        14401, "C1", "نقل ادعا با حفظ گوینده (Konjunktiv I)",
        "نسبت دادن یک ادعا با «laut …» یا Konjunktiv I نشان می‌دهد گزاره از کدام گوینده آمده است. اگر شکل جمع با اخباری یکسان است، Konjunktiv II می‌تواند مرز نقل را روشن کند. خود این صورت، ادعا را تأیید یا رد نمی‌کند.",
        listOf(
            "Die Redaktion meldet, die Prüfung sei abgeschlossen." to "تحریریه گزارش می‌دهد که بررسی پایان یافته است.",
            "Die Firma erklärt, sie habe keine Unterlagen zurückgehalten." to "شرکت اعلام می‌کند هیچ مدرکی را نگه نداشته است.",
            "Die Beteiligten sagen, sie hätten den Vorschlag erst gestern erhalten." to "افراد درگیر می‌گویند پیشنهاد را تازه دیروز دریافت کرده‌اند.",
            "Ob die Begründung ausreiche, lasse sich noch nicht beurteilen." to "هنوز نمی‌توان داوری کرد که آیا دلیل کافی است.",
        ), "cloze",
    ),
    GrammarTopicUi(
        14501, "C2", "نشانه‌های کنایه در بافت (Ironie und Kontext)",
        "برای تفسیر کنایه، رابطهٔ موقعیت با معنای لفظی و مخاطب جمله را بررسی کن. ja یا wirklich ممکن است تأکید صادقانه باشد. وقتی معنای لفظی با موقعیت ناسازگار است، برداشت کنایی محتمل می‌شود. نشانه را همراه شاهدِ موقعیت توضیح بده.",
        listOf(
            "Drei Stunden Wartezeit. Das ging ja schnell." to "سه ساعت انتظار. واقعاً چه زود پیش رفت!",
            "Der Zug kam pünktlich. Das ging ja schnell." to "قطار سر وقت رسید. واقعاً زود پیش رفت.",
            "Ein bisschen laut, meinte sie, als der Boden vibrierte." to "وقتی کف اتاق می‌لرزید، گفت «کمی پرسروصداست».",
            "Bei völlig fehlendem Kontext ist die Äußerung mehrdeutig." to "اگر هیچ بافتی در دست نباشد، گفته چندمعنایی است.",
        ), "sentenceBuild",
    ),
)

internal val advancedReadings = listOf(
    ReadingStoryUi(12401L, "C1", "Zwei Berichte über denselben Platz", "دو گزارش دربارهٔ یک میدان", listOf(
        "Der erste Bericht beruft sich auf den Stadtrat. Der Platz sei nach der Umgestaltung deutlich ruhiger geworden." to "گزارش اول به شورای شهر استناد می‌کند. به گفتهٔ شورا، میدان پس از بازطراحی به‌طور محسوسی آرام‌تر شده است.",
        "Die Bürgerinitiative widerspricht. Ihre Messung am Wochenende zeige eine stärkere Belastung." to "گروه شهروندان مخالفت می‌کند. به گفتهٔ این گروه، اندازه‌گیری آخر هفته آلودگی بیشتری را نشان می‌دهد.",
        "Die Quellen verwenden unterschiedliche Zeitfenster. Die Stadt beobachtete Werktage, die Initiative erfasste nur Abende am Wochenende." to "منابع بازه‌های زمانی متفاوتی دارند. شهر روزهای کاری را بررسی کرد و گروه فقط عصرهای آخر هفته را سنجید.",
        "In einem gemeinsamen Text lässt sich beiden Aussagen Platz geben, sofern Messzeit und Urheber jeweils genannt werden." to "در یک متن مشترک می‌توان هر دو گفته را آورد، به شرط آنکه زمان سنجش و منبع هرکدام ذکر شود.",
        "Ob der gesamte Platz im Jahresvergleich ruhiger ist, bleibt mit diesen Daten offen." to "با این داده‌ها روشن نیست که کل میدان در مقایسهٔ سالانه آرام‌تر شده یا نه.",
    )),
    ReadingStoryUi(12501L, "C2", "Ein kleiner Stromausfall", "یک قطعی کوچک برق", listOf(
        "Mara stellte Teelichter auf den Tisch. „Die Beleuchtung ist heute besonders modern“, sagte sie." to "مارا شمع‌های کوچک را روی میز گذاشت و گفت «روشنایی امروز مخصوصاً مدرن است».",
        "Der Strom war seit Stunden weg. Aus der Küche hörte man den Gefrierschrank nicht mehr." to "ساعت‌ها بود برق رفته بود. دیگر صدای فریزر از آشپزخانه شنیده نمی‌شد.",
        "Ihr Gast lachte. Für ihn war die Bemerkung Spott über die Lage. Der Nachbar hörte nur den letzten Satz und lobte das Licht." to "مهمانش خندید. به نظر او حرف مارا طعنه به وضعیت بود. همسایه فقط جملهٔ آخر را شنید و نور را تحسین کرد.",
        "Mara stellte noch ein Licht dazu. „Dann machen wir wenigstens das Beste daraus.“" to "مارا شمع دیگری اضافه کرد و گفت «پس دست‌کم بهترین استفاده را از وضع موجود می‌کنیم».",
        "Das Missverständnis löste sich, als der Nachbar am Schalter merkte, warum die Kerzen brannten." to "وقتی همسایه با زدن کلید فهمید چرا شمع‌ها روشن‌اند، سوءتفاهم برطرف شد.",
    )),
)

internal val advancedListening = listOf(
    AudioSongOrPodcastUi(13401L, "گفت‌وگو", "C1", "Wer behauptet was?", "واژه‌بان · TTS", listOf(
        "Kann ich schreiben, der Platz sei jetzt immer ruhiger?" to "می‌توانم بنویسم میدان حالا همیشه آرام‌تر است؟",
        "So weit reicht der Bericht der Stadt nicht. Er nennt nur Werktage." to "گزارش شهر تا این اندازه پیش نمی‌رود. فقط روزهای کاری را ذکر می‌کند.",
        "Die Initiative spricht aber von lauten Abenden." to "اما گروه شهروندان از شب‌های پرسروصدا می‌گوید.",
        "Nenne bei beiden Aussagen die Quelle und den Zeitraum." to "برای هر دو گفته، منبع و بازهٔ زمانی را ذکر کن.",
    ), lyricsBlankWord = "Zeitraum", titleFa = "هر ادعا از کدام منبع است؟"),
    AudioSongOrPodcastUi(13402L, "گفت‌وگو", "C1", "Was noch offenbleibt", "واژه‌بان · TTS", listOf(
        "Der Sprecher meint, die Untersuchung sei vollständig." to "سخنگو می‌گوید بررسی کامل است.",
        "Die Gutachterin sagt dagegen, eine Kontrollmessung fehle." to "در مقابل، کارشناس می‌گوید یک اندازه‌گیری کنترلی انجام نشده است.",
        "Können wir entscheiden, wer recht hat?" to "می‌توانیم بگوییم حق با چه کسی است؟",
        "Wir können den Widerspruch benennen. Für ein Urteil brauchen wir die Unterlagen." to "می‌توانیم تناقض را مشخص کنیم. برای قضاوت به اسناد نیاز داریم.",
    ), lyricsBlankWord = "Widerspruch", titleFa = "چه چیزی روشن نشده است؟"),
    AudioSongOrPodcastUi(13501L, "گفت‌وگو", "C2", "Ein fast leeres Treffen", "واژه‌بان · TTS", listOf(
        "Außer uns ist niemand gekommen." to "غیر از ما کسی نیامده است.",
        "Bei dem Andrang finden wir bestimmt keinen Sitzplatz." to "با این همه ازدحام حتماً جایی برای نشستن پیدا نمی‌کنیم!",
        "Du meinst das Gegenteil, oder?" to "منظورت عکسش است، نه؟",
        "Genau. Ich hätte mit wenigstens fünf Personen gerechnet." to "دقیقاً. انتظار دست‌کم پنج نفر را داشتم.",
    ), lyricsBlankWord = "Andrang", titleFa = "جلسه‌ای تقریباً خالی"),
    AudioSongOrPodcastUi(13502L, "گفت‌وگو", "C2", "Nur ein kleiner Umweg", "واژه‌بان · TTS", listOf(
        "Wir haben uns um fünfzig Kilometer verfahren." to "پنجاه کیلومتر اشتباهی رفته‌ایم.",
        "Ein kleiner Umweg also." to "پس یک مسیر فرعی کوچک بوده!",
        "Klein? Wir sind seit einer Stunde unterwegs." to "کوچک؟ یک ساعت است در راهیم.",
        "Ich wollte die Sache nicht noch dramatischer klingen lassen." to "نمی‌خواستم موضوع را از این هم بدتر جلوه بدهم.",
    ), lyricsBlankWord = "Umweg", titleFa = "فقط یک مسیر فرعی کوچک"),
)
