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
