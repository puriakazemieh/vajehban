package com.kazemieh.vajehban.feature.library.ui

internal val b1AdditionalGrammar = listOf(
    GrammarTopicUi(
        14207L, "B1", "مجهول فرایندی با werden",
        "در مجهول فرایندی توجه روی کار است. برای زمان حال wird یا werden و برای گذشته wurde یا wurden را با Partizip II می‌آوریم. اگر عامل عمل مهم باشد می‌توان آن را با von آورد.",
        listOf(
            "Der Motor wird am Freitag eingebaut." to "موتور جمعه نصب می‌شود.",
            "Die Belege werden digital gespeichert." to "رسیدها دیجیتالی ذخیره می‌شوند.",
            "Der Fehler wurde erst gestern entdeckt." to "خطا تازه دیروز پیدا شد.",
            "Wurden die Lampen von einer Fachfirma montiert?" to "آیا لامپ‌ها را یک شرکت تخصصی نصب کرد؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14208L, "B1", "مجهول با فعل وجهی",
        "برای بیان ضرورت، امکان یا اجازه در مجهول، فعل وجهی را صرف کن و Partizip II و werden را کنار هم بیاور.",
        listOf(
            "Die Rechnung muss noch bezahlt werden." to "صورتحساب هنوز باید پرداخت شود.",
            "Die Nachricht darf nicht weitergeleitet werden." to "اجازه نیست پیام را برای دیگران بفرستند.",
            "Kann dieser Koffer im Zug mitgenommen werden?" to "آیا می‌شود این چمدان را در قطار برد؟",
            "Zwei Stühle mussten ausgetauscht werden." to "باید دو صندلی را عوض می‌کردند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14209L, "B1", "گذشتهٔ پیشین با Plusquamperfekt",
        "برای کاری که پیش از رخداد دیگری در گذشته انجام شده است، از hatte یا war و Partizip II استفاده کن. فعل کمکی همان فعل کمکی پرفکت است ولی در Präteritum می‌آید.",
        listOf(
            "Als ich kam, hatte der Film schon angefangen." to "وقتی رسیدم فیلم از قبل شروع شده بود.",
            "Als sie erwachte, war ihr Bruder schon weggegangen." to "وقتی بیدار شد برادرش قبلاً رفته بود.",
            "Wir hatten vorher noch nie zusammengearbeitet." to "پیش از آن هرگز با هم کار نکرده بودیم.",
            "Hattest du vor der Fahrt genug gegessen?" to "آیا پیش از حرکت به‌اندازهٔ کافی غذا خورده بودی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14210L, "B1", "رابطهٔ زمانی با bevor، nachdem و während",
        "bevor کاری را نشان می‌دهد که بعد از کار جملهٔ اصلی رخ می‌دهد. nachdem به کار قبلی و während به کار هم‌زمان اشاره می‌کند.",
        listOf(
            "Bevor du bezahlst, kontrolliere den Betrag." to "پیش از پرداخت مبلغ را کنترل کن.",
            "Nachdem sie gekocht hatte, räumte sie die Küche auf." to "پس از آشپزی آشپزخانه را مرتب کرد.",
            "Während du telefonierst, warte ich draußen." to "هم‌زمان با تماس تو، من بیرون منتظر می‌مانم.",
            "Hast du den Herd ausgemacht, bevor du gegangen bist?" to "پیش از رفتن اجاق را خاموش کردی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14211L, "B1", "بازه و مرز زمانی با bis، seitdem و sobald",
        "bis پایان انتظار یا یک وضعیت را تعیین می‌کند. seitdem نقطهٔ شروع وضعیتی ادامه‌دار را نشان می‌دهد. sobald برای نخستین زمان ممکن است.",
        listOf(
            "Wir warten, bis alle angekommen sind." to "تا رسیدن همه صبر می‌کنیم.",
            "Seitdem die Straße fertig ist, dauert der Weg kürzer." to "از وقتی خیابان کامل شده مسیر کمتر طول می‌کشد.",
            "Sobald die Tür aufgeht, gehen wir hinein." to "به‌محض باز شدن در وارد می‌شویم.",
            "Bleibst du, bis ich zurückkomme?" to "می‌مانی تا برگردم؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14212L, "B1", "وضعیت فرضی در زمان حال",
        "برای آرزو و وضعیت فرضی می‌توان از صورت‌هایی مانند hätte، wäre، könnte و würde همراه مصدر استفاده کرد. فعل بند wenn در پایان است.",
        listOf(
            "Wenn ich mehr Zeit hätte, würde ich wandern gehen." to "اگر وقت بیشتری داشتم به کوه‌پیمایی می‌رفتم.",
            "Wärest du zu Hause, könnten wir zusammen essen." to "اگر خانه بودی می‌توانستیم با هم غذا بخوریم.",
            "Ich wäre gern im Urlaub." to "کاش در تعطیلات بودم.",
            "Würdest du anders entscheiden, wenn der Preis niedriger wäre?" to "اگر قیمت پایین‌تر بود تصمیم دیگری می‌گرفتی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14213L, "B1", "شرط و پیامد با falls و sonst",
        "falls بند شرطی با فعل پایانی می‌سازد. sonst می‌تواند جملهٔ اصلی را آغاز کند و فعل صرف‌شده بعد از آن می‌آید.",
        listOf(
            "Falls ihr Hilfe braucht, meldet euch." to "اگر کمک لازم داشتید خبر بدهید.",
            "Komm vor zehn, sonst ist die Tür zu." to "قبل از ده بیا، وگرنه در بسته است.",
            "Falls es zu laut wird, gehen wir nach draußen." to "اگر خیلی پرسروصدا شود بیرون می‌رویم.",
            "Sollen wir anrufen, falls der Plan sich ändert?" to "اگر برنامه عوض شد تماس بگیریم؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14214L, "B1", "ضرورت با müssen و brauchen",
        "müssen همراه مصدر بدون zu می‌آید. در ساخت brauchen با nicht، kein یا nur از مصدر با zu استفاده می‌کنیم.",
        listOf(
            "Ich muss den Bericht heute abschicken." to "باید گزارش را امروز بفرستم.",
            "Du brauchst keine neue Karte zu kaufen." to "لازم نیست کارت تازه‌ای بخری.",
            "Sie brauchen nur Ihren Namen einzutragen." to "فقط لازم است نامتان را وارد کنید.",
            "Muss ich den Beleg aufheben?" to "آیا باید رسید را نگه دارم؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14215L, "B1", "ضمیرهای قیدی با da و wo",
        "برای اشاره به چیزها و موضوع‌ها، حرف اضافه را با da ترکیب کن. برای پرسیدن از wo استفاده کن. قبل از واکه r بیاید. برای اشخاص خود حرف اضافه را با ضمیر یا واژهٔ پرسشی بیاور.",
        listOf(
            "Ich freue mich auf morgen. Ich freue mich darauf." to "مشتاق فردا هستم. مشتاق آن هستم.",
            "Worüber habt ihr euch geärgert?" to "از چه ناراحت شدید؟",
            "Ich warte auf Hasan. Auf wen wartest du?" to "منتظر حسنم. منتظر چه کسی هستی؟",
            "Sie träumt von einer Reise und spart dafür." to "آرزوی سفر دارد و برایش پس‌انداز می‌کند.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14216L, "B1", "مالکیت و وابستگی با Genitiv",
        "des برای اسم مذکر یا خنثای مفرد و der برای مؤنث مفرد و جمع می‌آید. بسیاری از اسم‌های مذکر و خنثی در مفرد s یا es می‌گیرند.",
        listOf(
            "Die Mitte des Raumes bleibt frei." to "وسط اتاق خالی می‌ماند.",
            "Der Titel der Zeitung hat sich geändert." to "نام روزنامه تغییر کرده است.",
            "Wegen des Unwetters wurde das Spiel abgesagt." to "بازی به‌علت توفان لغو شد.",
            "Kennst du die Vornamen der Kinder?" to "نام کوچک بچه‌ها را می‌دانی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14217L, "B1", "پیوندهای دوتایی در جمله",
        "entweder … oder برای انتخاب، sowohl … als auch برای جمع، weder … noch برای نفی هر دو و zwar … aber برای پذیرش همراه با مخالفت است.",
        listOf(
            "Wir lernen entweder am Abend oder am Wochenende." to "یا عصر یا آخرهفته درس می‌خوانیم.",
            "Sowohl Nora als auch Ben kennen den Weg." to "هم نورا و هم بن راه را می‌شناسند.",
            "Sie kauft weder Kaffee noch Tee." to "او نه قهوه می‌خرد نه چای.",
            "Es ist zwar spät, aber wir sind noch wach." to "هرچند دیر است هنوز بیداریم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14218L, "B1", "رابطهٔ مقایسه‌ای با je و desto",
        "je و desto دو تغییر وابسته را بیان می‌کنند. صفت یا قید معمولاً تفضیلی است و فعل جملهٔ اصلی پس از گروه desto می‌آید.",
        listOf(
            "Je mehr wir üben, desto weniger Fehler machen wir." to "هرچه بیشتر تمرین کنیم خطاهای کمتری می‌کنیم.",
            "Je näher der Winter kommt, desto kürzer werden die Tage." to "هرچه زمستان نزدیک‌تر شود روزها کوتاه‌تر می‌شوند.",
            "Je länger ich bleibe, desto besser kenne ich die Gegend." to "هرچه بیشتر بمانم منطقه را بهتر می‌شناسم.",
            "Je steiler der Weg ist, desto langsamer gehen wir." to "هرچه شیب راه بیشتر باشد آهسته‌تر می‌رویم.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14219L, "B1", "واگذاری کار و اجازه با lassen",
        "lassen همراه مصدر بدون zu برای سپردن کار به دیگری یا اجازه دادن به کار می‌آید. در پرفکت، همراه یک مصدر دیگر معمولاً به صورت lassen می‌آید.",
        listOf(
            "Wir lassen die Küche streichen." to "آشپزخانه را می‌دهیم رنگ کنند.",
            "Lass die Katze draußen spielen." to "بگذار گربه بیرون بازی کند.",
            "Hat sie die Uhr reparieren lassen?" to "آیا ساعت را داده تعمیر کنند؟",
            "Der Lehrer ließ niemanden früher gehen." to "معلم نگذاشت کسی زودتر برود.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14220L, "B1", "حرف اضافهٔ وابسته به اسم و صفت",
        "بعضی اسم‌ها و صفت‌ها برای کامل شدن به حرف اضافهٔ مشخصی نیاز دارند. حالت پس از آن را هم همراه ترکیب یاد بگیر.",
        listOf(
            "Wir sind an einer Zusammenarbeit interessiert." to "به همکاری علاقه داریم.",
            "Der Erfolg hängt auch vom Wetter ab." to "موفقیت به هوا هم بستگی دارد.",
            "Die Wartezeit war für mich zu lang." to "زمان انتظار برای من زیادی طولانی بود.",
            "Hast du Angst vor lauten Geräuschen?" to "از صداهای بلند می‌ترسی؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14221L, "B1", "بیان رابطهٔ دوطرفه با einander",
        "einander رابطهٔ دوسویه را نشان می‌دهد. اگر فعل حرف اضافه داشته باشد، ساخت‌هایی مانند miteinander و aufeinander را انتخاب کن.",
        listOf(
            "Die Nachbarn grüßen einander jeden Morgen." to "همسایه‌ها هر صبح به هم سلام می‌کنند.",
            "Ihr könnt gut miteinander arbeiten." to "شما می‌توانید خوب با هم کار کنید.",
            "Wir verlassen uns aufeinander." to "ما به هم تکیه می‌کنیم.",
            "Sollen die Kinder gegeneinander spielen?" to "آیا بچه‌ها باید مقابل هم بازی کنند؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14222L, "B1", "پرسش غیرمستقیم و حالت پرسشی",
        "ob برای پرسش بله یا خیر است. در پرسش‌های دیگر واژهٔ پرسشی را نگه دار. wer برای فاعل، wen برای آکوزاتیو و wem برای داتیو است.",
        listOf(
            "Weißt du, ob der Zugang frei ist?" to "می‌دانی آیا راه باز است؟",
            "Frag bitte, wem das Werkzeug gehört." to "لطفاً بپرس ابزار مال چه کسی است.",
            "Wir wissen nicht, wen die Firma einstellen möchte." to "نمی‌دانیم شرکت می‌خواهد چه کسی را استخدام کند.",
            "Ist bekannt, wer die Sitzung leitet?" to "معلوم است چه کسی جلسه را اداره می‌کند؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14223L, "B1", "صرف ضعیف اسم‌های مذکر",
        "اسم‌هایی مانند Kunde و Student در مفرد، خارج از Nominativ، معمولاً n یا en می‌گیرند. صرف این اسم‌ها را با حرف تعریف تمرین کن.",
        listOf(
            "Ein Kunde wartet draußen." to "مشتری‌ای بیرون منتظر است.",
            "Ich rufe den Kunden gleich zurück." to "من همین حالا به مشتری زنگ می‌زنم.",
            "Wir bringen dem Studenten seine Karte." to "کارت دانشجو را برایش می‌بریم.",
            "Der Brief des Kollegen liegt hier." to "نامهٔ همکار اینجاست.",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14224L, "B1", "بیان بدیل و کنش انجام‌نشده",
        "ohne … zu کاری را نشان می‌دهد که انجام نشده است. statt … zu بدیل را نشان می‌دهد. برای فاعل جدا می‌توان بند صرف‌شده با ohne dass یا statt dass آورد.",
        listOf(
            "Er ging hinaus, ohne sich zu verabschieden." to "بدون خداحافظی بیرون رفت.",
            "Statt länger zu warten, rief ich an." to "به‌جای انتظار بیشتر زنگ زدم.",
            "Wir gingen hinein, ohne dass jemand uns sah." to "وارد شدیم بدون اینکه کسی ما را ببیند.",
            "Hat sie die Mail verschickt, ohne sie zu lesen?" to "آیا ایمیل را بی‌آنکه بخواند فرستاد؟",
        ), "sentenceBuild",
    ),
    GrammarTopicUi(
        14225L, "B1", "دامنهٔ نفی با nicht و kein",
        "kein گروه اسمی نکره یا بی‌حرف‌تعریف را منفی می‌کند. nicht فعل، صفت یا بخش مشخصی از جمله را منفی می‌کند.",
        listOf(
            "Sie hat keinen Anspruch auf eine Erstattung." to "او حق بازپرداخت ندارد.",
            "Der Termin findet heute nicht statt." to "قرار امروز برگزار نمی‌شود.",
            "Wir treffen uns nicht am Montag, sondern am Freitag." to "دوشنبه همدیگر را نمی‌بینیم، بلکه جمعه قرار داریم.",
            "Gibt es keine andere Möglichkeit?" to "آیا هیچ راه دیگری وجود ندارد؟",
        ), "sentenceBuild",
    ),
)
