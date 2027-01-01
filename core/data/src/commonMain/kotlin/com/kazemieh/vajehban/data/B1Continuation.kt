package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun b1Continuation() = listOf(
    b1Workshop(205, "مرجوعی کالا",
        "برای مجهول حال از wird یا werden و Partizip II استفاده کن. حالت ضمیر موصولی را بر اساس نقش آن در بند فرعی تعیین کن. bis پایان انتظار را نشان می‌دهد.",
        "ایمیل شکایتی بنویس که عیب کالا، زمان خرید و راه‌حل درخواستی را روشن کند.",
        14207L, """
        die Rückgabe|مرجوعی|Die Rückgabe [wird] am Serviceschalter bearbeitet.|مرجوعی در باجهٔ خدمات رسیدگی می‌شود.|werden|wirst|Der Schalter ist gleich neben dem Eingang.|باجه درست کنار ورودی است.
        der Kaufbeleg|رسید خرید|Der Kaufbeleg [wird] per E-Mail verschickt.|رسید خرید با ایمیل فرستاده می‌شود.|werde|werden|Ich finde die Nachricht jetzt auf meinem Handy.|الان پیام را روی گوشی‌ام پیدا می‌کنم.
        die Reklamation|اعتراض به عیب کالا|Die Reklamation bleibt offen, [bis] die Werkstatt antwortet.|رسیدگی به اعتراض تا پاسخ تعمیرگاه باز می‌ماند.|als|seitdem|Ich rechne mit einer Antwort am Donnerstag.|انتظار دارم پنج‌شنبه پاسخ برسد.
        der Empfänger|گیرنده|Der Empfänger, [dem] wir das Paket geschickt haben, hat es zurückgebracht.|گیرنده‌ای که بسته را برایش فرستادیم آن را برگرداند.|den|der|Wir prüfen, ob auf dem Etikett die richtige Adresse steht.|بررسی می‌کنیم نشانی درست روی برچسب درج شده باشد.
        die Filiale|شعبه|Die Filiale, in [der] ich die Lampe gekauft habe, schließt um sechs.|شعبه‌ای که چراغ را در آن خریدم ساعت شش می‌بندد.|die|den|Dann fahre ich direkt nach der Arbeit dorthin.|پس بلافاصله بعد از کار به آنجا می‌روم.
        die Erstattung|بازپرداخت|Die Erstattung [wird] auf der nächsten Abrechnung angezeigt.|بازپرداخت در صورت‌حساب بعدی نشان داده می‌شود.|werden|wirst|Bis dahin bewahre ich die Bestätigung auf.|تا آن موقع تأییدیه را نگه می‌دارم.
        das Ersatzgerät|دستگاه جایگزین|Beim Abholen [wird] das Ersatzgerät kurz geprüft.|هنگام تحویل، دستگاه جایگزین به‌اختصار بررسی می‌شود.|werden|werde|Ich möchte den Bildschirm vor Ort einschalten.|می‌خواهم همان‌جا نمایشگر را روشن کنم.
        die Versandkosten|هزینه‌های ارسال|Die Versandkosten [werden] getrennt aufgeführt.|هزینه‌های ارسال جداگانه درج می‌شوند.|wird|wirst|So kann ich den Betrag leichter nachvollziehen.|این‌طوری راحت‌تر می‌توانم مبلغ را بررسی کنم.
        die Abholfrist|مهلت دریافت|Die Abholfrist läuft, [bis] die Filiale am Samstag schließt.|مهلت دریافت تا زمان بسته‌شدن شعبه در شنبه ادامه دارد.|seitdem|als|Ich hole das Paket lieber schon am Freitag ab.|ترجیح می‌دهم بسته را همان جمعه تحویل بگیرم.
        die Mitarbeiterin|کارمند زن|Die Mitarbeiterin, [der] ich den Defekt erklärt habe, hat mir geholfen.|کارمندی که نقص را برایش توضیح دادم به من کمک کرد.|die|deren|Sie hat auch die Seriennummer notiert.|شمارهٔ سریال را هم یادداشت کرد.
        der Mangel|عیب یا نقص|Der Mangel [wird] im Formular genau beschrieben.|عیب دقیقاً در فرم شرح داده می‌شود.|werden|werde|Schreiben Sie bitte dazu, wann er zum ersten Mal auftrat.|لطفاً بنویسید اولین بار چه وقتی ظاهر شد.
        der Umtausch|تعویض کالا|Der Umtausch ist abgeschlossen, sobald die Ware [geprüft wird].|تعویض به‌محض بررسی کالا نهایی می‌شود.|wird geprüft|prüfen wird|Melden Sie sich bitte morgen mit Ihrer Vorgangsnummer.|لطفاً فردا با شمارهٔ پیگیری تماس بگیرید.
    """),
    b1Workshop(206, "سفر و حادثه",
        "در روایت گذشته، Plusquamperfekt کار قدیمی‌تر را با hatte یا war و Partizip II نشان می‌دهد. nachdem رویداد پیشین و bevor رویداد پسین را در بند فرعی می‌آورد.",
        "دو روایت از یک سفر را به ترتیب زمانی بازسازی کن و زمان قطعی را از حدس جدا کن.",
        14209L, """
        die Umleitung|مسیر انحرافی|Nachdem wir die Umleitung [bemerkt hatten], riefen wir im Hotel an.|پس از اینکه متوجه مسیر انحرافی شدیم، به هتل زنگ زدیم.|hatten bemerkt|bemerken hatten|Dort hielt man die Rezeption länger offen.|آنجا پذیرش را مدت بیشتری باز نگه داشتند.
        den Anschluss verpassen|وسیلهٔ بعدی را از دست دادن|Bevor wir den Anschluss [verpassten], fragten wir nach einem anderen Gleis.|قبل از اینکه قطار بعدی را از دست بدهیم، دربارهٔ خط دیگری پرسیدیم.|verpassten wir|verpasst|Der Zug war aber schon abgefahren.|اما قطار دیگر حرکت کرده بود.
        die Zeugenaussage|اظهارات شاهد|Die Polizei verglich die Zeugenaussagen, nachdem sie beide Personen [befragt hatte].|پلیس پس از پرس‌وجو از هر دو نفر، اظهارات شاهدان را مقایسه کرد.|hatte befragt|befragte hatte|Nur die Angaben zur Uhrzeit stimmten nicht überein.|فقط گفته‌ها دربارهٔ ساعت با هم جور نبودند.
        die Panne|خرابی وسیله|Nachdem der Fahrer die Panne [gemeldet hatte], stellte er das Warndreieck auf.|راننده بعد از گزارش خرابی، مثلث هشدار را گذاشت.|hatte gemeldet|melden hatte|Wir warteten hinter der Leitplanke.|پشت گاردریل منتظر ماندیم.
        die Evakuierung|تخلیه|Bevor die Evakuierung [begann], informierte das Personal die Reisenden.|پیش از شروع تخلیه، کارکنان به مسافران اطلاع دادند.|begann sie|begonnen|Alle sollten ihr Gepäck im Wagen lassen.|همه باید بارشان را در واگن می‌گذاشتند.
        die Durchsage|اعلان بلندگو|Wir gingen zum Bus, nachdem wir die Durchsage [gehört hatten].|بعد از شنیدن اعلان بلندگو به سمت اتوبوس رفتیم.|hatten gehört|hören hatten|Die Haltestelle lag auf der anderen Straßenseite.|ایستگاه در طرف دیگر خیابان بود.
        das Wartehäuschen|سرپناه ایستگاه|Bevor wir das Wartehäuschen [verließen], fotografierte ich den Fahrplan.|قبل از اینکه سرپناه ایستگاه را ترک کنیم، از برنامهٔ حرکت عکس گرفتم.|verließen wir|verlassen|Später war das Foto nützlich.|بعداً عکس به درد خورد.
        der Ersatzverkehr|سرویس جایگزین|Nachdem der Ersatzverkehr [eingerichtet worden war], fuhren die ersten Busse ab.|پس از راه‌اندازی سرویس جایگزین، اولین اتوبوس‌ها حرکت کردند.|war eingerichtet worden|eingerichtet war worden|Die Fahrt dauerte fast eine Stunde.|سفر تقریباً یک ساعت طول کشید.
        die Verspätung melden|تأخیر را اطلاع دادن|Ich sollte die Verspätung melden, bevor die Sitzung [anfing].|باید قبل از شروع جلسه، تأخیر را اطلاع می‌دادم.|fing an|anfangen|Ich schrieb gleich eine kurze Nachricht.|بلافاصله پیام کوتاهی نوشتم.
        die Strecke sperren|مسیر را بستن|Als wir ankamen, [hatte] die Feuerwehr die Strecke bereits gesperrt.|وقتی رسیدیم، آتش‌نشانی مسیر را قبلاً بسته بود.|war|hatten|Wir mussten an der Kreuzung wenden.|مجبور شدیم سر تقاطع دور بزنیم.
        der Treffpunkt|محل قرار|Nachdem wir den Treffpunkt [geändert hatten], schickte Lena einen Stadtplan.|پس از تغییر محل قرار، لنا نقشهٔ شهر را فرستاد.|hatten geändert|ändern hatten|Darauf war der neue Eingang markiert.|ورودی تازه روی آن علامت‌گذاری شده بود.
        die Reisegruppe|گروه مسافران|Bevor die Reisegruppe [weiterfuhr], prüfte der Leiter die Namensliste.|پیش از ادامهٔ حرکت گروه، سرپرست فهرست اسامی را بررسی کرد.|weiter fuhr|fuhr weiter|Niemand fehlte, und alle konnten einsteigen.|کسی غایب نبود و همه توانستند سوار شوند.
    """),
    b1Workshop(207, "رسانه و عادت‌ها",
        "برای پرسش دربارهٔ چیزها از wo(r) و حرف اضافه و برای اشاره به آن‌ها از da(r) و حرف اضافه استفاده کن. برای اشخاص معمولاً حرف اضافه را با wer یا ضمیر می‌آوریم.",
        "نتیجهٔ یک نظرسنجی را با عدد و نمونه توضیح بده و روشن کن از پاسخ‌دهندگان دقیقاً چه پرسیده شده است.",
        14215L, """
        die Nachrichtenquelle|منبع اخبار|[Worauf] achtest du bei einer Nachrichtenquelle?|در منبع خبری به چه چیزی توجه می‌کنی؟|Worüber|Woran|Ich prüfe zuerst, wer den Text veröffentlicht hat.|اول بررسی می‌کنم چه کسی متن را منتشر کرده است.
        die Bildschirmzeit|مدت استفاده از صفحه‌نمایش|Ich achte [darauf], wie lange ich abends aufs Handy schaue.|حواسم هست عصرها چقدر به گوشی نگاه می‌کنم.|darüber|daran|Seit Montag stelle ich einen Wecker für die Pause.|از دوشنبه برای استراحت زنگ می‌گذارم.
        die Umfrage|نظرسنجی|[Woran] erkennst du, ob eine Umfrage repräsentativ ist?|از کجا تشخیص می‌دهی یک نظرسنجی نمایندهٔ جامعه است؟|Worauf|Wofür|Dazu muss ich wissen, wer befragt wurde.|برای این باید بدانم از چه کسانی پرسیده شده است.
        der Beitrag|مطلب یا پست|[Worum] geht es in dem Beitrag, den du geteilt hast?|مطلبی که به اشتراک گذاشتی دربارهٔ چیست؟|Worauf|Wovon|Es geht um Werbung in sozialen Netzwerken.|دربارهٔ تبلیغات در شبکه‌های اجتماعی است.
        die Benachrichtigung|اعلان|Ich habe mich [daran] gewöhnt, Benachrichtigungen tagsüber stummzuschalten.|عادت کرده‌ام اعلان‌ها را در طول روز بی‌صدا کنم.|darüber|darauf|Wichtige Anrufe kommen trotzdem durch.|تماس‌های مهم با این حال وصل می‌شوند.
        das Vertrauen|اعتماد|[Wovon] hängt dein Vertrauen in einen Bericht ab?|اعتمادت به یک گزارش به چه چیزی بستگی دارد؟|Worüber|Wofür|Ich möchte die Daten im Original sehen können.|می‌خواهم بتوانم اصل داده‌ها را ببینم.
        die Gewohnheit|عادت|Ich denke [darüber] nach, meine Gewohnheit nach dem Aufstehen zu ändern.|دارم به تغییر عادتم بعد از بیدارشدن فکر می‌کنم.|darauf|davon|Am liebsten würde ich zuerst frühstücken.|ترجیح می‌دهم اول صبحانه بخورم.
        das Abonnement|اشتراک|[Wofür] bezahlst du bei diesem Abonnement?|در این اشتراک برای چه چیزی پول می‌دهی؟|Woran|Worauf|Ich bezahle für werbefreie Folgen.|برای قسمت‌های بدون تبلیغ پول می‌دهم.
        die Empfehlung|پیشنهاد یا توصیه|Viele haben sich [dafür] bedankt, dass wir die Empfehlung erklärt haben.|خیلی‌ها از اینکه پیشنهاد را توضیح دادیم تشکر کردند.|davon|dagegen|Jetzt wissen sie, warum der Beitrag relevant ist.|حالا می‌دانند چرا آن مطلب به موضوع مربوط است.
        der Kommentar|نظر یا کامنت|[Mit wem] hast du über den Kommentar gesprochen?|دربارهٔ کامنت با چه کسی صحبت کردی؟|Womit|Wovon|Mit meiner Kollegin aus dem Redaktionsteam.|با همکارم از گروه تحریریه.
        die Reichweite|دامنهٔ مخاطبان|Wir haben [darüber] gesprochen, welche Reichweite der Beitrag hatte.|دربارهٔ دامنهٔ مخاطبان آن مطلب صحبت کردیم.|davon|daran|Mehr als die Hälfte der Leser kam über einen Link.|بیش از نیمی از خوانندگان از طریق یک پیوند آمدند.
        die Stichprobe|نمونهٔ آماری|[Woraus] besteht die Stichprobe für die Befragung?|نمونهٔ این نظرسنجی از چه گروهی تشکیل شده است؟|Wogegen|Wobei|Befragt wurden hundert Teilnehmende aus drei Kursen.|از صد شرکت‌کنندهٔ سه کلاس پرسیده شد.
    """),
    b1Workshop(208, "محیط زیست",
        "در شرط واقعی wenn یا falls با فعل پایانی می‌آید. در Futur I فعل werden صرف می‌شود و مصدر در پایان می‌آید. می‌توان برای برنامهٔ مشخص زمانی از حال نیز استفاده کرد.",
        "برای کاهش پسماند یک اقدام، مسئول آن و شیوهٔ اندازه‌گیری نتیجه پیشنهاد کن.",
        14213L, """
        Abfall vermeiden|از تولید پسماند جلوگیری کردن|Wenn wir Mehrwegflaschen verwenden, [vermeiden] wir Abfall.|اگر از بطری‌های چندبارمصرف استفاده کنیم، از تولید پسماند جلوگیری می‌کنیم.|wir vermeiden|vermeidet|Wir könnten mit der Teeküche anfangen.|می‌توانیم از آبدارخانه شروع کنیم.
        die Sammelstelle|محل جمع‌آوری|Falls die Sammelstelle geschlossen [ist], bringen wir die Batterien morgen hin.|اگر محل جمع‌آوری بسته باشد، فردا باتری‌ها را می‌بریم.|ist geschlossen|sind|Die Öffnungszeiten stehen an der Tür.|ساعت‌های کار روی در نوشته شده است.
        Mehrweg verwenden|از ظرف چندبارمصرف استفاده کردن|Im Sommer [werden] beide Stände Mehrweg verwenden.|تابستان هر دو غرفه از ظرف چندبارمصرف استفاده خواهند کرد.|wird|werdet|Die Becher kann man an beiden Ständen zurückgeben.|لیوان‌ها را می‌توان به هر دو غرفه پس داد.
        die Lebensmittelreste|باقی‌ماندهٔ مواد غذایی|Wenn Lebensmittelreste übrig [bleiben], frieren wir sie ein.|اگر مواد غذایی اضافه بماند، آن را منجمد می‌کنیم.|bleiben übrig|bleibt|Dann müssen wir morgen weniger einkaufen.|در این صورت فردا لازم است کمتر خرید کنیم.
        der Abholtag|روز جمع‌آوری|Falls sich der Abholtag [ändert], hängt die Verwaltung einen Hinweis aus.|اگر روز جمع‌آوری عوض شود، مدیریت اطلاعیه نصب می‌کند.|ändert sich|ändern|Im Kalender ergänze ich dann den neuen Termin.|بعد تاریخ تازه را در تقویم اضافه می‌کنم.
        die Mülltrennung|تفکیک زباله|Nächste Woche werden wir die Mülltrennung genauer [erklären].|هفتهٔ آینده تفکیک زباله را دقیق‌تر توضیح خواهیم داد.|erklärt|zu erklären|Ein Bild auf jedem Behälter würde helfen.|یک تصویر روی هر سطل کمک می‌کند.
        der Behälter|ظرف یا مخزن|Wenn der Behälter voll ist, [leeren] wir ihn vor dem Mittagessen.|اگر مخزن پر باشد، پیش از ناهار خالی‌اش می‌کنیم.|wir leeren|leert|Ich bin heute für den Innenhof zuständig.|امروز حیاط پشتی به عهدهٔ من است.
        die Verpackung|بسته‌بندی|Der Laden [wird] ab Juli weniger Verpackung anbieten.|فروشگاه از ژوئیه بسته‌بندی کمتری عرضه خواهد کرد.|werden|werdet|Für trockene Waren bringe ich eigene Dosen mit.|برای مواد خشک ظرف خودم را می‌آورم.
        das Ergebnis messen|نتیجه را اندازه گرفتن|Falls wir das Ergebnis messen [wollen], müssen wir auch die Ausgangsmenge kennen.|اگر بخواهیم نتیجه را اندازه بگیریم، باید مقدار اولیه را هم بدانیم.|wollen messen|will|Ich wiege den Restmüll am Montag vor dem Start.|دوشنبه پیش از شروع، پسماند عادی را وزن می‌کنم.
        der Stromverbrauch|مصرف برق|Mit den Zeitschaltern werden wir den Stromverbrauch [senken].|با زمان‌سنج‌ها مصرف برق را کاهش خواهیم داد.|gesenkt|zu senken|Nach vier Wochen vergleichen wir beide Werte.|بعد از چهار هفته دو مقدار را مقایسه می‌کنیم.
        die Reparatur|تعمیر|Wenn eine Reparatur möglich ist, [kaufen] wir kein neues Gerät.|اگر تعمیر ممکن باشد، دستگاه تازه نمی‌خریم.|wir kaufen|kauft|Der Techniker kann es am Freitag ansehen.|تعمیرکار می‌تواند جمعه دستگاه را ببیند.
        der Wochenvergleich|مقایسهٔ هفتگی|Am Monatsende [werde] ich den Wochenvergleich vorstellen.|آخر ماه مقایسهٔ هفتگی را ارائه خواهم کرد.|wird|werden|Nimm bitte auch die Zahl der Besucher dazu.|لطفاً شمار مراجعه‌کنندگان را هم اضافه کن.
    """),
    b1Workshop(209, "آموزش حرفه‌ای",
        "در نوشتار رسمی wegen غالباً Genitiv می‌گیرد. پایان صفت بدون حرف تعریف، حالت و جنس اسم را نشان می‌دهد. در مقایسه، معیار مشترکی مانند زمان یا نوع تجربه انتخاب کن.",
        "آموزش حرفه‌ای و مسیر مدرسه‌ای را بر اساس زمان، تجربه و شرایط ورود مقایسه کن.",
        14216L, """
        der Ausbildungsplatz|جایگاه آموزش حرفه‌ای|Wegen [des Ausbildungsplatzes] zog sie nach Kassel.|او به‌خاطر جایگاه آموزش حرفه‌ای به کاسل رفت.|der Ausbildungsplatz|den Ausbildungsplatz|Der Betrieb liegt in der Nähe ihrer neuen Wohnung.|محل کار نزدیک خانهٔ جدیدش است.
        das Pflichtpraktikum|کارآموزی اجباری|Wegen [des Pflichtpraktikums] kann ich diesen Sommer nicht verreisen.|به‌خاطر کارآموزی اجباری، امسال تابستان نمی‌توانم سفر کنم.|das Pflichtpraktikum|dem Pflichtpraktikum|Dafür lerne ich einen Betrieb von innen kennen.|در عوض با محیط یک شرکت از نزدیک آشنا می‌شوم.
        die Berufsschule|مدرسهٔ حرفه‌ای|An zwei Tagen [pro Woche] besuchen die Azubis die Berufsschule.|کارآموزان دو روز در هفته به مدرسهٔ حرفه‌ای می‌روند.|pro Wochen|pro der Woche|Die restliche Zeit arbeiten sie im Betrieb.|بقیهٔ وقت در شرکت کار می‌کنند.
        betreute Praxis|کار عملی با راهنما|Der Bildungsgang beginnt mit [betreuter] Praxis.|دوره با کار عملی تحت نظر مربی آغاز می‌شود.|betreute|betreutes|Später bearbeiten die Teilnehmenden eigene Aufträge.|بعداً شرکت‌کنندگان سفارش‌های خودشان را انجام می‌دهند.
        der Schulabschluss|مدرک پایان مدرسه|Die Kopie [des Schulabschlusszeugnisses] fehlt noch.|کپی گواهی پایان مدرسه هنوز کم است.|das Schulabschlusszeugnis|den Schulabschlusszeugnissen|Ich kann sie bis nächste Woche nachreichen.|می‌توانم تا هفتهٔ آینده آن را بفرستم.
        die Ausbildungsvergütung|دستمزد دورهٔ آموزش|Die Höhe [der Ausbildungsvergütung] steht im Vertrag.|میزان دستمزد دوره در قرارداد آمده است.|die Ausbildungsvergütung|den Ausbildungsvergütungen|Ich vergleiche die Beträge für das erste Jahr.|مبالغ سال اول را مقایسه می‌کنم.
        praktische Erfahrung|تجربهٔ عملی|Für die Stelle suchen wir jemanden mit [praktischer] Erfahrung.|برای این موقعیت دنبال کسی با تجربهٔ عملی هستیم.|praktische|praktisches|Ein kurzes Praktikum kann dafür genügen.|یک کارآموزی کوتاه می‌تواند برای آن کافی باشد.
        der Theorieunterricht|درس نظری|Wegen [des Theorieunterrichts] ist der Freitag anders geplant.|به‌خاطر درس نظری، برنامهٔ جمعه فرق می‌کند.|der Theorieunterricht|den Theorieunterricht|Es gibt an diesem Tag keine Schicht im Betrieb.|آن روز شیفتی در محل کار نیست.
        eigenes Werkzeug|ابزار شخصی|Wer [eigenes] Werkzeug hat, kann es am ersten Tag mitbringen.|هرکس ابزار خودش را دارد می‌تواند روز اول آن را بیاورد.|eigener|eigene|Gemeinsame Werkzeuge stehen ebenfalls bereit.|ابزارهای مشترک هم آماده‌اند.
        die Zugangsvoraussetzung|شرط ورود|Die Liste [der Zugangsvoraussetzungen] steht im Infoblatt.|فهرست شرایط ورود در برگهٔ اطلاعات آمده است.|die Zugangsvoraussetzungen|den Zugangsvoraussetzungen|Die Beratungsstelle hilft bei Fragen dazu.|مرکز مشاوره به سؤال‌های مربوط پاسخ می‌دهد.
        die Vollzeitschule|مدرسهٔ تمام‌وقت|An einer Vollzeitschule gibt es oft Blöcke mit [praktischen] Übungen.|در مدرسهٔ تمام‌وقت اغلب بخش‌هایی برای تمرین عملی هست.|praktische|praktischer|Im Betrieb übt man dagegen während der Arbeit.|در محیط کار، در مقابل، هم‌زمان با کار تمرین می‌کنند.
        der Ausbildungsbeginn|شروع دورهٔ حرفه‌ای|Wegen [des späten Ausbildungsbeginns] suche ich einen Ferienjob.|به‌خاطر دیر شروع‌شدن دورهٔ حرفه‌ای دنبال کار تعطیلات هستم.|den späten Ausbildungsbeginn|der späte Ausbildungsbeginn|Bis September möchte ich schon etwas verdienen.|می‌خواهم تا سپتامبر کمی درآمد داشته باشم.
    """),
    b1Workshop(210, "برنامه‌ریزی جمعی",
        "entweder … oder دو بدیل و sowohl … als auch دو مورد قابل جمع را معرفی می‌کند. اجزای وصل‌شده بهتر است نقش دستوری موازی داشته باشند. زمان و مکان را در پایان توافق دوباره بیان کن.",
        "در گروه میان دو تاریخ انتخاب کن، سقف هزینه و تقسیم مسئولیت را ثبت کن و برای غیبت احتمالی راه پشتیبان بگذار.",
        14217L, """
        einen Vorschlag machen|پیشنهاد دادن|Wir treffen uns entweder am Freitag [oder] am Samstag im Park.|یا جمعه یا شنبه در پارک همدیگر را می‌بینیم.|noch|als auch|Samstag könnten auch die Nachbarn kommen.|شنبه همسایه‌ها هم می‌توانند بیایند.
        das Budget|بودجه|Das Budget umfasst sowohl die Raummiete [als auch] das Material.|بودجه هم اجارهٔ اتاق و هم مواد لازم را دربرمی‌گیرد.|oder|noch|Für Getränke sammeln wir getrennt Geld.|برای نوشیدنی جداگانه پول جمع می‌کنیم.
        die Abstimmung|رأی‌گیری|Bei der Abstimmung wählen wir [entweder] den alten Termin oder einen neuen.|در رأی‌گیری یا همان تاریخ قبلی یا تاریخی تازه را انتخاب می‌کنیم.|sowohl|weder|Dann geben wir das Ergebnis im Kurs bekannt.|بعد نتیجه را در کلاس اعلام می‌کنیم.
        die Fahrgemeinschaft|هم‌مسیرشدن با یک خودرو|Sowohl Mira [als auch] Arman möchten bei der Fahrgemeinschaft mitmachen.|هم میرا و هم آرمان می‌خواهند با خودروی مشترک بیایند.|oder|noch|Beide warten um neun am Bahnhof.|هر دو ساعت نه در ایستگاه قطار منتظر می‌مانند.
        die Ersatzlösung|راه‌حل جایگزین|Bei Regen nutzen wir entweder den Gemeinschaftsraum [oder] die überdachte Terrasse.|اگر باران ببارد، یا از اتاق جمعی یا از تراس سرپوشیده استفاده می‌کنیم.|als auch|noch|Für beide Orte habe ich den Schlüssel.|کلید هر دو جا را دارم.
        die Aufgabenliste|فهرست کارها|Auf der Aufgabenliste stehen [sowohl] die Einkäufe als auch der Aufbau.|در فهرست کارها هم خریدها هست و هم برپایی وسایل.|entweder|weder|Bitte schreibt neben jede Aufgabe einen Namen.|لطفاً کنار هر کار اسم یک نفر را بنویسید.
        die Zusage|اعلام موافقت|Wir brauchen bis Mittwoch entweder eine Zusage [oder] eine Absage.|تا چهارشنبه باید تأیید یا انصراف را دریافت کنیم.|als auch|noch|Sonst kann ich die Zahl der Plätze nicht festlegen.|وگرنه نمی‌توانم تعداد صندلی‌ها را تعیین کنم.
        die Kosten teilen|هزینه را تقسیم کردن|Sowohl die Eltern [als auch] die Lehrkräfte beteiligen sich an den Kosten.|هم والدین و هم معلمان در پرداخت هزینه مشارکت می‌کنند.|oder|noch|Den Beitrag schreiben wir später ins Protokoll.|مبلغ مشارکت را بعداً در صورت‌جلسه می‌نویسیم.
        die Obergrenze|سقف هزینه|Die Obergrenze gilt [sowohl] für den Raum als auch für die Technik.|سقف هزینه هم برای اتاق و هم برای تجهیزات صدق می‌کند.|weder|entweder|Für andere Ausgaben brauchen wir einen neuen Beschluss.|برای خرج‌های دیگر به تصمیم تازه‌ای نیاز داریم.
        den Termin festlegen|تعیین زمان|Wir legen den Termin heute im Kurs [fest].|امروز در کلاس زمان را تعیین می‌کنیم.|festlegt|festzulegen|Danach schicke ich allen eine Einladung.|بعد برای همه دعوت‌نامه می‌فرستم.
        die Verantwortung übernehmen|مسئولیت را پذیرفتن|Nora übernimmt entweder den Einkauf [oder] die Anmeldung.|نورا یا خرید یا ثبت‌نام را به عهده می‌گیرد.|noch|als auch|Für beides zusammen fehlt ihr die Zeit.|برای هر دو کار با هم وقت ندارد.
        das Protokoll|صورت‌جلسه|Im Protokoll stehen sowohl der Treffpunkt [als auch] die Abfahrtszeit.|در صورت‌جلسه هم محل قرار آمده و هم ساعت حرکت.|oder|noch|Bitte prüft die Zeiten vor dem Verschicken.|لطفاً پیش از ارسال، ساعت‌ها را بررسی کنید.
    """),
)

private fun b1Workshop(number: Int, title: String, grammar: String, goal: String, grammarId: Long, content: String) =
    workshop(number, title, grammar, goal, content, "B1").copy(resources = listOf(
        StudyResource(StudyResourceType.Grammar, grammarId),
        StudyResource(StudyResourceType.Reading, 12209L + (number - 205)),
        StudyResource(StudyResourceType.Listening, 13208L + (number - 205)),
    ))
