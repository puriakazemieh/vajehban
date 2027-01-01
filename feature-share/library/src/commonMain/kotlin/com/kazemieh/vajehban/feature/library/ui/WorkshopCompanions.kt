package com.kazemieh.vajehban.feature.library.ui

internal val workshopGrammar = listOf(
    GrammarTopicUi(14107L, "A2", "گیرنده و چیز داده‌شده",
        "در ساخت فعل‌هایی مانند geben، zeigen و schicken، گیرنده معمولاً داتیو و شیء آکوزاتیو است. وقتی هر دو مفعول ضمیر شخصیِ بی‌تکیه‌اند، معمولاً آکوزاتیو قبل از داتیو می‌آید.", listOf(
        "Ich zeige der Mitarbeiterin den Ausweis." to "کارت شناسایی را به کارمند نشان می‌دهم.",
        "Sie gibt dem Besucher ein Formular." to "او به مراجعه‌کننده یک فرم می‌دهد.",
        "Kannst du mir die Adresse schicken?" to "می‌توانی نشانی را برایم بفرستی؟",
        "Den Ausweis habe ich dabei. Ich zeige ihn Ihnen gern." to "کارت شناسایی همراهم است. با میل به شما نشانش می‌دهم.",
    ), "cases"),
    GrammarTopicUi(14108L, "A2", "پرسش غیرمستقیم و فعل انعکاسی در درمانگاه",
        "در پرسش غیرمستقیم بله یا خیر از ob استفاده کن و فعل صرف‌شده را به آخر بند ببر. در جملهٔ خبری با sollen، مصدر فعل دوم در پایان می‌آید. در فعل انعکاسی، ضمیر با فاعل هماهنگ است.", listOf(
        "Findet die Sprechstunde statt? → Wissen Sie, ob die Sprechstunde stattfindet?" to "پذیرش پزشک برقرار است؟ ← می‌دانید پذیرش پزشک برقرار است؟",
        "Ich fühle mich nicht wohl. → Fühlen Sie sich nicht wohl?" to "حالم خوب نیست. ← حالتان خوب نیست؟",
        "Wir sollen uns zuerst am Empfang melden." to "باید اول حضورمان را به پذیرش اطلاع دهیم.",
        "Wissen Sie, ob ich meine Versichertenkarte mitbringen soll?" to "می‌دانید باید کارت بیمه‌ام را همراه بیاورم یا نه؟",
    ), "sentenceBuild"),
    GrammarTopicUi(14109L, "A2", "مقایسهٔ اندازه، قیمت و کیفیت",
        "برای تفاوت از صفت تفضیلی با als و برای برابری از so + صفت ساده + wie استفاده می‌کنیم. برای بیان بالاترین درجه و بدون اسم، صورت am langsamsten یا am besten رایج است.", listOf(
        "Die blaue Jacke ist leichter als die rote." to "کاپشن آبی از قرمز سبک‌تر است.",
        "Die Schuhe sind so bequem wie meine alten Schuhe." to "این کفش‌ها به راحتی کفش‌های قبلی‌ام هستند.",
        "Von allen Taschen ist diese am billigsten." to "از بین همهٔ کیف‌ها، این یکی از همه ارزان‌تر است.",
        "Dieses Paar passt nicht besser als das andere." to "این جفت بهتر از آن یکی اندازه‌ام نیست.",
    ), "sentenceBuild"),
    GrammarTopicUi(14110L, "A2", "علت با weil و نتیجه با deshalb",
        "بعد از weil فعل صرف‌شده در پایان بند می‌آید. اگر deshalb اول جملهٔ اصلی باشد، فعل صرف‌شده بلافاصله پس از آن و پیش از فاعل می‌آید. اگر فعل جداشدنی در پایان بند weil باشد، پیشوند دوباره به فعل می‌چسبد.", listOf(
        "Ich warte, weil der Ersatzbus erst um zehn kommt." to "منتظر می‌مانم چون اتوبوس جایگزین تازه ساعت ده می‌آید.",
        "Die Strecke ist gesperrt. Deshalb fahren wir über Bonn." to "مسیر بسته است. به همین دلیل از مسیر بن می‌رویم.",
        "Sie bleibt hier, weil ihr Zug von diesem Gleis abfährt." to "او اینجا می‌ماند چون قطارش از این خط حرکت می‌کند.",
        "Der Bus kommt gleich. Deshalb müssen wir nicht lange warten." to "اتوبوس به‌زودی می‌آید. پس لازم نیست زیاد منتظر بمانیم.",
    ), "sentenceBuild"),
    GrammarTopicUi(14111L, "A2", "دستور جمع و ترتیب مراحل", "برای حرف زدن با چند دوست در دستور مستقیم، فعل صورت ihr را بدون خود ضمیر می‌آوریم. بعضی فعل‌ها در این صورت با حالت مفرد فرق دارند، مانند Gebt! و Gib! ابتدا مرحله را با zuerst و مرحلهٔ بعد را با danach مشخص کن.", listOf(
        "Schneidet zuerst die Tomaten klein." to "اول گوجه‌ها را ریز کنید.",
        "Gebt danach zwei Esslöffel Öl dazu." to "بعد دو قاشق غذاخوری روغن اضافه کنید.",
        "Nehmt für das Wasser einen großen Krug." to "برای آب یک پارچ بزرگ بردارید.",
        "Räumt die Küche nach dem Essen auf." to "بعد از غذا آشپزخانه را مرتب کنید.",
    ), "sentenceBuild"),
    GrammarTopicUi(14112L, "A2", "غیبت با konnte و بندهای weil و dass", "فعل مدال در گذشتهٔ ساده می‌تواند با مصدر پایانی بیاید. در بند با dass، wenn و weil، فعل صرف‌شده در پایان است. اگر بند فرعی اول بیاید، جملهٔ اصلی پس از ویرگول با فعل صرف‌شده شروع می‌شود.", listOf(
        "Ich konnte am Dienstag nicht kommen." to "سه‌شنبه نتوانستم بیایم.",
        "Sie sagt, dass der Kurs am Freitag stattfindet." to "او می‌گوید کلاس جمعه برگزار می‌شود.",
        "Wenn ich die Datei bekomme, öffne ich sie sofort." to "اگر فایل را بگیرم، فوری بازش می‌کنم.",
        "Ich musste früher gehen, weil ich einen Termin hatte." to "مجبور شدم زودتر بروم چون قرار داشتم.",
    ), "sentenceBuild"),
    GrammarTopicUi(14113L, "A2", "درخواست رزرو و تاریخ ترتیبی", "برای درخواست مؤدبانه از Könnte ich … یا Könnten Sie … استفاده کن. بعد از حرف اضافهٔ am، عدد ترتیبی تاریخ با en می‌آید. برای درخواست اتاق، پسوند صفت به جنس، حرف تعریف و حالت دستوری وابسته است.", listOf(
        "Könnte ich einen Tag länger bleiben?" to "می‌توانم یک روز بیشتر بمانم؟",
        "Könnten Sie mir die neue Bestätigung schicken?" to "ممکن است تأییدیهٔ تازه را برایم بفرستید؟",
        "Ich reise am fünften Juni an." to "پنجم ژوئن می‌رسم.",
        "Wir suchen ein ruhiges Zimmer und einen kleinen Balkon." to "دنبال یک اتاق آرام و یک بالکن کوچک هستیم.",
    ), "sentenceBuild"),
    GrammarTopicUi(14114L, "A2", "زمان با seit و vor در پیام ساختمان", "seit وضعیتی را بیان می‌کند که از زمان مشخصی تا حالا ادامه دارد. vor زمان رخدادی پایان‌یافته را نشان می‌دهد. اسم پس از هر دو داتیو است. حرف اضافهٔ فعل را با خود فعل یاد بگیر، مثل auf etwas warten یا um etwas bitten.", listOf(
        "Seit gestern läutet die Klingel nicht mehr." to "از دیروز زنگ ساختمان دیگر صدا نمی‌دهد.",
        "Vor einer Stunde hat mich der Hausmeister angerufen." to "یک ساعت پیش سرایدار به من زنگ زد.",
        "Wir warten auf eine Antwort von der Hausverwaltung." to "منتظر پاسخ مدیریت ساختمان هستیم.",
        "Ich spreche nachher mit meiner Nachbarin." to "بعدتر با همسایه‌ام حرف می‌زنم.",
    ), "cases"),
    GrammarTopicUi(14204L, "B1", "بند موصولی در آگهی کار",
        "جنس و شمار ضمیر موصولی از اسم مرجع می‌آید، اما حالت آن تابع نقش در بند موصولی است. در «die Kollegin, die anruft» ضمیر فاعل است و در «den Kollegen, den ich anrufe» مفعول.", listOf(
        "Der Kollege, der hier arbeitet, hilft uns." to "همکاری که اینجا کار می‌کند کمکمان می‌کند.",
        "Das ist der Kollege, den ich anrufe." to "این همان همکاری است که به او زنگ می‌زنم.",
        "Ich suche eine Stelle, die zu meiner Ausbildung passt." to "دنبال کاری هستم که با آموزش حرفه‌ای من جور باشد.",
        "Ein guter Lebenslauf zeigt wichtige Erfahrungen zuerst." to "یک رزومهٔ خوب اول تجربه‌های مهم را نشان می‌دهد.",
    ), "sentenceBuild"),
    GrammarTopicUi(14304L, "B2", "مجهول فرایندی و حالتی",
        "werden و Partizip II یک روند را بیان می‌کنند. sein و Partizip II حاصل را نشان می‌دهند. با فعل وجهی، عبارت مجهول فرایندی «Partizip II + werden» در پایان می‌آید.", listOf(
        "Das Gehäuse wird gerade geprüft." to "همین حالا بدنه در حال بررسی است.",
        "Das Gehäuse ist geprüft und kann verpackt werden." to "بدنه بررسی شده و می‌توان آن را بسته‌بندی کرد.",
        "Vor der Freigabe muss die Nummer erfasst werden." to "پیش از تأیید باید شماره ثبت شود.",
        "Die Lieferung ist bereits versiegelt." to "محموله از قبل پلمب شده است.",
    ), "cloze"),
    GrammarTopicUi(14402L, "C1", "بازنویسی یادداشت سیاستی",
        "ترکیب فعل سبک و اسم معمولاً لحن اداری می‌سازد. ساده‌سازی با فعل دقیق و تقسیم وابسته‌های طولانی انجام می‌شود. فاعل، شرط، دامنهٔ تصمیم و درجهٔ قطعیت را پیش و پس از بازنویسی تطبیق بده.", listOf(
        "Der Rat nimmt zu dem Entwurf Stellung. → Der Rat äußert sich zum Entwurf." to "شورا دربارهٔ پیش‌نویس نظر رسمی می‌دهد. ← شورا دربارهٔ پیش‌نویس اظهار نظر می‌کند.",
        "Die Umsetzung des im Ausschuss beratenen Antrags beginnt im Herbst." to "اجرای پیشنهادی که در کمیته بررسی شد، پاییز آغاز می‌شود.",
        "Eine Änderung kommt in Betracht. → Eine Änderung ist eine Möglichkeit." to "تغییر در دست بررسی است. ← تغییر یکی از گزینه‌هاست.",
        "Der unter Vorbehalt gebilligte Beschluss ist noch nicht endgültig." to "مصوبه‌ای که با قید و شرط تأیید شد هنوز قطعی نیست.",
    ), "cloze"),
    GrammarTopicUi(14502L, "C2", "معادل بافتی و جبران فرهنگی",
        "قبل از برگردان اصطلاح، مشخص کن که جمله چه کارکردی دارد، چه کسی آن را می‌گوید و برای چه مخاطبی. اگر اصطلاح لفظی همین تأثیر را نمی‌دهد، معادلِ کارکردی یا توضیحی کوتاه انتخاب کن و میزان قطعیت را حفظ کن.", listOf(
        "Wir sollten die Sache auf den Punkt bringen. → Wir sollten das Wesentliche klar sagen." to "باید سر اصل مطلب برویم. ← باید جان کلام را روشن بگوییم.",
        "Das greift zu kurz, wenn die Vorbedingungen unberücksichtigt bleiben." to "اگر پیش‌شرط‌ها نادیده بمانند، این تحلیل جنبه‌های مهمی را از قلم می‌اندازد.",
        "Die Kritik war deutlich, aber nicht herablassend." to "انتقاد صریح بود، اما لحن تحقیرآمیز نداشت.",
        "Die Sprecherin nennt eine mögliche Folge, keine bereits eingetretene Entwicklung." to "گوینده یک پیامد احتمالی را مطرح می‌کند؛ اتفاقی را که از قبل افتاده گزارش نمی‌کند.",
    ), "sentenceBuild"),
)

internal val workshopReadings = listOf(
    ReadingStoryUi(12104L, "A2", "Am Schalter", "پشت باجه", listOf(
        "Darya liest die Nachricht der Stadt. Für ihren Termin braucht sie ein Formular und einen Ausweis." to "دریا پیام شهرداری را می‌خواند. برای وقتش یک فرم و کارت شناسایی لازم دارد.",
        "Am Schalter gibt die Mitarbeiterin ihr das Formular. Darya schreibt die neue Adresse auf." to "کارمند پشت باجه فرم را به او می‌دهد. دریا نشانی تازه را می‌نویسد.",
        "Die Mitarbeiterin sieht den Ausweis und gibt ihn Darya zurück." to "کارمند کارت شناسایی را نگاه می‌کند و آن را به دریا پس می‌دهد.",
        "Zum Schluss bekommt Darya eine Bestätigung. Sie kontrolliert ihren Namen, bevor sie geht." to "در پایان دریا تأییدیه می‌گیرد. قبل از رفتن نامش را بررسی می‌کند.",
    )),
    ReadingStoryUi(12106L, "A2", "Ein Termin in der Praxis", "یک وقت در مطب", listOf(
        "Laleh fühlt sich seit Montag nicht wohl. Am Dienstagmorgen ruft ihr Bruder in der Praxis an, weil sie ihn darum gebeten hat." to "لاله از دوشنبه حال خوبی ندارد. برادرش سه‌شنبه صبح به درخواست او به مطب زنگ می‌زند.",
        "Der Mitarbeiter fragt, ob Laleh heute um elf Uhr kommen kann. Um diese Zeit ist sie in einem Kurs." to "کارمند می‌پرسد آیا لاله امروز می‌تواند ساعت یازده بیاید. او آن موقع سر کلاس است.",
        "Die Praxis bietet ihr einen Termin am Mittwoch um acht Uhr an. Am Empfang soll Laleh ihren Namen nennen." to "مطب چهارشنبه ساعت هشت را پیشنهاد می‌دهد. لاله باید نامش را به پذیرش بگوید.",
        "Ihr Bruder schreibt den Termin auf und schickt ihr eine Nachricht. Er bittet sie, die Uhrzeit noch einmal zu prüfen." to "برادرش وقت را یادداشت می‌کند و برای او پیام می‌فرستد. از او می‌خواهد ساعت را یک بار دیگر بررسی کند.",
    )),
    ReadingStoryUi(12107L, "A2", "Drei Jacken für eine Reise", "سه کاپشن برای یک سفر", listOf(
        "Nika sucht eine Jacke für ihre Reise. Im Laden probiert sie eine rote, eine blaue und eine grüne Jacke an." to "نیکا برای سفرش دنبال کاپشن می‌گردد. در فروشگاه یک کاپشن قرمز، یک آبی و یک سبز پرو می‌کند.",
        "Die rote Jacke ist warm, aber die Ärmel sind zu kurz. Die grüne ist am teuersten und passt ihr nicht gut." to "کاپشن قرمز گرم است، اما آستین‌هایش بیش از حد کوتاه‌اند. سبز از همه گران‌تر است و خوب اندازه‌اش نیست.",
        "Die blaue Jacke ist fast so warm wie die rote. Sie ist aber leichter und passt besser." to "کاپشن آبی تقریباً به گرمی قرمز است، ولی سبک‌تر است و بهتر اندازه‌اش می‌شود.",
        "Nika nimmt die blaue Jacke, obwohl die rote im Angebot ist. Sie braucht eine Jacke, die gut in ihren Rucksack passt." to "نیکا کاپشن آبی را برمی‌دارد، با اینکه قرمز تخفیف خورده است. او کاپشنی لازم دارد که خوب در کوله‌پشتی‌اش جا شود.",
    )),
    ReadingStoryUi(12108L, "A2", "Der Weg über Brühl", "مسیر از راه برول", listOf(
        "Auf der Anzeige steht: Der Zug nach Bonn hat zwanzig Minuten Verspätung. Amir muss um elf Uhr am Bonner Hauptbahnhof sein." to "روی تابلو نوشته است: قطار بن بیست دقیقه تأخیر دارد. امیر باید ساعت یازده در ایستگاه مرکزی بن باشد.",
        "Am Schalter hört er von einer anderen Verbindung. Er kann zuerst den Bus nach Brühl nehmen und dort in einen Zug umsteigen." to "در باجه از یک مسیر دیگر باخبر می‌شود. می‌تواند اول با اتوبوس به برول برود و آنجا سوار قطار دیگری شود.",
        "Der Bus fährt um zehn Uhr vor dem Bahnhof ab. Deshalb geht Amir sofort zum Ausgang und sucht die Haltestelle." to "اتوبوس ساعت ده از جلوی ایستگاه قطار حرکت می‌کند. برای همین امیر فوراً به خروجی می‌رود و دنبال ایستگاه اتوبوس می‌گردد.",
        "Er schreibt an seine Freundin: Ich komme über Brühl, weil mein Zug zu spät ist. Ich bin voraussichtlich kurz vor elf in Bonn." to "به دوستش می‌نویسد: از راه برول می‌آیم چون قطارم تأخیر دارد. احتمالاً کمی پیش از یازده در بن هستم.",
    )),
    ReadingStoryUi(12109L, "A2", "Salat für sechs Gäste", "سالاد برای شش مهمان", listOf(
        "Für die Feier kommen sechs Freunde. Nils und Ada schreiben auf, was sie einkaufen müssen." to "شش دوست به مهمانی می‌آیند. نیلس و آدا چیزهایی را که باید بخرند یادداشت می‌کنند.",
        "Zuerst waschen sie das Gemüse. Ada schneidet die Gurke und Nils teilt die Tomaten in kleine Stücke." to "اول سبزیجات را می‌شویند. آدا خیار را می‌برد و نیلس گوجه‌ها را به تکه‌های کوچک تقسیم می‌کند.",
        "Danach mischen sie zwei Esslöffel Öl, Zitronensaft und eine Prise Salz. Die Mischung kommt über den Salat." to "بعد دو قاشق غذاخوری روغن، آب‌لیمو و کمی نمک را مخلوط می‌کنند. مخلوط را روی سالاد می‌ریزند.",
        "Die Gäste stellen vor dem Essen Gläser und Teller auf den Tisch. Für das Wasser steht ein Krug bereit." to "مهمان‌ها قبل از غذا لیوان‌ها و بشقاب‌ها را روی میز می‌گذارند. یک پارچ برای آب آماده است.",
    )),
    ReadingStoryUi(12110L, "A2", "Eine Stunde zum Nachholen", "یک جلسهٔ جبرانی", listOf(
        "Nora konnte am Dienstag nicht zum Kurs kommen. Sie schreibt der Lehrerin eine Nachricht und fragt nach den Aufgaben." to "نورا نتوانست سه‌شنبه به کلاس بیاید. به معلم پیام می‌دهد و دربارهٔ تکلیف‌ها می‌پرسد.",
        "Die Lehrerin antwortet, dass der Kurs am Freitag eine Aufgabe gemeinsam bearbeitet. Nora soll das Blatt vorher lesen." to "معلم پاسخ می‌دهد که کلاس جمعه یک تمرین را گروهی انجام می‌دهد. نورا باید از قبل کاربرگ را بخواند.",
        "Wenn Nora Fragen hat, kann sie am Donnerstag für eine halbe Stunde in die Schule kommen." to "اگر نورا سؤالی دارد، می‌تواند پنج‌شنبه نیم ساعت به آموزشگاه بیاید.",
        "Nora bestätigt den Termin und bittet um die Nummer des Kursraums. Den Raum kennt sie noch nicht." to "نورا قرار را تأیید می‌کند و شمارهٔ اتاق کلاس را می‌پرسد. هنوز آن اتاق را نمی‌شناسد.",
    )),
    ReadingStoryUi(12111L, "A2", "Ein Zimmer für eine Nacht mehr", "اتاقی برای یک شب بیشتر", listOf(
        "Sina hat ein Zimmer von Freitag bis Sonntag gebucht. Am Sonntag fährt sein Zug wegen Bauarbeiten nicht." to "سینا از جمعه تا یکشنبه اتاق رزرو کرده است. قطار او یکشنبه به‌خاطر کارهای عمرانی حرکت نمی‌کند.",
        "Er fragt an der Rezeption, ob er eine Nacht länger bleiben könnte. In seinem Zimmer bleibt am Sonntag Platz." to "از پذیرش می‌پرسد آیا می‌تواند یک شب بیشتر بماند. اتاق خودش برای یکشنبه هم آزاد است.",
        "Für die zusätzliche Nacht bezahlt er sechzig Euro. Das Frühstück ist im Preis nicht enthalten." to "برای شب اضافه شصت یورو می‌پردازد. صبحانه در این مبلغ حساب نشده است.",
        "Er bittet um eine neue Bestätigung und liest das Abreisedatum noch einmal: Montag, der zwölfte Juli." to "تأییدیهٔ تازه‌ای می‌خواهد و دوباره تاریخ رفتن را می‌خواند: دوشنبه دوازدهم ژوئیه.",
    )),
    ReadingStoryUi(12112L, "A2", "Eine Nachricht an die Hausverwaltung", "یک پیام به مدیریت ساختمان", listOf(
        "Seit drei Tagen ist das Licht im Treppenhaus kaputt. Ada möchte die Hausverwaltung darüber informieren." to "چراغ راه‌پله سه روز است خراب است. آدا می‌خواهد مدیریت ساختمان را در جریان بگذارد.",
        "Sie fragt zunächst ihren Nachbarn. Er sagt, dass nur die Lampe zwischen dem zweiten und dritten Stock nicht funktioniert." to "اول از همسایه‌اش می‌پرسد. او می‌گوید فقط چراغ بین طبقهٔ دوم و سوم کار نمی‌کند.",
        "Ada nennt in ihrer E-Mail die Adresse und die genaue Stelle. Sie bittet um eine Rückmeldung, weil die Hausnummer auf dem Eingangsschild schlecht zu lesen ist." to "آدا در ایمیل نشانی و محل دقیق را می‌نویسد. چون شمارهٔ ساختمان روی تابلوی ورودی به‌سختی خوانده می‌شود، درخواست می‌کند به او خبر بدهند.",
        "Am nächsten Morgen antwortet die Verwaltung, dass jemand am Donnerstag kommt. Ada informiert ihren Nachbarn." to "صبح بعد، مدیریت پاسخ می‌دهد که کسی پنج‌شنبه می‌آید. آدا به همسایه‌اش خبر می‌دهد.",
    )),
    ReadingStoryUi(12203L, "B1", "Eine passende Stelle", "یک شغل مناسب", listOf(
        "Samira entdeckt eine Stelle, die sich mit ihrem Abendkurs vereinbaren lässt." to "سمیرا شغلی پیدا می‌کند که با کلاس عصرش هماهنگ می‌شود.",
        "Die Firma sucht jemanden, der schon mit Kunden gearbeitet hat." to "شرکت دنبال کسی است که قبلاً با مشتریان کار کرده باشد.",
        "Samira ergänzt ihren Lebenslauf um ein Beispiel aus der Zeit im Laden." to "سمیرا مثالی از زمان کارش در فروشگاه به رزومه اضافه می‌کند.",
        "In ihrer Nachricht fragt sie nach den genauen Arbeitszeiten. Die Anzeige nennt nur die Zahl der Wochenstunden." to "در پیامش دربارهٔ ساعت دقیق کار می‌پرسد. آگهی فقط تعداد ساعت‌های هفتگی را آورده است.",
    )),
    ReadingStoryUi(12303L, "B2", "Vom Wareneingang bis zur Freigabe", "از ورود کالا تا تأیید نهایی", listOf(
        "Jede Lieferung wird zuerst am Tor registriert. Danach vergleicht ein Mitarbeiter Stückzahl und Lieferschein." to "هر محموله ابتدا در ورودی ثبت می‌شود. سپس کارمندی تعداد قطعات را با برگهٔ تحویل مقایسه می‌کند.",
        "Bauteile mit sichtbaren Schäden werden vom Rest getrennt und gekennzeichnet." to "قطعات دارای آسیب قابل مشاهده از بقیه جدا و علامت‌گذاری می‌شوند.",
        "Die übrigen Teile sind noch nicht freigegeben. Eine Stichprobe muss im Prüfbereich untersucht werden." to "بقیهٔ قطعات هنوز تأیید نشده‌اند. نمونه‌ای از آن‌ها باید در بخش آزمون بررسی شود.",
        "Liegen alle Protokolle vor, kann die Schichtleitung das Material für die Montage freigeben." to "وقتی همهٔ گزارش‌ها حاضر باشند، سرپرست شیفت می‌تواند مصرف قطعات در مونتاژ را تأیید کند.",
    )),
    ReadingStoryUi(12402L, "C1", "Ein Weg zur Haltestelle", "راهی تا ایستگاه", listOf(
        "Die Verwaltung schlägt vor, eine Rampe zur Haltestelle zu bauen. Der Ausschuss hat über den Standort noch nicht entschieden." to "اداره پیشنهاد می‌کند رمپی تا ایستگاه ساخته شود. کمیته هنوز دربارهٔ محل آن تصمیم نگرفته است.",
        "Im internen Entwurf heißt es, die Maßnahmen zur Verbesserung der barrierefreien Erreichbarkeit seien in die Wege geleitet worden." to "در پیش‌نویس داخلی آمده است که اقدامات برای بهبود دسترسی بدون مانع آغاز شده‌اند.",
        "Diese Form erweckt den Eindruck, dass der Bau bereits angelaufen ist. Bisher sind jedoch nur zwei Standorte geprüft worden." to "این صورت‌بندی این تصور را ایجاد می‌کند که ساخت از قبل آغاز شده است. اما تا به حال فقط دو محل بررسی شده‌اند.",
        "Die öffentliche Mitteilung nennt daher den Vorschlag und den noch ausstehenden Beschluss getrennt." to "بنابراین اطلاعیهٔ عمومی پیشنهاد و تصمیمی را که هنوز گرفته نشده جداگانه بیان می‌کند.",
    )),
    ReadingStoryUi(12502L, "C2", "Zwei Fassungen für einen Bericht", "دو نسخه برای یک گزارش", listOf(
        "Der Rohtext beginnt mit einer Anspielung auf ein Sprichwort, das im Zieltext kaum jemand kennen würde." to "متن خام با اشاره به ضرب‌المثلی آغاز می‌شود که بعید است کسی از مخاطبان متن مقصد آن را بشناسد.",
        "Die Übersetzerin fasst die Wirkung zunächst zusammen: Der Autor bittet höflich darum, eine übereilte Zusage zu vermeiden." to "مترجم اول کارکرد جمله را خلاصه می‌کند. نویسنده مؤدبانه درخواست می‌کند از دادن قول شتاب‌زده خودداری شود.",
        "Für eine Informationsbroschüre schreibt sie die Bitte ausdrücklich aus. In einer Glosse wählt sie dagegen eine vertraute Wendung aus der Zielsprache." to "برای یک بروشور اطلاع‌رسانی درخواست را صریح می‌نویسد. در یادداشت طنزآمیز در مقابل از تعبیری آشنا در زبان مقصد استفاده می‌کند.",
        "In beiden Fassungen bleibt erkennbar, dass sich der Autor gegen Eile wendet und nicht gegen eine Zusage an sich." to "در هر دو نسخه روشن می‌ماند که نویسنده با عجله مخالف است و با اصل قول‌دادن مخالفتی ندارد.",
    )),
)

internal val workshopListening = listOf(
    AudioSongOrPodcastUi(13105L, "گفت‌وگو", "A2", "Welche Unterlagen fehlen?", "واژه‌بان · TTS", listOf(
        "Haben Sie Ihren Ausweis dabei?" to "کارت شناسایی‌تان را همراه دارید؟",
        "Ja, hier ist das Original. Soll ich es Ihnen geben?" to "بله، اصل مدرک اینجاست. به شما بدهم؟",
        "Zeigen Sie ihn mir bitte kurz. Die Kopie genügt uns für die Unterlagen." to "لطفاً یک لحظه نشانم بدهید. برای پرونده کپی کافی است.",
        "Soll ich die Kopie hier auf den Tisch legen?" to "کپی را روی همین میز بگذارم؟",
    ), lyricsBlankWord = "Original", titleFa = "کدام مدرک کم است؟"),
    AudioSongOrPodcastUi(13106L, "گفت‌وگو", "A2", "Kann ich den Termin verschieben?", "واژه‌بان · TTS", listOf(
        "Guten Morgen. Ich habe morgen um zehn Uhr einen Termin. Kann ich ihn verschieben?" to "صبح بخیر. فردا ساعت ده وقت دارم. می‌توانم آن را جابه‌جا کنم؟",
        "Ja. Können Sie am Donnerstag um elf Uhr kommen?" to "بله. می‌توانید پنج‌شنبه ساعت یازده بیایید؟",
        "Das passt. Soll ich mich zuerst am Empfang melden?" to "مناسب است. اول باید حضورم را به پذیرش اطلاع بدهم؟",
        "Ja. Nennen Sie dort bitte Ihren Namen und die Uhrzeit." to "بله. لطفاً آنجا نامتان و ساعت مراجعه را بگویید.",
    ), lyricsBlankWord = "Donnerstag", titleFa = "می‌توانم وقتم را جابه‌جا کنم؟"),
    AudioSongOrPodcastUi(13107L, "گفت‌وگو", "A2", "Welche Jacke passt besser?", "واژه‌بان · TTS", listOf(
        "Wie finden Sie die schwarze Jacke?" to "نظرتان دربارهٔ کاپشن مشکی چیست؟",
        "Sie ist bequem, aber die Ärmel sind mir zu lang." to "راحت است، اما آستین‌هایش برایم خیلی بلندند.",
        "Probieren Sie diese Jacke an. Sie ist etwas leichter und hat kürzere Ärmel." to "این کاپشن را امتحان کنید. کمی سبک‌تر است و آستین‌های کوتاه‌تری دارد.",
        "Die zweite passt besser. Wenn beide gleich viel kosten, nehme ich diese." to "دومی بهتر اندازه‌ام است. اگر هر دو هم‌قیمت‌اند، این را برمی‌دارم.",
    ), lyricsBlankWord = "leichter", titleFa = "کدام کاپشن بهتر اندازه است؟"),
    AudioSongOrPodcastUi(13108L, "گفت‌وگو", "A2", "Wo hält der Ersatzbus?", "واژه‌بان · TTS", listOf(
        "Der Zug fällt aus. Gibt es einen Ersatzbus?" to "قطار لغو شده است. اتوبوس جایگزین هست؟",
        "Ja, er hält vor dem Ausgang an der Bahnhofstraße." to "بله، در خیابان ایستگاه، جلوی خروجی توقف می‌کند.",
        "Wann fährt er ab? Ich muss um zwölf in der Stadtbibliothek sein." to "چه ساعتی حرکت می‌کند؟ باید ساعت دوازده در کتابخانهٔ شهر باشم.",
        "Um Viertel nach elf. Steigen Sie am Rathaus aus, weil das näher an der Bibliothek ist." to "یازده و ربع. نزدیک شهرداری پیاده شوید چون به کتابخانه نزدیک‌تر است.",
    ), lyricsBlankWord = "Ausgang", titleFa = "اتوبوس جایگزین کجا می‌ایستد؟"),
    AudioSongOrPodcastUi(13109L, "گفت‌وگو", "A2", "Was kommt zuerst in die Schüssel?", "واژه‌بان · TTS", listOf(
        "Was kommt zuerst in die Schüssel?" to "اول چه چیزی در کاسه می‌ریزیم؟",
        "Legt zuerst die Tomaten und die Gurke hinein." to "اول گوجه‌ها و خیار را داخلش بگذارید.",
        "Und wann geben wir den Zitronensaft dazu?" to "و کی آب‌لیمو را اضافه می‌کنیم؟",
        "Mischt ihn mit dem Öl und gebt die Mischung danach zum Gemüse." to "آن را با روغن مخلوط کنید و بعد مخلوط را به سبزیجات اضافه کنید.",
    ), lyricsBlankWord = "Zitronensaft", titleFa = "اول چه چیزی در کاسه می‌ریزیم؟"),
    AudioSongOrPodcastUi(13110L, "گفت‌وگو", "A2", "Wann kann ich die Stunde nachholen?", "واژه‌بان · TTS", listOf(
        "Ich konnte gestern nicht zur Stunde kommen. Kann ich sie nachholen?" to "دیروز نتوانستم به کلاس بیایم. می‌توانم آن را جبران کنم؟",
        "Ja, am Donnerstag gibt es um drei eine kurze Ersatzstunde." to "بله، پنج‌شنبه ساعت سه یک جلسهٔ کوتاه جبرانی برگزار می‌شود.",
        "Soll ich das Arbeitsblatt mitbringen?" to "کاربرگ را همراه بیاورم؟",
        "Ja. Lesen Sie bitte die erste Aufgabe, bevor Sie kommen." to "بله. لطفاً قبل از آمدن سؤال اول را بخوانید.",
    ), lyricsBlankWord = "Donnerstag", titleFa = "چه زمانی می‌توانم جلسه را جبران کنم؟"),
    AudioSongOrPodcastUi(13111L, "گفت‌وگو", "A2", "Ein Zimmer zum Hof", "واژه‌بان · TTS", listOf(
        "Könnten Sie uns ein ruhigeres Zimmer geben?" to "ممکن است اتاق آرام‌تری به ما بدهید؟",
        "Ab morgen ist ein Zimmer zum Innenhof frei." to "از فردا اتاقی رو به حیاط داخلی خالی است.",
        "Bleibt der Preis für das Zimmer gleich?" to "آیا قیمت اتاق همان می‌ماند؟",
        "Ja. Wir schreiben Ihnen die neue Zimmernummer auf." to "بله. شمارهٔ اتاق تازه را برایتان می‌نویسیم.",
    ), lyricsBlankWord = "Innenhof", titleFa = "اتاقی رو به حیاط"),
    AudioSongOrPodcastUi(13112L, "گفت‌وگو", "A2", "Es tropft in der Küche", "واژه‌بان · TTS", listOf(
        "Guten Tag. Seit gestern tropft der Wasserhahn in meiner Küche." to "سلام. از دیروز شیر آب آشپزخانه‌ام چکه می‌کند.",
        "Können Sie mir Ihre Hausnummer und die Etage nennen?" to "می‌توانید شمارهٔ ساختمان و طبقه را به من بگویید؟",
        "Hausnummer fünfzehn, zweite Etage, Wohnung links." to "ساختمان شمارهٔ پانزده، طبقهٔ دوم، واحد سمت چپ.",
        "Danke, der Hausmeister kann am Freitag um neun kommen." to "متشکرم. سرایدار می‌تواند جمعه ساعت نه بیاید.",
    ), lyricsBlankWord = "Freitag", titleFa = "شیر آب آشپزخانه چکه می‌کند"),
    AudioSongOrPodcastUi(13203L, "گفت‌وگو", "B1", "Was gehört in die Bewerbung?", "واژه‌بان · TTS", listOf(
        "In der Anzeige steht, dass ein Anschreiben und ein Lebenslauf genügen." to "در آگهی نوشته یک نامهٔ درخواست و یک رزومه کافی است.",
        "Soll ich trotzdem Zeugnisse mitschicken?" to "با این حال گواهی‌نامه‌هایم را هم بفرستم؟",
        "Füge die Unterlagen bei, die ausdrücklich verlangt werden." to "مدارکی را پیوست کن که صریحاً خواسته شده‌اند.",
        "Dann kann ich die Zeugnisse zum Gespräch mitbringen." to "پس می‌توانم گواهی‌نامه‌ها را برای مصاحبه بیاورم.",
    ), lyricsBlankWord = "Anschreiben", titleFa = "چه چیزی در درخواست کار می‌آید؟"),
    AudioSongOrPodcastUi(13303L, "گفت‌وگو", "B2", "Die Palette vor der Endfreigabe", "واژه‌بان · TTS", listOf(
        "Ist die Palette schon für den Versand freigegeben?" to "پالت برای ارسال تأیید شده است؟",
        "Noch nicht. Die Etiketten sind gedruckt, aber das Protokoll fehlt." to "هنوز نه. برچسب‌ها چاپ شده‌اند، اما گزارش آزمون آماده نیست.",
        "Dann muss die Palette bis zur Freigabe im Prüfbereich bleiben." to "پس پالت باید تا زمان تأیید در بخش آزمون بماند.",
        "Ich informiere die Schichtleitung, sobald das Protokoll vorliegt." to "به‌محض آماده‌شدن گزارش، سرپرست شیفت را خبر می‌کنم.",
    ), lyricsBlankWord = "Protokoll", titleFa = "پالت پیش از تأیید نهایی"),
    AudioSongOrPodcastUi(13403L, "گفت‌وگو", "C1", "Vor der öffentlichen Mitteilung", "واژه‌بان · TTS", listOf(
        "Im Entwurf steht: Die Maßnahme wird in Kürze umgesetzt." to "در پیش‌نویس نوشته طرح به‌زودی اجرا می‌شود.",
        "Aber der Standort ist doch noch offen." to "اما محل اجرای طرح هنوز مشخص نشده است.",
        "Dann schreiben wir, dass die Stadt zwei Standorte prüft." to "پس می‌نویسیم که شهرداری در حال بررسی دو محل است.",
        "Und wir sagen dazu, dass der Ausschuss erst im Mai entscheidet." to "و اضافه می‌کنیم که کمیته تازه در ماه مه تصمیم می‌گیرد.",
    ), lyricsBlankWord = "Standort", titleFa = "پیش از اطلاع‌رسانی عمومی"),
    AudioSongOrPodcastUi(13503L, "گفت‌وگو", "C2", "Was darf bei der Übersetzung wechseln?", "واژه‌بان · TTS", listOf(
        "Den Ausdruck kann man wörtlich übertragen, aber der Ton wäre dann viel schärfer." to "می‌شود عبارت را لفظی ترجمه کرد، اما آن وقت لحن خیلی تندتر می‌شود.",
        "Wie hört es sich an, wenn wir denselben Einwand als höfliche Rückfrage formulieren?" to "اگر همان اعتراض را به‌صورت پرسشی مؤدبانه بیان کنیم، چطور به گوش می‌رسد؟",
        "Dann bleibt die Beziehung zwischen den Beteiligten erhalten. Aber wir dürfen die Warnung nicht abschwächen." to "این‌طوری نوع رابطهٔ افراد حفظ می‌شود، اما نباید هشدار را ضعیف کنیم.",
        "Gut, den Zeitpunkt und die Folgen nennen wir in beiden Fassungen ausdrücklich." to "خوب است. زمان و پیامدها را در هر دو نسخه صریح می‌گوییم.",
    ), lyricsBlankWord = "Ton", titleFa = "در ترجمه چه چیزی می‌تواند عوض شود؟"),
)
