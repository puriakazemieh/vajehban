package com.kazemieh.vajehban.feature.library.ui

internal val c1AdditionalGrammar = listOf(
    GrammarTopicUi(
        14403L, "C1", "زمان پیشین در نقل غیرمستقیم",
        "برای رویداد پیش از گفته از habe یا sei همراه Partizip II استفاده کن. مجهول کامل worden می‌گیرد. فعل وجهی با مصدر وابسته در زمان کامل صورت مصدر جایگزین دارد.",
        listOf(
            "Die Zeugin sagt, sie habe den Wagen übernommen." to "شاهد می‌گوید که ماشین را تحویل گرفته است.",
            "Der Betreiber sagt, der Server sei gestern ausgefallen." to "مدیر می‌گوید که سرور دیروز از کار افتاده است.",
            "Die Meldung lautet, die Strecke sei gesperrt worden." to "خبر این است که مسیر را بسته‌اند.",
            "Er berichtet, dass er die Zahlung habe nachweisen müssen." to "گزارش می‌دهد که مجبور بوده پرداخت را ثابت کند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14404L, "C1", "نسبت دادن خبر به منبع",
        "از nach Angaben، laut یا zufolge برای نسبت دادن اطلاع استفاده کن. zufolge بعد از گروه اسمی داتیو می‌آید. demnach نتیجهٔ گفتهٔ پیشین را نشان می‌دهد.",
        listOf(
            "Nach Angaben der Hochschule findet der Kurs online statt." to "به‌گفتهٔ دانشگاه دوره آنلاین برگزار می‌شود.",
            "Den Unterlagen zufolge war der Plan bereits genehmigt." to "طبق مدارک طرح از قبل تصویب شده بود.",
            "Laut dem Protokoll wurde nichts beschlossen." to "طبق صورت‌جلسه تصمیمی گرفته نشد.",
            "Die Frist endet am Dienstag. Demnach bleibt nur ein Arbeitstag." to "مهلت سه‌شنبه تمام می‌شود. پس تنها یک روز کاری می‌ماند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14405L, "C1", "درجهٔ اطمینان در فعل‌های وجهی",
        "dürfte حدس نسبتاً قوی، muss استنباط قوی و könnte امکان را نشان می‌دهد. در کاربرد استنباطی، müssen الزام مخاطب را بیان نمی‌کند.",
        listOf(
            "Die Messung dürfte korrekt sein." to "اندازه‌گیری احتمالاً درست است.",
            "Die Tür ist offen. Jemand muss hier gewesen sein." to "در باز است. حتماً کسی اینجا بوده است.",
            "Es könnte zwei Ursachen geben." to "ممکن است دو علت وجود داشته باشد.",
            "Der Befund kann so nicht stimmen." to "نتیجه نمی‌تواند به این صورت درست باشد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14406L, "C1", "حدس دربارهٔ گذشته با مصدر کامل",
        "Partizip II همراه مصدر haben یا sein، زمان پیشین را نسبت به استنباط بیان می‌کند. مجهول کامل با worden sein می‌آید.",
        listOf(
            "Die Klappe könnte sich von allein geöffnet haben." to "ممکن است دریچه خودش باز شده باشد.",
            "Die Pakete dürften gestern eingetroffen sein." to "بسته‌ها احتمالاً دیروز رسیده‌اند.",
            "Das Schild muss nachträglich ersetzt worden sein." to "تابلو حتماً بعداً عوض شده است.",
            "Der Anruf kann nicht vor Mittag erfolgt sein." to "تماس نمی‌تواند پیش از ظهر انجام شده باشد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14407L, "C1", "استدلال امتیازی با wenngleich و gleichwohl",
        "با wenngleich یا obgleich بند وابسته‌ای بساز که مانعِ نتیجه نشده است. gleichwohl در جمله مستقل، برخلاف انتظار را می‌رساند.",
        listOf(
            "Der Befund ist plausibel, wenngleich ein Vergleich noch aussteht." to "یافته پذیرفتنی است، هرچند مقایسه هنوز انجام نشده.",
            "Die Kritik ist berechtigt. Gleichwohl bleibt der Beschluss wirksam." to "نقد موجه است. با این حال تصمیم معتبر می‌ماند.",
            "Der Ansatz mag alt sein, löst aber unser aktuelles Problem." to "این روش شاید قدیمی باشد اما مشکل کنونی را حل می‌کند.",
            "Obgleich sie gewarnt wurden, blieben sie vor Ort." to "با اینکه هشدار گرفته بودند همان‌جا ماندند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14408L, "C1", "بیان حداقل، سقف و احتمال در استدلال",
        "allenfalls سقف یک ادعا و zumindest حداقل را نشان می‌دهد. geschweige denn پس از گزارهٔ منفی، مورد دشوارتر را هم رد می‌کند.",
        listOf(
            "Die Änderung wäre allenfalls im Sommer möglich." to "این تغییر حداکثر در تابستان ممکن است.",
            "Zumindest die Quelle muss genannt werden." to "دست‌کم باید نام منبع ذکر شود.",
            "Ich habe nicht einmal den Entwurf gesehen, geschweige denn die Endfassung." to "حتی پیش‌نویس را ندیده‌ام، چه برسد به نسخه نهایی.",
            "Schon der erste Schritt ist schwierig, der zweite erst recht." to "همان گام اول دشوار است، گام دوم که سخت‌تر.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14409L, "C1", "ترکیب‌های ثابت فعل و اسم در نثر رسمی",
        "در ترکیب‌های ثابت، فعل سبک با اسم و گاهی حرف اضافه معنای خاصی می‌دهد. در بازنویسی معنای کامل ترکیب را منتقل کن.",
        listOf(
            "Der Beirat nimmt zur Planung Stellung." to "شورای مشورتی درباره برنامه‌ریزی موضع می‌گیرد.",
            "Drei Entwürfe kommen in Betracht." to "سه پیش‌نویس قابل بررسی‌اند.",
            "Die Richtlinie tritt im Juni in Kraft." to "دستورالعمل در ژوئن اجرا می‌شود.",
            "Wir stellen die Räume kostenlos zur Verfügung." to "فضاها را رایگان در اختیار می‌گذاریم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14410L, "C1", "زنجیرهٔ وابستگی با Genitiv",
        "چند گروه Genitiv می‌توانند پشت سر هم به اسم‌های متفاوت وابسته شوند. رابطه هسته و وابسته را پیدا کن و از روی آن لایه‌ها را بازنویسی کن.",
        listOf(
            "Die Revision der Aufgaben des Ausschusses dauert an." to "بازنگری وظایف کمیته ادامه دارد.",
            "Die Öffnung der Standorte der Fachhochschule ist geplant." to "بازگشایی شعبه‌های دانشگاه کاربردی برنامه‌ریزی شده است.",
            "Die Interessen der Kunden unserer Partner wurden berücksichtigt." to "منافع مشتری‌های شریکان ما لحاظ شد.",
            "Die Details der Schulung der neuen Mitarbeiterinnen stehen online." to "جزئیات آموزش کارکنان زن جدید روی وب است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14411L, "C1", "وصف الزامی یا امکانی با Gerundiv",
        "Gerundiv از zu و Partizip I صرف‌شده ساخته می‌شود. بافت تعیین می‌کند چیزی باید یا می‌تواند انجام شود.",
        listOf(
            "Die noch zu klärende Frage betrifft die Haftung." to "سؤالی که هنوز باید روشن شود دربارهٔ مسئولیت است.",
            "Der einzuhaltende Mindestabstand ist markiert." to "حداقل فاصله‌ای که باید رعایت شود علامت خورده است.",
            "Die nicht zu vermeidenden Kosten werden aufgeteilt." to "هزینه‌های اجتناب‌ناپذیر تقسیم می‌شوند.",
            "Ein nur schwer zu erklärender Befund blieb offen." to "توضیح یافته‌ای که به‌سختی قابل توضیح بود باز ماند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14412L, "C1", "بیان امکان یا الزام با sein zu",
        "در متن رسمی sein با مصدر دارای zu گاهی الزام و گاهی امکان می‌رساند. قیدهایی مانند zwingend و ohne Hilfe در بافت، برداشت درست را مشخص می‌کنند.",
        listOf(
            "Das Original ist zwingend vorzuzeigen." to "اصل مدرک حتماً باید نشان داده شود.",
            "Der Text ist auch ohne Wörterbuch leicht zu verstehen." to "متن حتی بدون فرهنگ لغت به‌راحتی قابل فهم است.",
            "Der Defekt ist unverzüglich zu melden." to "ایراد باید فوراً گزارش شود.",
            "Der Unterschied ist kaum zu erkennen." to "تفاوت به‌سختی قابل تشخیص است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14413L, "C1", "بیان قابلیت و محدودیت پژوهش",
        "sich lassen با مصدر و صفت‌های bar برای بیان قابلیت کاربرد دارند. در متن پژوهشی، اندازه‌پذیری، تکرارپذیری و قابلیت تعمیم را از هم جدا کن.",
        listOf(
            "Die Abweichung lässt sich mit dem Modell erklären." to "اختلاف را می‌توان با مدل توضیح داد.",
            "Die Änderung ist im Versuch messbar." to "تغییر در آزمایش قابل اندازه‌گیری است.",
            "Der Versuch lässt sich ohne das Gerät nicht wiederholen." to "آزمون را بدون دستگاه نمی‌شود تکرار کرد.",
            "Die Werte sind nicht direkt übertragbar." to "مقدارها مستقیماً قابل تعمیم نیستند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14414L, "C1", "بیان استثنا و پیش‌شرط رسمی",
        "es sei denn استثنا را معرفی می‌کند. vorausgesetzt شرط لازم و andernfalls پیامد رعایت نکردن آن را نشان می‌دهد.",
        listOf(
            "Die Sperre gilt, es sei denn, eine Ausnahme ist bestätigt." to "محدودیت برقرار است مگر استثنایی تأیید شده باشد.",
            "Die Unterlagen bleiben online, vorausgesetzt, dass die Quelle genannt wird." to "مدارک به‌شرط ذکر منبع آنلاین می‌مانند.",
            "Die Angabe ist Pflicht. Andernfalls bearbeiten wir den Antrag nicht." to "ذکر اطلاعات اجباری است. وگرنه درخواست را بررسی نمی‌کنیم.",
            "Unter dieser Voraussetzung stimmen wir zu." to "با این پیش‌شرط موافقت می‌کنیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14415L, "C1", "شرط خلاف واقع با پیامد در زمانی دیگر",
        "شرط ممکن است به گذشته و پیامد فرضی به حال مربوط باشد. شکل Konjunktiv II هر بند را با زمان همان بند هماهنگ کن.",
        listOf(
            "Hätte ich früher zugesagt, wäre ich jetzt Mitglied." to "اگر زودتر پذیرفته بودم الان عضو بودم.",
            "Wenn wir die Kopie behalten hätten, läge sie uns heute vor." to "اگر کپی را نگه داشته بودیم امروز به آن دسترسی داشتیم.",
            "Ohne deine Warnung müssten wir das Gerät jetzt ersetzen." to "اگر هشدار تو نبود الان مجبور بودیم دستگاه را عوض کنیم.",
            "Wäre der Plan schon damals gültig gewesen, hätten wir früher beginnen können." to "اگر طرح آن زمان معتبر بود می‌توانستیم زودتر شروع کنیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14416L, "C1", "مصدر جایگزین در زنجیرهٔ فعلی",
        "فعل وجهی با مصدر وابسته در زمان کامل اغلب مصدر جایگزین می‌گیرد. در بند وابسته، haben صرف‌شده قبل از مصدرها می‌آید.",
        listOf(
            "Wir hätten die Datei öffnen können." to "می‌توانستیم فایل را باز کنیم.",
            "Sie sagt, dass sie länger hat warten müssen." to "می‌گوید مجبور بوده بیشتر صبر کند.",
            "Der Betrieb hat das Gebäude prüfen lassen." to "شرکت ساختمان را داده بررسی کنند.",
            "Er hätte die Quelle prüfen sollen." to "او باید منبع را بررسی می‌کرد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14417L, "C1", "ترتیب زنجیره‌های فعلی در بند وابسته",
        "در مجهول همراه فعل وجهی، Partizip II، werden و فعل وجهی به‌ترتیب می‌آیند. در بند وابستهٔ دارای مصدر جایگزین، فعل کمکی صرف‌شده قبل از زنجیره می‌آید.",
        listOf(
            "Der Zugang soll freigegeben werden." to "قرار است اجازهٔ ورود صادر شود.",
            "Wir prüfen, ob die Waren kontrolliert werden können." to "بررسی می‌کنیم آیا می‌توان کالاها را بازدید کرد.",
            "Die Meldung hätte veröffentlicht werden müssen." to "خبر می‌بایست منتشر می‌شد.",
            "Sie erklärte, dass der Vorgang hätte dokumentiert werden müssen." to "توضیح داد که می‌بایست روند را ثبت می‌کردند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14418L, "C1", "انتقال وابستهٔ سنگین به Nachfeld",
        "پس از پرانتز فعلی می‌توان برخی بندهای وابسته و مقایسه‌ای بلند را آورد. جملهٔ اصلی ابتدا کامل می‌شود و بند بیرونی فعل پایانی خودش را دارد.",
        listOf(
            "Die Behörde hat mitgeteilt, dass sich die Frist verlängert." to "اداره اطلاع داده که مهلت تمدید می‌شود.",
            "Wir sind länger geblieben, als wir geplant hatten." to "بیشتر از آنچه برنامه داشتیم ماندیم.",
            "Er hat darum gebeten, die Akten getrennt aufzubewahren." to "خواهش کرد مدارک را جدا نگه دارند.",
            "Die Gruppen werden sich einigen müssen, bevor der Vertrag gilt." to "گروه‌ها باید پیش از اجرایی شدن قرارداد توافق کنند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14419L, "C1", "برجسته کردن بخش هدف در جمله",
        "erst مقدار یا زمان دیرتر، schon زودتر و lediglich محدود کردن دامنه را می‌رسانند. با nicht …, sondern … بخش درست را در برابر بخش ردشده می‌آوریم.",
        listOf(
            "Der Auftrag kam erst gestern." to "سفارش تازه دیروز رسید.",
            "Wir haben schon heute eine Antwort bekommen." to "همین امروز پاسخ گرفتیم.",
            "Es fehlt lediglich die Unterschrift." to "فقط امضا کم است.",
            "Nicht der Preis, sondern die Lieferzeit war entscheidend." to "ملاک قیمت نبود، زمان تحویل تعیین‌کننده بود.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14420L, "C1", "ارجاع روشن در زنجیرهٔ جمله‌ها",
        "برای ارجاع به اسم، dessen یا deren و ضمیر موصولیِ مناسب به کار می‌روند. برای ارجاع به کل رخداد می‌توان از was یا wo با حرف اضافه استفاده کرد.",
        listOf(
            "Die Quelle, deren Urheber bekannt ist, wird zitiert." to "به منبعی که پدیدآورنده‌اش معلوم است استناد می‌شود.",
            "Die Regel wurde ausgesetzt, was viele überraschte." to "قاعده تعلیق شد و خیلی‌ها تعجب کردند.",
            "Sie stellte den Betrag infrage, woraufhin man neu rechnete." to "او مبلغ را زیر سؤال برد و در نتیجه دوباره حساب کردند.",
            "Die Prüferin nannte einen Kollegen, auf dessen Hilfe sie angewiesen war." to "بازرس نام همکاری را آورد که به کمکش وابسته بود.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14421L, "C1", "رابطهٔ بندها در استدلال",
        "demgegenüber تضاد، demzufolge نتیجه، dabei زمینهٔ همراه و vielmehr تصحیح گزارهٔ قبلی را نشان می‌دهند.",
        listOf(
            "Der erste Kurs ist kostenlos. Demgegenüber verlangt der zweite eine Gebühr." to "دوره اول رایگان است. در مقابل برای دومی هزینه می‌گیرند.",
            "Die Mittel fehlen. Demzufolge kann der Initiativkreis nicht anfangen." to "بودجه نیست. پس گروه طرح نمی‌تواند شروع کند.",
            "Die Teams vergleichen zwei Entwürfe. Dabei achten sie auf die Kosten." to "تیم‌ها دو نسخه را مقایسه می‌کنند. در این کار به هزینه توجه دارند.",
            "Es fehlt nicht an Zeit. Vielmehr mangelt es an Personal." to "مشکل کمبود وقت نیست. در واقع نیرو کم است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14422L, "C1", "ارجاع پیش‌نگر در متن",
        "folgendes و wie folgt پیشاپیش محتوای بعدی را معرفی می‌کنند. ضمیرهایی مانند darauf یا darin می‌توانند بعداً با یک بند وابسته کامل شوند.",
        listOf(
            "Folgendes ist zu beachten: Der Raum bleibt bis zehn zu." to "توجه شود: اتاق تا ده بسته می‌ماند.",
            "Die Regel lautet wie folgt: Jede Kopie braucht ein Datum." to "قاعده این است: هر کپی باید تاریخ داشته باشد.",
            "Der Vorteil besteht darin, dass der Vorgang kürzer wird." to "مزیت در این است که روند کوتاه‌تر می‌شود.",
            "Achten Sie darauf, dass alle Felder lesbar sind." to "دقت کنید همه فیلدها خوانا باشند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14423L, "C1", "حروف اضافهٔ رسمی و حالت اسم",
        "mangels، zwecks و seitens معمولاً Genitiv می‌گیرند. در کاربرد پیش‌اسمی، gemäß و entsprechend با Dativ می‌آیند.",
        listOf(
            "Mangels neuer Beweise wird die Untersuchung beendet." to "به‌خاطر نبود مدرک تازه بررسی پایان می‌یابد.",
            "Zwecks Abstimmung wurde ein weiterer Termin angesetzt." to "برای هماهنگی جلسه دیگری گذاشتند.",
            "Seitens der Aufsicht gab es keinen Einwand." to "از سمت نظارت اعتراضی نبود.",
            "Gemäß den aktuellen Vorgaben sind zwei Kopien erforderlich." to "طبق مقررات جاری دو کپی لازم است.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14424L, "C1", "ساده‌سازی متن اداری",
        "ساخت‌های اسمی مانند Vorlage des Nachweises را به جملهٔ فعلی تبدیل کن. الزام، امکان، زمان و مسئول اقدام را ثابت نگه دار.",
        listOf(
            "Die Vorlage des Originals ist verpflichtend." to "ارائه اصل مدرک اجباری است.",
            "Sie müssen das Original vorlegen." to "باید اصل مدرک را ارائه کنید.",
            "Eine Korrektur kann beantragt werden." to "می‌شود درخواست اصلاح کرد.",
            "Sie können eine Korrektur beantragen." to "می‌توانید درخواست اصلاح کنید.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14425L, "C1", "پرسش بازتابی و روشن‌سازی در مصاحبه",
        "با inwiefern دربارهٔ جهت یا حد، و با anhand welcher Kriterien دربارهٔ معیار بپرس. در پرسش غیرمستقیم جای فعل را در انتها نگه دار.",
        listOf(
            "Wie meinen Sie das genau?" to "دقیقاً منظورتان چیست؟",
            "Inwiefern betrifft das auch kleine Betriebe?" to "این موضوع از چه جهت شرکت‌های کوچک را هم درگیر می‌کند؟",
            "Darf ich fragen, auf welche Angaben Sie sich beziehen?" to "اجازه هست بپرسم به کدام اطلاعات اشاره می‌کنید؟",
            "Könnten Sie erläutern, wer dafür zuständig ist?" to "می‌شود توضیح دهید چه کسی مسئول آن است؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14426L, "C1", "ذره‌های وجهی در گفت‌وگوی حرفه‌ای",
        "denn می‌تواند پیگیری دوستانه را نشان دهد، doch یادآوری یا اعتراض، etwa تعجب در پرسش و wohl حدس را. نقش آن‌ها به لحن و بافت وابسته است.",
        listOf(
            "Wie kommen Sie denn darauf?" to "چطور به این نتیجه رسیده‌اید؟",
            "Wir hatten Sie doch vorab informiert." to "ما که از قبل به شما خبر داده بودیم.",
            "Gab es etwa einen zweiten Entwurf?" to "نکند طرح دومی هم بوده؟",
            "Das wird wohl eine Weile dauern." to "احتمالاً مدتی طول می‌کشد.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14427L, "C1", "بازسازی جملهٔ کوتاه در گفت‌وگو",
        "در پاسخ کوتاه، گوینده بخش قابل‌حدس را حذف می‌کند. هنگام بازنویسی برای صورت‌جلسه، معنای حذف‌شده را با توجه به جملهٔ قبلی کامل کن.",
        listOf(
            "Noch Fragen? – Keine mehr." to "سؤال دیگری هست؟ نه، دیگر نه.",
            "Haben Sie noch Fragen? – Ich habe keine weiteren Fragen." to "آیا سؤال دیگری دارید؟ سؤال دیگری ندارم.",
            "Wohin damit? – Ins Lager." to "این را کجا ببرم؟ به انبار.",
            "Wohin soll ich das bringen? – Bringen Sie es bitte ins Lager." to "این را کجا ببرم؟ لطفاً آن را به انبار ببرید.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14428L, "C1", "فعل‌های کنشی و لحن رسمی",
        "فعل کنشی موضع گوینده را مشخص می‌کند. einräumen پذیرش یک نکته، zurückweisen رد و sich vorbehalten محفوظ داشتن امکان یک اقدام را می‌رساند.",
        listOf(
            "Wir räumen ein, dass die Mitteilung missverständlich war." to "می‌پذیریم که اطلاعیه برداشت اشتباه ایجاد می‌کرد.",
            "Diesen Vorwurf weise ich zurück." to "این اتهام را رد می‌کنم.",
            "Ich möchte zu bedenken geben, dass die Kosten noch offen sind." to "می‌خواهم یادآوری کنم که هزینه‌ها هنوز مشخص نیستند.",
            "Wir behalten uns vor, weitere Belege anzufordern." to "حق درخواست مدارک بیشتری را برای خودمان محفوظ می‌دانیم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14429L, "C1", "هدایت و جمع‌بندی یک ارائه",
        "im Folgenden مسیر ادامه، mit anderen Worten بازگویی و abschließend جمع‌بندی پایانی را مشخص می‌کند. رابطه هر بند را با هدف گفتمانی‌اش بسنج.",
        listOf(
            "Im Folgenden stelle ich die Ergebnisse vor." to "در ادامه نتایج را ارائه می‌کنم.",
            "Zur Veranschaulichung zeige ich ein Beispiel." to "برای ملموس شدن موضوع مثالی نشان می‌دهم.",
            "Mit anderen Worten: Der Plan ist noch nicht endgültig." to "به بیان دیگر، طرح هنوز نهایی نیست.",
            "Abschließend möchte ich zwei Befunde hervorheben." to "در پایان می‌خواهم دو یافته را برجسته کنم.",
        ), "sentenceBuild",
    ),
)
