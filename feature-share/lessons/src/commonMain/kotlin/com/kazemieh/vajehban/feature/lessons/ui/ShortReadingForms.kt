package com.kazemieh.vajehban.feature.lessons.ui

data class ShortReadingForm(
    val id: String,
    val series: String,
    val level: String,
    val number: Int,
    val items: List<OfficialExamItemUi>,
)

private val readingFormsSource = """
    @goethe-a1-1|Goethe-Zertifikat A1|A1|1
    Heute ist der Obststand von acht bis zwölf Uhr geöffnet. Äpfel kosten zwei Euro pro Kilo. Bitte bezahlen Sie bar.
    Was kann man am Stand kaufen?|Äpfel|Schuhe|Fahrkarten|در غرفه سیب می‌فروشند.
    Wann kann man dort einkaufen?|um neun Uhr|um sieben Uhr|um dreizehn Uhr|ساعت نه در بازهٔ ساعت هشت تا دوازده است.
    Wie kann man bezahlen?|bar|nur mit Karte|mit einer Fahrkarte|«bar» یعنی نقدی.
    @goethe-a1-2|Goethe-Zertifikat A1|A1|2
    Hallo Rosa, ich warte vor der Sporthalle. Das Training beginnt um halb sechs. Bitte bring auch meine blaue Flasche mit. Bis gleich, Jonas
    Wer schreibt die Nachricht?|Jonas|Rosa|der Trainer|نام فرستنده در پایان پیام آمده است.
    Wo wartet die Person?|vor der Sporthalle|in der Bibliothek|am Bahnhof|فرستنده جلوی سالن ورزش منتظر است.
    Was soll Rosa bringen?|eine blaue Flasche|rote Schuhe|ein Handtuch|از رزا خواسته بطری آبی را بیاورد.
    @goethe-a1-3|Goethe-Zertifikat A1|A1|3
    Aushang im Haus: Am Donnerstag kommt der Hausmeister. Er repariert die Lampe neben der Haustür. Fahrräder gehören bis dahin in den Hof.
    Wann kommt der Hausmeister?|am Donnerstag|am Dienstag|am Sonntag|زمان مراجعه پنجشنبه است.
    Was repariert er?|die Lampe|das Fahrrad|die Haustür|قرار است چراغ کنار در ورودی را تعمیر کند.
    Wohin sollen die Fahrräder?|in den Hof|in das Treppenhaus|in die Küche|در اطلاعیه خواسته شده دوچرخه‌ها در حیاط باشند.
    @goethe-a2-1|Goethe-Zertifikat A2|A2|1
    Der Paketladen ist diese Woche vormittags geöffnet. Pakete, die am Freitag abgegeben werden, gehen erst am Montag weiter. Bitte bringen Sie für die Abholung Ihren Ausweis mit.
    Zu welcher Tageszeit kann man diese Woche kommen?|vormittags|nachmittags|nach Mitternacht|ساعت کاری این هفته پیش از ظهر است.
    Wann wird ein am Freitag abgegebenes Paket weitergeschickt?|am Montag|noch am Freitag|am Samstag|ارسالِ بستهٔ جمعه تا دوشنبه انجام نمی‌شود.
    Was muss man zur Abholung mitbringen?|einen Ausweis|eine Briefmarke|eine Tasche|برای تحویل گرفتن بسته کارت شناسایی لازم است.
    @goethe-a2-2|Goethe-Zertifikat A2|A2|2
    Hallo Yara, ich habe für Sonntag zwei Karten gekauft. Die Führung beginnt um zehn am Haupteingang. Wenn du den Bus um neun verpasst, ruf mich an. Dann kann ich dich mit dem Auto abholen.
    Was hat die Person schon erledigt?|Sie hat die Karten gekauft.|Sie hat Yara mit dem Auto abgeholt.|Sie hat den Bus gebucht.|خرید بلیت انجام شده است.
    Wo beginnt die Führung?|am Haupteingang|an der Bushaltestelle|am Parkplatz|محل شروع بازدید ورودی اصلی است.
    Wann soll Yara anrufen?|wenn sie den Bus verpasst|wenn sie keine Karte hat|wenn sie im Auto sitzt|در صورت از دست دادن اتوبوس باید تماس بگیرد.
    @goethe-a2-3|Goethe-Zertifikat A2|A2|3
    Wer im Gartenkurs mitmachen möchte, schreibt bis Mittwoch eine kurze Nachricht an die Kursleitung. Werkzeuge gibt es vor Ort. Für Samstag bitten wir alle, feste Schuhe zu tragen.
    Was soll man vor dem Kurs tun?|der Kursleitung schreiben|Werkzeuge kaufen|den Garten besuchen|اول باید تا چهارشنبه به مسئول دوره پیام داد.
    Was steht im Kurs zur Verfügung?|Werkzeuge|feste Schuhe|ein Mittagessen|ابزارها در محل دوره فراهم‌اند.
    Was sollen Teilnehmende anziehen?|feste Schuhe|einen Anzug|neue Handschuhe|در اطلاعیه کفش محکم خواسته شده است.
    @goethe-b1-1|Goethe-Zertifikat B1|B1|1
    Der Kunstverein möchte das Programm für das nächste Halbjahr ändern. Die Malkurse bleiben, doch die offene Werkstatt wird vom Dienstag auf den Samstag verlegt. Wer bereits für Dienstag bezahlt hat, kann ohne weitere Gebühr umbuchen.
    Was bleibt unverändert?|Die Malkurse bleiben im Programm.|Die Werkstatt bleibt am Dienstag.|Alle Kurse werden teurer.|کلاس‌های نقاشی در برنامه می‌مانند.
    Wann findet die offene Werkstatt künftig statt?|am Samstag|am Dienstag|am Sonntag|کارگاه آزاد از سه‌شنبه به شنبه منتقل می‌شود.
    Was können bisherige Kundinnen und Kunden tun?|kostenlos umbuchen|nur neue Karten kaufen|nur persönlich teilnehmen|کسانی که قبلاً هزینه داده‌اند برای تغییر نوبت پول اضافه نمی‌پردازند.
    @goethe-b1-2|Goethe-Zertifikat B1|B1|2
    Nach der Sanierung öffnet das Freibad am ersten Juniwochenende. Das Becken für kleine Kinder darf jedoch erst später benutzt werden, da die Abnahme noch aussteht. Familien erfahren den aktuellen Stand am Eingang und auf der Webseite.
    Was passiert am ersten Juniwochenende?|Das Freibad öffnet wieder.|Das Kinderbecken wird abgenommen.|Die Sanierung beginnt.|بازگشایی استخر روباز اعلام شده است.
    Warum bleibt das Kinderbecken zunächst gesperrt?|Es ist noch nicht offiziell abgenommen.|Es gibt keine Familienkarten.|Der Eingang ist geschlossen.|بازرسی و تحویل رسمی استخر کودکان هنوز انجام نشده است.
    Wo gibt es neue Informationen?|auf der Webseite und am Eingang|nur im Rathaus|in der Sporthalle|دو محل اطلاع‌رسانی وب و ورودی هستند.
    @goethe-b1-3|Goethe-Zertifikat B1|B1|3
    Der Lesekreis tauscht nächsten Monat die Reihenfolge der Bücher. Der historische Roman kommt später dran, weil noch nicht genug Exemplare verfügbar sind. Wer den Roman schon ausgeliehen hat, darf ihn bis zum neuen Termin behalten.
    Warum ändert sich die Reihenfolge?|Es fehlen Exemplare des Romans.|Der Lesekreis verliert seinen Raum.|Der Roman ist zu schwer.|برای رمان نسخهٔ کافی موجود نیست.
    Was gilt für bereits ausgeliehene Exemplare?|Sie dürfen bis zum neuen Termin behalten werden.|Sie müssen sofort verkauft werden.|Sie müssen am selben Tag zurückgegeben werden.|مدت نگهداری نسخه‌های امانتی تا زمان تازه ادامه دارد.
    Was wird im Text nicht geändert?|die Fortsetzung des Lesekreises|die Buchreihenfolge|der Termin für den historischen Roman|اطلاعیه دربارهٔ جابه‌جایی برنامه است و ادامهٔ حلقهٔ خواندن را لغو نمی‌کند.
    @goethe-b2-1|Goethe-Zertifikat B2|B2|1
    Eine Kommune fördert Reparaturcafés zunächst für ein Jahr. Entscheidend ist, ob zusätzliche Haushalte erreicht werden und defekte Dinge tatsächlich länger genutzt werden. Die Anzahl der Beratungen allein gilt deshalb nicht als ausreichendes Erfolgskriterium.
    Was soll über eine mögliche Fortsetzung entscheiden?|Reichweite und längere Nutzung reparierter Dinge|ausschließlich die Anzahl geführter Gespräche|die Gestaltung der Räume|هم دسترسی به خانوارهای بیشتر و هم استفادهٔ طولانی‌تر از وسیله مهم است.
    Welche Einschränkung gilt für die Zahl der Beratungen?|Sie genügt allein nicht zur Bewertung.|Sie darf gar nicht erhoben werden.|Sie entscheidet über die räumliche Planung.|تعداد مشاوره‌ها به‌تنهایی برای سنجش موفقیت کافی نیست.
    Für welche Zeit ist die Förderung zunächst vorgesehen?|für ein Jahr|für drei Jahre|unbefristet|دورهٔ اولیه یک سال است.
    @goethe-b2-2|Goethe-Zertifikat B2|B2|2
    Die geplante Verlängerung der Öffnungszeiten erhielt Zustimmung vom Rat. Sie wird aber erst umgesetzt, wenn genug Personal für die Abendstunden gefunden ist. Bis zu einer gesonderten Mitteilung bleibt der bisherige Zeitplan bestehen.
    Wovon hängt die Änderung ab?|von ausreichend Personal am Abend|von einer neuen Abstimmung über den Vorschlag|von höheren Eintrittspreisen|تغییر مشروط به تأمین نیروی کافی در عصر است.
    Was gilt in der Zwischenzeit?|die bisherige Regelung|sofort der verlängerte Plan|eine vollständige Schließung|تا اطلاع تازه برنامهٔ قبلی برقرار است.
    Welche Entscheidung wurde schon getroffen?|Der Rat hat dem Vorschlag zugestimmt.|Die Stellen sind bereits besetzt.|Die Änderung ist vollständig umgesetzt.|موافقت شورا گرفته شده ولی اجرا هنوز مشروط است.
    @goethe-b2-3|Goethe-Zertifikat B2|B2|3
    Der Verein bietet Leihgeräte an, damit auch Personen ohne eigene Ausrüstung teilnehmen können. Wer bereits ein Gerät ausgeliehen hat, darf es verlängern, sofern keine andere Person darauf wartet. Bei Wartelisten werden die Geräte zum vereinbarten Rückgabetermin weitergegeben.
    Welches Ziel hat das Angebot?|Teilnahme ohne eigene Ausrüstung zu ermöglichen|private Geräte zu verkaufen|die Teilnehmerzahl zu begrenzen|امانت برای فراهم کردن مشارکت افراد بدون وسیله است.
    Wann kann die Ausleihe verlängert werden?|wenn niemand anderes wartet|wenn eine Warteliste besteht|erst nach der Rückgabe an den nächsten Nutzer|تمدید به نبود متقاضی بعدی بستگی دارد.
    Was geschieht bei einer Warteliste?|Das Gerät wird nach der vereinbarten Frist weitergegeben.|Die nächste Person muss ein Gerät kaufen.|Alle Leihfristen werden automatisch verlängert.|با وجود صف، وسیله پس از پایان مهلت مقرر به بعدی می‌رسد.
    @goethe-c1-1|Goethe-Zertifikat C1|C1|1
    Die Stadt meldet, die Zahl der Beschwerden über Baustellen sei zurückgegangen. In derselben Zeit wurde jedoch das Onlineformular mehrfach geändert. Aus den Zahlen allein lässt sich daher nicht ableiten, ob sich die Belastung vor Ort verringert hat.
    Welche Einschränkung nennt der Text?|Die Erfassung der Beschwerden hat sich verändert.|Die Baustellen wurden vollständig geschlossen.|Die Beschwerden wurden ausschließlich am Telefon angenommen.|تغییر فرم ثبت می‌تواند شمار شکایت‌ها را تغییر دهد.
    Welche Aussage lässt sich aus den Zahlen nicht sicher gewinnen?|Die Belastung vor Ort ist gesunken.|Die Stadt hat einen Rückgang gemeldet.|Das Formular wurde im gleichen Zeitraum verändert.|کم‌شدن شکایت، کاهش فشار واقعی را به‌تنهایی اثبات نمی‌کند.
    Wem wird die Meldung zum Rückgang zugeschrieben?|der Stadt|den Bauunternehmen|einer unabhängigen Messstelle|فعل «meldet» گزارش را به شهرداری نسبت می‌دهد.
    @goethe-c1-2|Goethe-Zertifikat C1|C1|2
    Im Ausschuss bestand Einvernehmen darüber, dass der Bahnhof barriereärmer werden sollte. Uneinigkeit herrschte dagegen über die Reihenfolge der Maßnahmen. Ein Änderungsantrag bezog sich deshalb lediglich auf die Umsetzung, nicht auf das Ziel.
    Worüber waren sich die Beteiligten einig?|über das Ziel einer besseren Zugänglichkeit|über die endgültige Reihenfolge|über die Ablehnung jeder Maßnahme|توافق به هدف دسترسی بهتر مربوط بود.
    Worauf bezog sich der Änderungsantrag?|auf die Umsetzung|auf die Aufhebung des Ziels|auf die Wahl neuer Ausschussmitglieder|درخواست اصلاح به ترتیب و شیوهٔ اجرا مربوط است.
    Welche Schlussfolgerung ist mit dem Text vereinbar?|Einigkeit über Ziele schließt Streit über Mittel nicht aus.|Das Vorhaben wurde aufgegeben.|Der Ausschuss hat bereits alle Maßnahmen umgesetzt.|متن هدف مشترک را از اختلاف دربارهٔ اجرا جدا می‌کند.
    @goethe-c1-3|Goethe-Zertifikat C1|C1|3
    Das Team verzeichnete nach Einführung eines Erinnerungsdienstes weniger verpasste Termine. Gleichzeitig war die Wartezeit bis zur Terminvergabe kürzer geworden. Beide Entwicklungen kommen als Erklärung infrage; ihre jeweiligen Beiträge lassen sich anhand der Daten nicht trennen.
    Was ist die Hauptaussage?|Zwei Veränderungen sind als Erklärung denkbar.|Nur der Erinnerungsdienst hatte Wirkung.|Die Wartezeit ist länger geworden.|کوتاه شدن انتظار و سامانهٔ یادآوری هر دو می‌توانند علت باشند.
    Was ging tatsächlich zurück?|die Zahl der verpassten Termine|die Zahl der Beschäftigten|die Menge der verfügbaren Daten|کاهش مشاهده‌شده به قرارهای از دست رفته مربوط است.
    Welche Frage bleibt offen?|Welchen Anteil jede Veränderung hatte.|Ob ein Erinnerungsdienst eingeführt wurde.|Ob sich die Wartezeit überhaupt verändert hat.|از داده‌ها نمی‌توان سهم هر عامل را جدا کرد.
    @goethe-c2-1|Goethe-Zertifikat C2|C2|1
    Eine Kulturkritikerin nennt das Stück „außerordentlich bequem“. Im nächsten Absatz schreibt sie, das Publikum müsse keine einzige Gewissheit in Frage stellen. Das Lob gilt damit allenfalls dem störungsfreien Ablauf, während es den künstlerischen Anspruch gerade bezweifelt.
    Wie verwendet die Kritikerin „bequem“?|als scheinbares Lob mit kritischer Nebenbedeutung|als Beschreibung des Sitzmöbels|als Beleg für den großen künstlerischen Mut|ظاهر تعبیر مثبت است، ولی به نبود چالش فکری طعنه می‌زند.
    Was wirft sie dem Stück nahegelegt vor?|Es konfrontiert das Publikum mit keiner echten Irritation.|Es überfordert alle Zuschauer mit Fragen.|Es beginnt zu spät.|عبارت دربارهٔ زیر سؤال نرفتن یقین‌های مخاطبان است.
    Welche Trennung macht der letzte Satz?|zwischen reibungslosem Ablauf und künstlerischem Anspruch|zwischen Schauspielern und Sitzplätzen|zwischen zwei völlig getrennten Aufführungen|اجرای بی‌دردسر با ارزش هنری یکسان در نظر گرفته نشده است.
    @goethe-c2-2|Goethe-Zertifikat C2|C2|2
    Im Vorwort verspricht der Herausgeber „die unverstellte Stimme des Autors“. An mehreren Stellen glättet er aber auch Satzabbrüche, die das Zögern der Erzählerfigur markieren. Syntaktisch ist der Text danach klarer; psychologisch könnte er ärmer geworden sein.
    Welche Spannung beschreibt der Text?|Sprachliche Glättung kann Figurenmerkmale verwischen.|Jede historische Fassung muss unverändert bleiben.|Der Herausgeber hat nur Druckfehler behandelt.|حذف شکست جمله‌ها ممکن است تردید شخصیت را محو کند.
    Wofür stehen die Satzabbrüche?|für das Zögern der Erzählerfigur|für einen Defekt des Druckers|für Kapitelüberschriften|شکست جمله‌ها نشانهٔ مکث و تردید راوی‌اند.
    Wie formuliert der Text sein Urteil?|Er wägt einen Gewinn gegen einen möglichen Verlust ab.|Er stellt den Verlust als sicher fest.|Er leugnet die größere Klarheit.|وضوح نحوی افزایش یافته اما زیان روان‌شناختی به‌صورت احتمال آمده است.
    @goethe-c2-3|Goethe-Zertifikat C2|C2|3
    „Gewiss, die Zahlen sind unbestechlich“, schreibt der Kolumnist. Unmittelbar danach fragt er, wer entschieden habe, welche Fälle mitgezählt würden. Seine Pointe richtet sich nicht gegen rechnerische Genauigkeit, sondern gegen das Verschweigen der Auswahl.
    Was kritisiert der Kolumnist?|die fehlende Offenlegung der Auswahlregeln|die korrekte Berechnung von Summen|das Verwenden von Zahlen in jedem Kontext|نقد به پنهان ماندن معیار انتخاب نمونه‌ها مربوط است.
    Welche Funktion hat der erste Satz?|Er räumt etwas ein und eröffnet dann einen Einwand.|Er beendet jede weitere Diskussion.|Er widerlegt alle Zahlen aus dem Bericht.|نویسنده اول دقت عدد را می‌پذیرد و بعد به ملاک شمارش می‌پردازد.
    Welche Information würde seinem Einwand begegnen?|eine Erklärung, welche Fälle einbezogen wurden|eine neue Schriftart für Tabellen|das Streichen aller Nachfragen|شفاف شدن موارد شمرده‌شده به اعتراض پاسخ می‌دهد.
    @telc-b2-1|telc Deutsch B2|B2|1
    Eine Mitarbeiterin möchte ihre Arbeitszeit vorübergehend reduzieren, um einen Kurs zu besuchen. Die Leitung stimmt einem Versuch zu, wenn die Übergabe der laufenden Aufgaben funktioniert. Nach acht Wochen sollen beide Seiten die Auswirkungen gemeinsam beurteilen.
    Welche Bedingung stellt die Leitung?|Die Übergabe laufender Aufgaben muss möglich sein.|Die Mitarbeiterin muss den Kurs absagen.|Die Reduzierung muss unbefristet sein.|مدیریت اجرای آزمایشی را به تحویل مناسب وظایف مشروط کرده است.
    Wann wird die Regelung überprüft?|nach acht Wochen|nach zwei Tagen|erst nach einem Jahr|ارزیابی مشترک برای هشت هفته بعد است.
    Weshalb möchte die Mitarbeiterin weniger arbeiten?|Sie besucht einen Kurs.|Sie sucht einen anderen Betrieb.|Sie möchte die Aufgabenübergabe vermeiden.|علت درخواست شرکت در دوره است.
    @telc-b2-2|telc Deutsch B2|B2|2
    Im Angebot für eine Reparatur sind Arbeitszeit und Anfahrt enthalten. Ersatzteile werden erst nach Öffnung des Geräts bestimmt und gesondert berechnet. Kundinnen und Kunden können die Reparatur nach Erhalt dieses Betrags noch ablehnen.
    Welche Kosten sind bereits im Angebot enthalten?|Arbeitszeit und Anfahrt|ausschließlich Ersatzteile|eine spätere Rückgabegebühr|زمان کار و رفت‌وآمد در پیشنهاد قیمت لحاظ شده‌اند.
    Wann erfährt man den Preis der Ersatzteile?|nach Öffnung des Geräts|vor jeder Besichtigung|erst nach Zahlung der Rechnung|قطعه و هزینه‌اش پس از بازکردن دستگاه مشخص می‌شود.
    Welche Wahl bleibt dann bestehen?|die Reparatur abzulehnen|den Betrag beliebig zu kürzen|alle Teile kostenlos zu bekommen|مشتری همچنان می‌تواند تعمیر را نپذیرد.
    @telc-b2-3|telc Deutsch B2|B2|3
    Ein Kulturzentrum sucht Helfer für die Inventur. Wer nur vormittags teilnehmen kann, soll dies bei der Anmeldung angeben. Ein Vorgespräch ist ausschließlich für Personen nötig, die später auch die Datenpflege übernehmen möchten.
    Wofür werden Helfer gesucht?|für die Inventur|für die Leitung eines Kurses|für den Verkauf von Karten|مرکز برای شمارش و ثبت موجودی کمک می‌خواهد.
    Was sollen Helfer mit beschränkter Zeit tun?|die Einschränkung bei der Anmeldung nennen|auf eine Anmeldung verzichten|automatisch den Nachmittag freihalten|کسانی که فقط پیش از ظهر وقت دارند باید هنگام ثبت‌نام بگویند.
    Wer braucht ein Vorgespräch?|wer später auch Daten pflegen möchte|jede interessierte Person|nur wer vormittags Zeit hat|گفت‌وگوی اول فقط برای داوطلبان نگهداری داده لازم است.
    @osd-b2-1|ÖSD Zertifikat B2|B2|1
    Die Gemeinde bestellt einen mobilen Beratungsdienst für mehrere Ortsteile. Der Bus hält zunächst nur jede zweite Woche an jedem Standort. Eine häufigere Bedienung soll geprüft werden, wenn Wartelisten entstehen.
    Wie oft hält der Bus an einem bestimmten Standort?|zunächst alle zwei Wochen|jeden Werktag|einmal jährlich|عبارت jede zweite Woche یعنی یک هفته در میان.
    Was löst die Prüfung zusätzlicher Termine aus?|das Entstehen von Wartelisten|die Beschaffung neuer Schilder|das Ende des Haushaltsjahres|وجود صف انتظار باعث بررسی افزایش دفعات می‌شود.
    Welche Funktion hat der Bus?|Er bietet Beratung in mehreren Ortsteilen an.|Er ersetzt alle Linienbusse.|Er sammelt Haushaltsabfall ein.|اتوبوس محل ارائهٔ مشاورهٔ سیار است.
    @osd-b2-2|ÖSD Zertifikat B2|B2|2
    Der Wanderverein empfiehlt die markierte Route. Für den Abstieg auf der kürzeren Strecke wird ausdrücklich Erfahrung in steilem Gelände vorausgesetzt. Wer unsicher ist, kann auf demselben Weg zurückkehren, auf dem die Gruppe aufgestiegen ist.
    Welche Bedingung gilt für den kürzeren Abstieg?|Erfahrung in steilem Gelände|eine vorherige Reservierung|eine Mitgliedschaft im Verein|مسیر کوتاه‌تر برای افراد باتجربه در زمین پرشیب است.
    Welche Alternative gibt es?|den Aufstiegsweg wieder benutzen|den markierten Weg schließen lassen|die Tour mitten im Abstieg neu buchen|برای افراد نامطمئن بازگشت از مسیر صعود مجاز است.
    Was spricht der Verein für die markierte Route aus?|eine Empfehlung|ein Benutzungsverbot|eine Preisänderung|فعل empfiehlt بیان توصیه است.
    @osd-b2-3|ÖSD Zertifikat B2|B2|3
    Auf einer Bürgerveranstaltung werden zwei Varianten für die Gestaltung des Parks vorgestellt. Die Kosten der Pflege sind miterfasst; Kosten eines möglichen Grundstückskaufs sind dagegen noch offen. Der Beschluss wird erst nach Klärung dieser Ausgaben gefasst.
    Welche Kosten sind noch ungeklärt?|Kosten eines möglichen Grundstückskaufs|Kosten der laufenden Pflege|Gebühren für die Teilnahme an der Veranstaltung|هزینهٔ خرید احتمالی زمین هنوز معلوم نیست.
    Was findet auf der Veranstaltung statt?|Die Varianten werden vorgestellt.|Der endgültige Beschluss wird gefasst.|Ein Grundstück wird sofort gekauft.|جلسه برای معرفی دو گزینه است.
    Wann kann entschieden werden?|wenn die offenen Kosten geklärt sind|sobald die Einladung verschickt wurde|vor jeder Prüfung der Kosten|تصمیم پس از روشن‌شدن هزینه‌های باز گرفته می‌شود.
    @testdaf-1|TestDaF digital|B2|1
    Eine Forschungsgruppe vergleicht die Akzeptanz zweier Modelle anhand einer Onlinebefragung. Aus technischen Gründen konnten Personen ohne Internetzugang nicht teilnehmen. Die Forschenden stellen deshalb keine Aussagen über die gesamte Bevölkerung auf.
    Welche Gruppe konnte nicht teilnehmen?|Personen ohne Internetzugang|alle bereits Befragten|Personen mit zwei Geräten|افراد بدون اینترنت امکان شرکت نداشتند.
    Was ist der Gegenstand des Vergleichs?|die Akzeptanz zweier Modelle|die Qualität zweier Internetanschlüsse|die Lebensdauer von Geräten|پژوهش پذیرش دو الگو را مقایسه می‌کند.
    Welche Aussage vermeiden die Forschenden?|eine Verallgemeinerung auf die gesamte Bevölkerung|jede Beschreibung der Onlinebefragung|einen Vergleich innerhalb der Befragten|پوشش نمونه برای تعمیم به همهٔ جمعیت کافی نیست.
    @testdaf-2|TestDaF digital|C1|2
    Die Arbeitsgruppe erfasst Veränderungen der Artenvielfalt in zwei Gewässern. Im ersten Jahr wurden Proben nur im Sommer genommen, im zweiten zusätzlich im Frühjahr. Für den direkten Jahresvergleich beschränkt sie die Auswertung auf die sommerlichen Daten.
    Wozu dient die Beschränkung?|Die Jahresdaten sollen vergleichbarer sein.|Die Frühjahrsdaten sollen grundsätzlich gelöscht werden.|Die Bedeutung des Jahreswechsels soll größer wirken.|مقایسه با محدودشدن به فصل مشترک قابل اتکاتر می‌شود.
    Wann wurden im zweiten Jahr zusätzlich Proben genommen?|im Frühjahr|im Herbst|im Winter|سال دوم در بهار هم نمونه گرفتند.
    Welche Aussage geht über den gewählten Vergleich hinaus?|Die Artenvielfalt hat sich im gesamten Jahresverlauf verändert.|Die Arbeitsgruppe untersuchte zwei Gewässer.|Der Vergleich nutzt sommerliche Daten.|از مقایسهٔ تابستان نمی‌توان تغییر کل فصل‌ها را نتیجه گرفت.
    @testdaf-3|TestDaF digital|C1|3
    In der Einleitung einer Studie wird ein möglicher Zusammenhang zwischen der Länge von Pausen und der Fehlerquote beschrieben. Die Daten belegen zwar eine statistische Beziehung, erlauben aber keine Aussage darüber, welcher Faktor eine Veränderung ausgelöst hat.
    Was ist mit den Daten belegt?|eine statistische Beziehung|die Ursache aller Fehler|ein eindeutig optimaler Pausenplan|فقط همبستگی آماری گزارش شده است.
    Welche Frage bleibt unbeantwortet?|Welcher Faktor eine Veränderung verursacht hat.|Ob die Einleitung einen Zusammenhang nennt.|Ob Fehler untersucht wurden.|داده‌ها جهت یا علت تغییر را مشخص نمی‌کنند.
    Welche Überschrift entspräche der Aussage des Textes?|Hinweise auf einen Zusammenhang zwischen Pausen und Fehlern|Längere Pausen beseitigen alle Fehler|Fehler verursachen zwangsläufig kürzere Pausen|عنوان اول محتاطانه است و رابطه را با علت اشتباه نمی‌گیرد.
""".trimIndent()

// Every short form has a separate original passage and three scorable questions.
internal val shortReadingForms = readingFormsSource.split('@').filter { it.isNotBlank() }.map { raw ->
    val lines = raw.trim().lines()
    val (id, series, level, number) = lines.first().split('|')
    val passage = lines[1]
    val form = number.toInt()
    val items = lines.drop(2).mapIndexed { index, line ->
        val (question, answer, first, second, reason) = line.split('|').also {
            require(it.size == 5 && it.none(String::isBlank))
        }
        val correct = (form + index - 1) % 3
        val options = listOf(first, second).toMutableList().apply { add(correct, answer) }
        OfficialExamItemUi("$id-${index + 1}", series, level, "Lesen",
            "$passage\n\n$question", options, correct, reason)
    }
    ShortReadingForm(id, series, level, form, items)
}
