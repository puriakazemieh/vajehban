package com.kazemieh.vajehban.feature.library.ui

internal val b2AdditionalGrammar = listOf(
    GrammarTopicUi(
        14305L, "B2", "شرط محقق‌نشده در گذشته",
        "برای یک شرط و پیامد محقق‌نشده در گذشته از hätte یا wäre همراه Partizip II استفاده کن. بعد از wenn فعل صرف‌شده در پایان بند می‌آید.",
        listOf(
            "Wenn wir früher gebucht hätten, wäre die Reise günstiger gewesen." to "اگر زودتر رزرو کرده بودیم سفر ارزان‌تر می‌شد.",
            "Ohne deine Hilfe hätte ich den Fehler nicht bemerkt." to "بدون کمکت متوجه خطا نمی‌شدم.",
            "Wärst du mitgekommen, hätten wir die Last teilen können." to "اگر همراه آمده بودی می‌توانستیم بار را با هم تقسیم کنیم.",
            "Was wäre passiert, wenn die Leitung gerissen wäre?" to "اگر لوله پاره می‌شد چه اتفاقی می‌افتاد؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14306L, "B2", "نقل رسمی با Konjunktiv I",
        "در خبر، Konjunktiv I برای مشخص کردن مرز نقل‌قول به کار می‌رود. برای رخداد پیشین، habe یا sei همراه Partizip II می‌آید.",
        listOf(
            "Der Verein erklärt, er sei finanziell unabhängig." to "انجمن می‌گوید از نظر مالی مستقل است.",
            "Sie sagte, ihre Kollegin habe den Bericht schon gelesen." to "گفت همکارش گزارش را از قبل خوانده است.",
            "Die Verwaltung meldet, der Antrag sei noch nicht eingegangen." to "اداره می‌گوید درخواست هنوز نرسیده است.",
            "Der Zeuge sagte, niemand könne den Eingang gesehen haben." to "شاهد گفت کسی نمی‌توانسته ورودی را دیده باشد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14307L, "B2", "جایگزین Konjunktiv I در نقل",
        "اگر صورت Konjunktiv I با صورت خبری یکسان باشد، در نثر رسمی می‌توان از Konjunktiv II استفاده کرد تا نقل مشخص بماند. در برخی موارد از würde با مصدر استفاده می‌شود.",
        listOf(
            "Sie sagten, sie hätten eine schriftliche Zusage." to "گفتند موافقت کتبی دارند.",
            "Die Sprecher meinten, sie könnten die Kosten nicht tragen." to "سخنگویان گفتند از عهدهٔ هزینه برنمی‌آیند.",
            "Die Vereine kündigten an, sie würden gemeinsam entscheiden." to "انجمن‌ها اعلام کردند که مشترکاً تصمیم خواهند گرفت.",
            "Die Beschäftigten erklärten, sie müssten auf eine Antwort warten." to "کارکنان گفتند باید منتظر پاسخ بمانند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14308L, "B2", "گزارش ادعا با sollen و wollen",
        "sollen می‌تواند گزارشی از منبعی دیگر را منتقل کند. wollen می‌تواند ادعای خودِ فاعل را بازتاب دهد. برای نقل رخداد پیشین از مصدر کامل استفاده کن.",
        listOf(
            "Laut Presse soll die Strecke wieder frei sein." to "طبق خبر رسانه‌ها ظاهراً مسیر دوباره آزاد است.",
            "Die Zeugin will den Wagen gesehen haben." to "شاهد مدعی است ماشین را دیده است.",
            "Nach Medienberichten soll die Summe bereits gezahlt worden sein." to "بنابر گزارش رسانه‌ها مبلغ را ظاهراً قبلاً پرداخته‌اند.",
            "Der Betroffene will davon nichts gewusst haben." to "شخص مربوط مدعی است چیزی از آن نمی‌دانسته است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14309L, "B2", "اسمی‌سازی کنش و فرایند",
        "کنش را می‌توان با اسم نشان داد، مانند die Prüfung یا das Lesen. اسم را با حرف بزرگ بنویس و وابسته و حرف تعریف را بر اساس ساخت صرف کن.",
        listOf(
            "Die Verlängerung der Frist wurde beschlossen." to "تمدید مهلت تصویب شد.",
            "Das Lesen langer Texte erfordert Übung." to "خواندن متن‌های بلند به تمرین نیاز دارد.",
            "Beim Betreten des Labors tragen alle einen Kittel." to "هنگام ورود به آزمایشگاه همه روپوش می‌پوشند.",
            "Die Bestätigung Ihres Termins erhalten Sie morgen." to "تأیید وقتتان را فردا دریافت می‌کنید.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14310L, "B2", "بازنویسی فعلیِ عبارت اسمی",
        "در بازنویسی، رابطه را ثابت نگه دار. Vor der Prüfung می‌تواند به bevor geprüft wird و trotz der Einwände به obwohl es Einwände gab تبدیل شود.",
        listOf(
            "Wegen des Regens blieb das Tor zu." to "در به‌خاطر باران بسته ماند.",
            "Das Tor blieb zu, weil es regnete." to "در بسته ماند چون باران می‌بارید.",
            "Nach ihrer Rückkehr nimmt sie die Arbeit wieder auf." to "پس از بازگشت دوباره کار را شروع می‌کند.",
            "Nachdem sie zurückgekehrt ist, nimmt sie die Arbeit wieder auf." to "بعد از اینکه برگشت دوباره کار را شروع می‌کند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14311L, "B2", "وابسته‌های گروه اسمی",
        "در ترکیب رسمی، Genitiv یا گروه حرف اضافه می‌تواند وابستهٔ اسم باشد. حرف اضافه بر حالت وابستهٔ خودش اثر دارد.",
        listOf(
            "Die Prüfung der neuen Vorschrift dauert an." to "بررسی مقررات تازه هنوز ادامه دارد.",
            "Die Suche nach einer günstigeren Wohnung war erfolgreich." to "جست‌وجو برای خانه‌ای ارزان‌تر نتیجه داد.",
            "Die Reaktion des verantwortlichen Teams kommt später." to "واکنش تیم مسئول بعداً اعلام می‌شود.",
            "Der Hinweis auf mögliche Risiken bleibt wichtig." to "اشاره به خطرهای احتمالی همچنان مهم است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14312L, "B2", "بیان مقدار تغییر و مقایسهٔ آماری",
        "um مقدار اختلاف را و auf مقدار نهایی را نشان می‌دهد. برای اختلاف دو نرخ درصدی از Prozentpunkte استفاده کن. von مبدأ تغییر را می‌آورد.",
        listOf(
            "Der Kurs stieg von 50 auf 60 Euro." to "نرخ از ۵۰ یورو به ۶۰ یورو رسید.",
            "Der Preis stieg um zehn Euro." to "قیمت ده یورو افزایش پیدا کرد.",
            "Die Quote fiel von 34 auf 30 Prozent." to "نرخ از ۳۴ به ۳۰ درصد پایین آمد.",
            "Das ist ein Rückgang um vier Prozentpunkte." to "این یعنی کاهش چهار واحد درصدی.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14313L, "B2", "مقایسهٔ وابسته با je و desto",
        "در این الگو تغییر دو مقدار یا وضعیت به هم وابسته است. فعل بند je در پایان می‌آید. در جملهٔ اصلی، بعد از گروه تفضیلیِ desto فعل صرف‌شده قرار می‌گیرد.",
        listOf(
            "Je länger die Frist ist, desto mehr Menschen bewerben sich." to "هرچه مهلت طولانی‌تر باشد افراد بیشتری درخواست می‌دهند.",
            "Je höher die Temperatur steigt, desto größer wird der Energiebedarf." to "هرچه دما بالاتر رود نیاز به انرژی بیشتر می‌شود.",
            "Je weniger Material verloren geht, desto stärker sinken die Gesamtkosten." to "هرچه مواد کمتری هدر برود هزینهٔ کل بیشتر پایین می‌آید.",
            "Je klarer die Regeln formuliert sind, desto seltener kommt es zu Fehlern." to "هرچه قواعد روشن‌تر نوشته شوند خطا کمتر اتفاق می‌افتد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14314L, "B2", "شرط‌های رسمی با sofern و falls",
        "sofern محدودیت یا پیش‌شرط را مشخص می‌کند. falls اغلب برای یک احتمال باز می‌آید. فعل صرف‌شدهٔ هر دو بند در پایان است.",
        listOf(
            "Die Kosten werden ersetzt, sofern der Beleg vorliegt." to "هزینه‌ها به‌شرط وجود رسید بازپرداخت می‌شوند.",
            "Falls wir uns verspäten, beginnt bitte ohne uns." to "اگر دیر کردیم لطفاً بدون ما شروع کنید.",
            "Sofern nichts anderes vereinbart wird, gilt der alte Tarif." to "اگر توافق دیگری نشده باشد تعرفهٔ قبلی اعمال می‌شود.",
            "Falls noch Fragen offen sind, schreiben Sie uns bitte." to "اگر سؤالی باقی مانده است لطفاً برایمان بنویسید.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14315L, "B2", "شرط بدون wenn",
        "در شرط بدون wenn، فعل صرف‌شده آغازگر بند شرط است. در جملهٔ نتیجه به‌ویژه در نثر رسمی می‌توان از so استفاده کرد.",
        listOf(
            "Fehlt die Unterschrift, ist der Antrag unvollständig." to "اگر امضا کم باشد درخواست ناقص است.",
            "Wäre die Straße frei, könnten wir früher ankommen." to "اگر راه باز بود می‌توانستیم زودتر برسیم.",
            "Sind die Proben vollständig, beginnt die Untersuchung." to "اگر نمونه‌ها کامل باشند بررسی شروع می‌شود.",
            "Hätten wir mehr gewusst, hätten wir einen anderen Weg gewählt." to "اگر بیشتر می‌دانستیم راه دیگری انتخاب می‌کردیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14316L, "B2", "مقایسهٔ دیدگاه‌ها با während و hingegen",
        "während می‌تواند تقابل را همراه فعل پایانی بیان کند. hingegen یا dagegen را می‌توان در جملهٔ مستقل برای برجسته کردن تفاوت آورد.",
        listOf(
            "Im Norden schneit es, während es im Süden regnet." to "در شمال برف می‌بارد، در حالی که در جنوب باران می‌بارد.",
            "Eva möchte ausziehen. Tom hingegen bleibt lieber hier." to "اوا می‌خواهد اسباب‌کشی کند. تام در مقابل ترجیح می‌دهد همین‌جا بماند.",
            "Der Bus ist günstig. Der Zug dagegen ist schneller." to "اتوبوس ارزان است. قطار در مقابل سریع‌تر است.",
            "Die erste Lösung ist technisch einfach, während die zweite mehr Wartung erfordert." to "راه‌حل اول از نظر فنی ساده است، در حالی که دومی نگهداری بیشتری می‌خواهد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14317L, "B2", "صفت فاعلی با Partizip I",
        "Partizip I از مصدر با d ساخته می‌شود. وقتی پیش از اسم می‌آید، پایان صفت هم می‌گیرد. معمولاً فعالیت هم‌زمان یا ویژگی در حال وقوع را می‌رساند.",
        listOf(
            "Ein schlafendes Kind liegt im Nebenraum." to "بچه‌ای خوابیده در اتاق کناری است.",
            "Die wartenden Kunden wurden informiert." to "به مشتریان منتظر خبر دادند.",
            "Das blinkende Symbol zeigt einen Fehler an." to "نماد چشمک‌زن یک خطا را نشان می‌دهد.",
            "Betrifft die Warnung auch die vorbeifahrenden Autos?" to "آیا هشدار مربوط به خودروهای در حال عبور هم هست؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14318L, "B2", "صفت مفعولی با Partizip II",
        "Partizip II پیش از اسم صرف صفت می‌گیرد. اغلب وضع حاصل از کاری انجام‌شده را می‌رساند. برای بعضی فعل‌های حرکتی فاعلِ رخداد پایان‌یافته را توصیف می‌کند.",
        listOf(
            "Die geänderte Fassung liegt vor." to "نسخهٔ اصلاح‌شده در دسترس است.",
            "Wir lesen nur bestätigte Meldungen vor." to "فقط خبرهای تأییدشده را می‌خوانیم.",
            "Die angekommenen Gäste warten im Foyer." to "مهمانانی که رسیده‌اند در سرسرا منتظرند.",
            "Ist der gelieferte Drucker schon angeschlossen?" to "آیا چاپگر تحویل‌شده را وصل کرده‌اند؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14319L, "B2", "موصولی پیشرفته با حرف اضافه و ارجاع",
        "حرف اضافه پیش از ضمیر موصولی قرار می‌گیرد و حالت آن را تعیین می‌کند. ترکیب wo با حرف اضافه می‌تواند به کل جملهٔ پیشین برگردد.",
        listOf(
            "Der Ordner, in dem die Liste liegt, ist blau." to "پوشه‌ای که فهرست در آن است آبی است.",
            "Der Vertrag wurde verlängert, worüber sich das Team freute." to "قرارداد تمدید شد و تیم از این بابت خوشحال شد.",
            "Die Firma, mit deren Leitung wir verhandeln, sitzt in Köln." to "شرکتی که با مدیرانش مذاکره می‌کنیم در کلن است.",
            "Kennst du den Ausschuss, an den der Bericht geht?" to "کمیته‌ای را که گزارش برایش می‌رود می‌شناسی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14320L, "B2", "بیان علت و زمینه در متن رسمی",
        "da و weil بند وابسته می‌سازند. denn با ترتیب جملهٔ مستقل می‌آید. برای گروه اسمی می‌توان از aufgrund یا angesichts استفاده کرد.",
        listOf(
            "Da Belege fehlen, bleibt die Aussage vorläufig." to "چون مدرک کم است گفته مقدماتی می‌ماند.",
            "Wir bleiben hier, denn der Ausgang ist blockiert." to "اینجا می‌مانیم چون خروجی بسته است.",
            "Aufgrund des Sturms wurden Flüge gestrichen." to "به‌خاطر توفان پروازها لغو شدند.",
            "Angesichts der Rückmeldungen änderten wir den Entwurf." to "با توجه به بازخوردها پیش‌نویس را عوض کردیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14321L, "B2", "نتیجه‌گیری با sodass و folglich",
        "sodass بند نتیجه با فعل پایانی می‌سازد. folglich و somit می‌توانند جملهٔ مستقل نتیجه را آغاز کنند. so … dass نتیجهٔ شدت یا شیوه را بیان می‌کند.",
        listOf(
            "Der Anruf fiel aus, sodass niemand Bescheid wusste." to "تماس انجام نشد و در نتیجه کسی خبر نداشت.",
            "Die Zahlung ging ein. Folglich gilt die Buchung." to "پرداخت رسید. بنابراین رزرو معتبر است.",
            "Der Hinweis war so klein, dass wir ihn übersahen." to "راهنما آن‌قدر کوچک بود که ندیدیمش.",
            "Das Formular ist vollständig. Somit können wir es prüfen." to "فرم کامل است. پس می‌توانیم بررسی‌اش کنیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14322L, "B2", "ارجاع متنی با ضمیرهای قیدی",
        "ترکیب‌هایی مانند daraus و darin ممکن است به وضعیت یا گفتهٔ قبلی ارجاع دهند. انتخاب حرف اضافه به عبارت بعدی و نقش ارجاع بستگی دارد.",
        listOf(
            "Für zwei Termine gibt es keine Zusage. Daraus folgt ein neuer Zeitplan." to "برای دو موعد تأیید نداریم. از آن برنامه‌ای تازه نتیجه می‌شود.",
            "Darin liegt das Risiko des Vorschlags." to "خطر پیشنهاد در همین است.",
            "Damit rechnen wir nicht vor Juli." to "پیش از ژوئیه چنین انتظاری نداریم.",
            "Darüber hinaus muss die Quelle geprüft werden." to "علاوه بر آن باید منبع را بررسی کرد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14323L, "B2", "بیان شرط مانع‌نشده و تضاد",
        "برای وضعی که مانع نتیجه نشده از obwohl استفاده می‌شود. selbst wenn برای شرط فرضی‌ای مناسب است که نتیجه را عوض نمی‌کند. trotz و ungeachtet گروه اسمی می‌گیرند.",
        listOf(
            "Obwohl der Raum voller Gäste war, blieb es ruhig." to "با اینکه اتاق پر از مهمان بود آرام ماند.",
            "Selbst wenn es regnen sollte, bleibt der Termin bestehen." to "حتی اگر باران ببارد قرار برقرار می‌ماند.",
            "Trotz des Umbaus ist das Geschäft geöffnet." to "با وجود بازسازی فروشگاه باز است.",
            "Ungeachtet der Kritik wurde der Entwurf angenommen." to "بدون توجه به انتقادها طرح پذیرفته شد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14324L, "B2", "جایگزین‌های مجهول",
        "sich lassen با مصدر توانایی انجام کار را نشان می‌دهد. sein با مصدر دارای zu می‌تواند جنبهٔ الزامی یا امکانی داشته باشد. صفت‌های bar نیز اغلب قابلیت را بیان می‌کنند.",
        listOf(
            "Die Regel lässt sich leicht erklären." to "قاعده را می‌توان راحت توضیح داد.",
            "Die Rechnung ist bis Freitag zu bezahlen." to "صورتحساب باید تا جمعه پرداخت شود.",
            "Die Lage ist noch überschaubar." to "اوضاع هنوز قابل مدیریت است.",
            "Lässt sich der Termin verschieben?" to "آیا می‌شود قرار را جابه‌جا کرد؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14325L, "B2", "مصدر کامل و مجهولِ مصدری",
        "Partizip II و zu haben یا zu sein زمان پیشین را می‌رسانند. فعل در مصدر مجهول با Partizip II و zu werden می‌آید. صورت کامل آن worden zu sein دارد.",
        listOf(
            "Er meint, den Fehler gesehen zu haben." to "فکر می‌کند خطا را دیده است.",
            "Sie glaubt, zu früh angekommen zu sein." to "فکر می‌کند خیلی زود رسیده است.",
            "Wir hoffen, rechtzeitig informiert zu werden." to "امیدواریم به‌موقع به ما اطلاع دهند.",
            "Er behauptet, noch nicht gefragt worden zu sein." to "ادعا می‌کند هنوز از او سؤال نشده است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14326L, "B2", "مجهول بی‌فاعل و حفظ داتیو",
        "در مجهول بی‌فاعل، فعل صرف‌شده مفرد است. مفعول داتیو در همان حالت می‌ماند. es می‌تواند جایگاه اول را پر کند و پس از گروه مقدم حذف می‌شود.",
        listOf(
            "Es wurde bis spät gearbeitet." to "تا دیروقت کار کردند.",
            "Bis spät wurde gearbeitet." to "تا دیروقت کار کردند.",
            "Den Gästen wurde am Eingang geholfen." to "به مهمانان در ورودی کمک شد.",
            "Wird an dem Entwurf noch gearbeitet?" to "آیا هنوز روی پیش‌نویس کار می‌کنند؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14327L, "B2", "گروه وصفی گسترش‌یافته",
        "در وصف گسترش‌یافته، اطلاعاتی مانند زمان، عامل یا شیوه پیش از Partizip می‌آید. پایانِ وصف مطابق جنس، شمار و حالت اسم صرف می‌شود.",
        listOf(
            "Der gestern per Post verschickte Brief kam an." to "نامه‌ای که دیروز پست شده بود رسید.",
            "Die ständig neu eintreffenden Meldungen werden sortiert." to "خبرهایی که مدام می‌رسند مرتب می‌شوند.",
            "Wir lesen die von zwei Fachleuten geprüften Angaben." to "اطلاعاتی را می‌خوانیم که دو متخصص بررسی کرده‌اند.",
            "Ein noch zu klärender Punkt betrifft den Liefertermin." to "نکته‌ای که هنوز باید روشن شود زمان تحویل است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14328L, "B2", "حدس یا تکمیل در آینده با Futur II",
        "Futur II از werden، صورت Partizip II و مصدر haben یا sein ساخته می‌شود. تکمیل تا موعد آینده یا حدس دربارهٔ گذشته را می‌رساند.",
        listOf(
            "Bis morgen werde ich den Bericht fertiggestellt haben." to "تا فردا گزارش را آماده کرده خواهم بود.",
            "Um zehn werden sie schon angekommen sein." to "تا ساعت ده به مقصد رسیده‌اند.",
            "Sie meldet sich nicht. Sie wird eingeschlafen sein." to "خبر نمی‌دهد. احتمالاً خوابش برده است.",
            "Wirst du bis Freitag alles reserviert haben?" to "آیا تا جمعه همه‌چیز را رزرو کرده‌ای؟",
        ), "sentenceBuild",
    ),
)
