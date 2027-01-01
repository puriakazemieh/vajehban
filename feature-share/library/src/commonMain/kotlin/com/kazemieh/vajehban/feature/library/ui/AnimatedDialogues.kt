package com.kazemieh.vajehban.feature.library.ui

private val animatedDialogueSource = """
    @20101|A1|یک صندلی آزاد|پرسیدن اینکه صندلی آزاد است یا نه|cafe
    5000|Entschuldigung, ist der Stuhl frei?|ببخشید، این صندلی آزاد است؟
    5000|Ja, natürlich. Setzen Sie sich bitte.|بله، البته. بفرمایید بنشینید.
    5000|Danke. Darf ich meine Tasche hier hinstellen?|ممنون. می‌توانم کیفم را اینجا بگذارم؟
    4000|Ja, da ist genug Platz.|بله، آنجا به‌اندازهٔ کافی جا هست.
    @20102|A1|ساعت کلاس|پرسیدن ساعت شروع و پایان|study
    4000|Wann beginnt der Kurs?|کلاس چه ساعتی شروع می‌شود؟
    5000|Er beginnt um halb neun.|ساعت هشت و نیم شروع می‌شود.
    5000|Und wann ist die Pause?|و زمان استراحت کی است؟
    5000|Die Pause ist um zehn Uhr.|زمان استراحت ساعت ده است.
    @20103|A1|کیف کنار در|پرسیدن محل یک وسیله در خانه|home
    5000|Wo ist meine schwarze Tasche?|کیف مشکی‌ام کجاست؟
    4500|Sie steht neben der Tür.|کنار در است.
    4500|Und wo liegt mein Schlüssel?|و کلیدم کجاست؟
    5000|Der Schlüssel liegt auf dem Tisch.|کلید روی میز است.
    @20104|A1|نوبت در نانوایی|خرید نان و تغییر تعداد|shop
    5000|Guten Morgen. Ich hätte gern drei Brötchen.|صبح بخیر. سه نان کوچک می‌خواهم.
    4500|Möchten Sie noch etwas?|چیز دیگری میل دارید؟
    5500|Ja, bitte ein Brötchen mehr, also vier.|بله، لطفاً یکی بیشتر، یعنی چهار تا.
    5000|In Ordnung. Das macht zwei Euro.|بسیار خب. می‌شود دو یورو.
    @20201|A2|چتر جا مانده|شرح وسایل گمشده و محل تحویل|transit
    6500|Ich habe gestern einen gelben Regenschirm im Bus vergessen.|دیروز یک چتر زرد را در اتوبوس جا گذاشتم.
    5500|Wissen Sie noch, welche Linie es war?|یادتان هست کدام خط بود؟
    6000|Ja, die Linie acht Richtung Bahnhof.|بله، خط هشت به سمت ایستگاه قطار.
    6500|Fragen Sie morgen noch einmal im Fundbüro nach.|لطفاً فردا دوباره از بخش اشیای گمشده بپرسید.
    @20202|A2|تعویض اندازه|درخواست تعویض یک کالای خریداری‌شده|shop
    5500|Die Jacke ist mir zu klein. Kann ich sie umtauschen?|کاپشن برایم کوچک است. می‌توانم عوضش کنم؟
    5500|Ja, wenn Sie den Kassenbon dabeihaben.|بله، اگر رسید خرید را همراه داشته باشید.
    5500|Hier ist der Bon. Gibt es die Jacke in Größe L?|رسید اینجاست. از این کاپشن سایز L دارید؟
    5500|Einen Moment, ich schaue im Lager nach.|یک لحظه، در انبار بررسی می‌کنم.
    @20203|A2|قرار تازه|جابجاکردن قرار بدون از دست دادن اطلاعات|city
    5500|Ich kann am Dienstag leider nicht zur Sprechstunde kommen.|متأسفانه سه‌شنبه نمی‌توانم به وقت ملاقات بیایم.
    5500|Passt Ihnen stattdessen Donnerstag um zehn?|پنجشنبه ساعت ده به‌جایش برایتان مناسب است؟
    5000|Ja. Soll ich die Unterlagen wieder mitbringen?|بله. مدارک را دوباره بیاورم؟
    5500|Bitte bringen Sie nur den Ausweis mit.|لطفاً فقط کارت شناسایی‌تان را بیاورید.
    @20204|A2|استراحت در سفر|درخواست اتاق آرام در هتل|home
    5500|Wir haben ein Zimmer für zwei Nächte gebucht.|برای دو شب اتاق رزرو کرده‌ایم.
    5500|Ihr Zimmer liegt im zweiten Stock, zur Straße hin.|اتاقتان طبقهٔ دوم، رو به خیابان است.
    6000|Gibt es vielleicht ein ruhigeres Zimmer zum Hof?|ممکن است اتاق ساکت‌تری رو به حیاط داشته باشید؟
    6500|Ja, ich kann Ihnen eines zum gleichen Preis anbieten.|بله، می‌توانم اتاقی با همان قیمت پیشنهاد بدهم.
    @20301|B1|برگه‌ای که کم است|مدرک ناقص در درخواست اداری|city
    6500|Die Kopie liegt vor, aber das Original fehlt noch.|رونوشت موجود است، ولی اصل مدرک هنوز کم است.
    7000|Kann ich das Original nächste Woche nachreichen, ohne einen neuen Termin zu buchen?|می‌توانم اصل مدرک را هفتهٔ بعد تحویل بدهم، بی‌آنکه وقت تازه‌ای بگیرم؟
    6500|Ja. Geben Sie dabei bitte die Nummer Ihrer Anfrage an.|بله. لطفاً هنگام تحویل شمارهٔ درخواستتان را هم ذکر کنید.
    6000|Dann kann der Schalter das Dokument schneller zuordnen.|آن وقت باجه می‌تواند مدرک را سریع‌تر به پروندهٔ درست وصل کند.
    @20302|B1|بلیت دیرتر|مذاکره دربارهٔ مسیر جایگزین|transit
    6500|Mein Anschluss ist abgefahren, obwohl der erste Zug Verspätung hatte.|قطار بعدی‌ام رفته، با اینکه قطار اول تأخیر داشت.
    6500|Sie können in zwanzig Minuten über Erfurt weiterfahren.|می‌توانید بیست دقیقهٔ دیگر از مسیر ارفورت ادامه بدهید.
    6500|Gilt meine Fahrkarte auch für diese Verbindung?|آیا بلیتم برای این مسیر هم معتبر است؟
    6500|Fragen Sie bitte das Personal, bevor Sie einsteigen.|لطفاً قبل از سوارشدن از کارکنان سؤال کنید.
    @20303|B1|تقسیم کار در خانه|گفت‌وگوی سازنده برای توافق|home
    6500|Wir haben gestern beide eingekauft und trotzdem fehlt Brot.|دیروز هر دو خرید کردیم و بااین‌حال نان نداریم.
    6500|Lass uns eine gemeinsame Liste anlegen, damit wir nichts doppelt kaufen.|بیایید یک فهرست مشترک درست کنیم تا چیزی را دوبار نخریم.
    6500|Einverstanden. Ich schreibe auch dazu, was schon im Schrank steht.|موافقم. من چیزهایی را که از قبل در کمد هست هم می‌نویسم.
    5500|Dann prüfen wir die Liste jeweils vor dem Losgehen.|پس هربار قبل از بیرون رفتن فهرست را چک می‌کنیم.
    @20304|B1|یک ساعت جابه‌جایی|تغییر شیفت با اطلاع همکار|work
    6500|Wegen meines Abendkurses möchte ich die Schicht am Mittwoch tauschen.|به‌خاطر کلاس عصرم می‌خواهم شیفت چهارشنبه را عوض کنم.
    6500|Ich könnte am Mittwoch übernehmen, wenn du am Freitag Zeit hast.|اگر جمعه وقت داشته باشی، می‌توانم چهارشنبه جای تو کار کنم.
    6500|Das passt. Ich trage den Tausch in die Liste ein.|برایم مناسب است. جابه‌جایی را در فهرست می‌نویسم.
    6500|Sag bitte auch der Schichtleitung Bescheid, damit sie planen kann.|لطفاً به سرپرست شیفت هم خبر بده تا بتواند برنامه‌ریزی کند.
    @20401|B2|رسید تحویل|ثبت تفاوت موجودی قبل از پذیرش کالا|work
    7000|Laut Lieferschein sollten zwölf Kisten angekommen sein. Ich zähle aber nur elf.|طبق رسید تحویل باید دوازده صندوق رسیده باشد، ولی فقط یازده تا می‌شمارم.
    7200|Dann vermerken wir die Abweichung sofort, bevor wir die Lieferung bestätigen.|پس پیش از تأیید محموله، همان موقع اختلاف را ثبت می‌کنیم.
    6500|Soll ich zuerst die Nummern der vorhandenen Kisten abgleichen?|اول شمارهٔ صندوق‌های موجود را تطبیق بدهم؟
    7000|Ja. Damit können wir genau angeben, welche Kiste fehlt.|بله. این‌طوری می‌توانیم دقیقاً مشخص کنیم کدام صندوق کم است.
    @20402|B2|طرح آزمایشی محله|تفکیک هدف و معیار سنجش|city
    7000|Der Vorschlag sieht vor, die Straße sonntags versuchsweise für Autos zu sperren.|پیشنهاد این است که خیابان یکشنبه‌ها آزمایشی به روی خودروها بسته شود.
    7000|Woran wollen wir erkennen, ob der Versuch den Anwohnern hilft?|از کجا می‌خواهیم بفهمیم این آزمایش به ساکنان کمک می‌کند؟
    7500|Wir vergleichen Beschwerden und Verkehrszahlen vor dem Versuch mit denen während der Sperrung.|شکایت‌ها و آمار تردد پیش از آزمایش را با زمان مسدودی مقایسه می‌کنیم.
    7000|Die endgültige Entscheidung fällt dann erst nach der Auswertung.|پس تصمیم نهایی بعد از ارزیابی گرفته می‌شود.
    @20403|B2|زمان تحویل پروژه|تفکیک تعهد اصلی و اصلاح اختیاری|study
    7500|In der aktuellen Fassung sind alle Pflichtteile enthalten, nicht jedoch die zusätzlichen Grafiken.|نسخهٔ فعلی همهٔ بخش‌های الزامی را دارد، اما نمودارهای اضافی هنوز در آن نیستند.
    7000|Können wir die Fassung abgeben und die Grafiken später ergänzen?|می‌توانیم این نسخه را تحویل بدهیم و نمودارها را بعداً اضافه کنیم؟
    7300|Sofern die Lehrkraft zustimmt, reicht die aktuelle Fassung für die Frist aus.|اگر مدرس موافق باشد، نسخهٔ فعلی برای رعایت مهلت کافی است.
    6300|Ich frage nach und halte die Antwort schriftlich fest.|می‌پرسم و پاسخ را کتبی ثبت می‌کنم.
    @20404|B2|ارتقای اتاق رزرو|تأیید شرایط تغییر پیش از پرداخت|home
    7000|Wir könnten Ihre Buchung auf ein größeres Zimmer umstellen, allerdings gegen einen Aufpreis.|می‌توانیم رزروتان را به اتاق بزرگ‌تری تغییر بدهیم، البته با هزینهٔ اضافی.
    7000|Würde sich dadurch auch die Frist für eine kostenlose Stornierung ändern?|با این تغییر مهلت لغو رایگان هم عوض می‌شود؟
    7000|Nein, die bisherige Frist bleibt bestehen. Nur der Zimmerpreis ändert sich.|خیر، مهلت قبلی برقرار می‌ماند. فقط هزینهٔ اتاق تغییر می‌کند.
    6500|Dann schicken Sie mir bitte beide Angaben vor der Bestätigung schriftlich.|پس لطفاً هر دو مورد را قبل از تأیید به‌صورت کتبی برایم بفرستید.
    @20501|C1|منبع یک ادعا|نقل گزارش با نسبت دادن منبع و حد نتیجه‌گیری|study
    7000|Die Initiative erklärt, die Belastung am Platz habe während des Wochenendes zugenommen.|گروه شهروندان اعلام می‌کند فشار ناشی از آلودگی در میدان طی آخر هفته افزایش یافته است.
    7500|Die Stadt verweist dagegen auf Messungen an Werktagen, die einen anderen Verlauf zeigen.|شهرداری در مقابل به سنجش روزهای کاری استناد می‌کند که روند دیگری را نشان می‌دهد.
    7600|Lässt sich aus beiden Befunden ein gemeinsamer Trend ableiten?|آیا می‌توان از هر دو یافته روند مشترکی نتیجه گرفت؟
    7600|Nur wenn die Messzeiträume vergleichbar sind. Bis dahin sollten wir die Befunde getrennt darstellen.|فقط اگر بازه‌های اندازه‌گیری قابل مقایسه باشند. تا آن زمان باید یافته‌ها را جدا ارائه کنیم.
    @20502|C1|شرط استفاده از سالن|بازنویسی یک شرط رسمی برای مخاطب عمومی|city
    7300|Die Freigabe erfolgt unter dem Vorbehalt, dass die Fluchtwege jederzeit frei bleiben.|مجوز استفاده به این شرط صادر می‌شود که مسیرهای خروج اضطراری همیشه باز بمانند.
    7300|Wie könnten wir diesen Satz für die Besucherinnen verständlicher formulieren?|چطور می‌توانیم این جمله را برای بازدیدکنندگان روشن‌تر بیان کنیم؟
    7200|Wir lassen die Erklärung zur Freigabe stehen und nennen dann die konkrete Pflicht.|توضیح مربوط به مجوز را نگه می‌داریم و بعد الزام مشخص را می‌گوییم.
    7500|Zum Beispiel: Der Saal darf genutzt werden. Bitte stellen Sie nichts auf die Fluchtwege.|مثلاً: استفاده از سالن مجاز است. لطفاً چیزی در مسیرهای خروج اضطراری نگذارید.
    @20503|C1|دامنهٔ یک نمونه|ذکر محدودیت پیش از نتیجه‌گیری|work
    7300|An zwei Standorten wurde die Bearbeitungszeit kürzer. Daraus folgt noch keine Verbesserung im ganzen Betrieb.|در دو محل زمان بررسی کوتاه‌تر شده است. هنوز نمی‌توان از این نتیجه بهبود کل شرکت را برداشت کرد.
    7500|Dann nennen wir im Bericht ausdrücklich, welche Standorte beobachtet wurden.|پس در گزارش صریحاً می‌نویسیم کدام محل‌ها بررسی شدند.
    7000|Wir brauchen außerdem einen Hinweis auf den kurzen Erhebungszeitraum.|لازم است به کوتاهی مدت گردآوری داده‌ها هم اشاره کنیم.
    7300|Einverstanden. So wird klar, was belegt ist und welche Fragen noch offen sind.|موافقم. این‌طور روشن می‌شود چه چیزی شاهد دارد و چه پرسش‌هایی هنوز بازند.
    @20504|C1|تأخیر و جبران|دادن خبر بد با زمان‌بندی واقع‌بینانه|transit
    7300|Die Auslieferung wird voraussichtlich erst am Freitag möglich sein.|به احتمال زیاد، تحویل تازه جمعه ممکن می‌شود.
    7300|Können Sie Freitag verbindlich zusagen, oder ist das nur eine Schätzung?|می‌توانید جمعه را قطعی اعلام کنید، یا این فقط برآورد است؟
    7300|Es ist eine Schätzung. Sobald der Ersatztransport bestätigt ist, melden wir uns schriftlich.|برآورد است. به‌محض تأیید حمل جایگزین، به‌صورت کتبی اطلاع می‌دهیم.
    7000|Dann vereinbaren wir eine Rückmeldung bis morgen Mittag, unabhängig vom Stand der Planung.|پس قرار می‌گذاریم فارغ از وضعیت برنامه‌ریزی تا فردا ظهر خبر بدهید.
    @20601|C2|اصطلاح در لحن رسمی|پیدا کردن معادل بدون تغییر لحن|study
    7500|Er sagt, der Vorschlag greife zu kurz. Ich würde das als sachlichen Einwand übersetzen.|می‌گوید پیشنهاد همهٔ جوانب را در نظر نمی‌گیرد. من آن را به‌صورت یک ایراد خنثی ترجمه می‌کنم.
    7500|In diesem Gespräch wäre eine spöttische Formulierung tatsächlich zu scharf.|در این گفت‌وگو واقعاً تعبیر تمسخرآمیز بیش از حد تند خواهد بود.
    7400|Wir benennen also die Reichweite der Kritik, ohne den Sprecher aggressiver wirken zu lassen.|پس دامنهٔ نقد را مشخص می‌کنیم، بی‌آنکه گوینده را تهاجمی‌تر نشان بدهیم.
    8000|Genau. Eine gelungene Übersetzung hält nicht nur die Aussage, sondern auch die Beziehung im Gespräch fest.|دقیقاً. ترجمهٔ خوب هم جان گفته را حفظ می‌کند و هم رابطهٔ افراد در گفت‌وگو را.
    @20602|C2|توجه به یک قید|پیدا کردن حذف کم‌نما اما اثرگذار|work
    7500|Im Entwurf heißt es, die Maßnahme werde vorerst nicht umgesetzt. In der Kurzfassung fehlt vorerst.|در پیش‌نویس گفته اقدام فعلاً اجرا نمی‌شود. عبارت «فعلاً» از خلاصه حذف شده است.
    7600|Dadurch kann der Eindruck entstehen, die Umsetzung sei grundsätzlich ausgeschlossen.|این تغییر می‌تواند این تصور را ایجاد کند که اجرا در اصل منتفی است.
    7200|Dann brauchen wir die zeitliche Einschränkung auch in der kürzeren Version.|پس باید محدودیت زمانی را در نسخهٔ کوتاه‌تر هم حفظ کنیم.
    7500|Gut. Kürzen dürfen wir, solange dabei der Geltungsbereich der Aussage erhalten bleibt.|بسیار خوب. کوتاه کردن مجاز است به شرطی که دامنهٔ اعتبار گزاره حفظ شود.
    @20603|C2|یک تأیید ظاهری|فهم تفاوت رضایت، سکوت و تأیید|city
    7300|Man könnte sagen, dass der Ausschuss den Vorschlag widerspruchslos zur Kenntnis genommen hat.|می‌شود گفت کمیته بدون ابراز مخالفت از پیشنهاد مطلع شده است.
    7500|Das ist aber keine Zustimmung. Mehrere Mitglieder wollten die Unterlagen erst noch prüfen.|اما این موافقت نیست. چند عضو می‌خواستند ابتدا مدارک را بررسی کنند.
    7500|In der Mitteilung sollte also weder von Ablehnung noch von einem Konsens die Rede sein.|پس در اطلاعیه نباید نه از رد پیشنهاد و نه از توافق صحبت شود.
    7400|Schreiben wir: Der Vorschlag wurde vorgestellt. Eine Entscheidung steht noch aus.|بنویسیم: پیشنهاد ارائه شد. تصمیم هنوز گرفته نشده است.
    @20604|C2|پاسخ بدون پیش‌داوری|بازگویی انصاف‌آمیز یک نظر مخالف|cafe
    7500|Wenn ich Sie richtig verstehe, beanstanden Sie nicht das Ziel, sondern die vorgesehene Finanzierung.|اگر درست فهمیده‌ام، اعتراض شما به هدف نیست، بلکه به شیوهٔ تأمین مالی است.
    7700|Genau. Ich möchte vermeiden, dass wir langfristige Ausgaben mit einer einmaligen Einnahme decken.|دقیقاً. می‌خواهم از تأمین مخارج بلندمدت با درآمدی یک‌باره پرهیز کنیم.
    7800|Dann sollten wir diesen Einwand nicht als generelle Gegnerschaft zum Vorhaben darstellen.|پس نباید این ایراد را مخالفت کلی با طرح جلوه دهیم.
    7900|Einverstanden. Wir halten sowohl das gemeinsame Ziel als auch den offenen Finanzierungspunkt fest.|موافقم. هم هدف مشترک و هم مسئلهٔ مالی حل‌نشده را ثبت می‌کنیم.
""".trimIndent()

internal val animatedDialogues: List<VideoLessonUi> = animatedDialogueSource.split('@')
    .filter { it.isNotBlank() }
    .map { section ->
        val (id, level, title, summary, scene) = section.trim().lineSequence().first().split('|')
        val cues = section.trim().lineSequence().drop(1).map { line ->
            line.split('|').also { require(it.size == 3 && it.none(String::isBlank)) }
        }.toList()
        val clip = TimedClip(ClipScene.valueOf(scene.uppercase()), cues.map { it.first().toLong() })
        VideoLessonUi(id.toLong(), level, title, clipTimeText(clip.durationMs), summary,
            cues.map { it[1] to it[2] }, timedClip = clip)
    }
