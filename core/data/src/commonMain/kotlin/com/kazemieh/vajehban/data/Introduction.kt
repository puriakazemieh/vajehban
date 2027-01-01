package com.kazemieh.vajehban.data

internal fun greetings() = workshop(1, "آشنایی و خطاب مؤدبانه",
    "برای خودت ich bin، برای مخاطب صمیمی du bist و برای خطاب رسمی Sie sind را به کار ببر. ضمیر رسمی با حرف بزرگ آغاز می‌شود.",
    "خودت را به هم‌کلاسی و سپس به مدرس معرفی کن.", """
    heißen|نام داشتن|Wie [heißt] du?|اسمت چیست؟|heiße|heißen|Ich heiße Mina.|اسمم میناست.
    sein|بودن|Ich [bin] neu hier.|اینجا تازه‌واردم.|bist|sind|Herzlich willkommen!|خیلی خوش آمدی!
    woher|اهل کجا|[Woher] kommst du?|اهل کجا هستی؟|Wann|Wohin|Ich komme aus dem Iran.|اهل ایران هستم.
    der Name|نام|Wie ist [Ihr] Name?|نام شما چیست؟|Ihre|Ihren|Mein Name ist Bauer.|نام من باوئر است.
    der Morgen|صبح|Guten [Morgen], Frau Roth!|صبح بخیر خانم روت!|Abend|Tag|Guten Morgen, Herr Ali!|صبح بخیر آقای علی!
    der Abend|عصر|Guten [Abend], Tom!|عصر بخیر تام!|Morgen|Tag|Hallo, Sara!|سلام سارا!
    danke|متشکرم|Wie geht [es] Ihnen?|حالتان چطور است؟|er|sie|Gut, danke!|خوبم، متشکرم!
    auch|هم|[Bist] du auch im Kurs?|تو هم در دوره هستی؟|Bin|Ist|Ja, heute zum ersten Mal.|بله، امروز برای اولین بار.
    wer|چه کسی|[Wer] ist das?|او کیست؟|Wo|Wann|Das ist meine Freundin.|این دوست من است.
    willkommen|خوش آمدید|Sie [sind] hier willkommen.|اینجا به شما خوشامد می‌گوییم.|seid|bist|Vielen Dank!|بسیار سپاسگزارم!
    morgen|فردا|Bis [morgen], Eva!|تا فردا اوا!|gleich|später|Bis morgen um acht!|تا فردا ساعت هشت!
    auf Wiedersehen|خدانگهدار|Auf [Wiedersehen], Herr Klein!|خدانگهدار آقای کلاین!|Hallo|Morgen|Einen schönen Tag noch!|روز خوبی داشته باشید!
""")

internal fun contact() = workshop(2, "هجی کردن و اطلاعات تماس",
    "در پرسش با wie یا wo، فعل صرف‌شده بعد از واژهٔ پرسشی می‌آید. در پرسش بله‌خیر، فعل را اول بیاور. نشانی‌های این درس ساختگی‌اند.",
    "نامت را هجی کن و نشانی یک شخصیت خیالی را بپرس.", """
    buchstabieren|هجی کردن|Können Sie das [buchstabieren]?|می‌توانید آن را هجی کنید؟|buchstabiert|buchstabiere|Ja, S wie Sonne.|بله، حرف اس مثل اول واژهٔ خورشید در آلمانی.
    der Vorname|نام کوچک|Wie lautet [dein] Vorname?|نام کوچکت چیست؟|deine|deinen|Mein Vorname ist Amir.|نام کوچک من امیر است.
    der Nachname|نام خانوادگی|Ist Weber [Ihr] Nachname?|وبر نام خانوادگی شماست؟|Ihre|Ihren|Nein, ich heiße Webermann.|نه، نامم وبرمان است.
    der Buchstabe|حرف الفبا|Der erste [Buchstabe] ist ein B.|حرف اول ب است.|Punkt|Name|B wie Berlin?|ب مثل برلین؟
    die Adresse|نشانی|Wie ist [Ihre] Adresse?|نشانی شما چیست؟|Ihr|Ihren|Rosenweg zwölf.|کوچهٔ رُز شمارهٔ دوازده.
    die Hausnummer|شمارهٔ ساختمان|Welche [Hausnummer] haben Sie?|شمارهٔ ساختمان شما چند است؟|Stadt|Sprache|Die Nummer ist acht.|شماره هشت است.
    die Postleitzahl|کد پستی|[Ist] die Postleitzahl richtig?|کد پستی درست است؟|Sind|Seid|Eine Ziffer fehlt.|یک رقم کم است.
    die Telefonnummer|شماره تلفن|Hast du meine [Telefonnummer]?|شماره تلفن مرا داری؟|Schule|Tasche|Ja, sie ist gespeichert.|بله، ذخیره شده است.
    die E-Mail|ایمیل|Schreibst du mir [eine] E-Mail?|برایم یک ایمیل می‌نویسی؟|einen|ein|Ja, heute Abend.|بله، امروز عصر.
    der Punkt|نقطه|Kommt hier [ein] Punkt?|اینجا یک نقطه می‌آید؟|eine|einen|Nein, ein Bindestrich.|نه، یک خط تیره.
    wiederholen|تکرار کردن|Bitte [wiederholen] Sie die Nummer.|لطفاً شماره را تکرار کنید.|wiederholst|wiederholt|Null, drei, eins.|صفر، سه، یک.
    laut|با صدای بلند|Kannst du die Adresse [laut] lesen?|می‌توانی نشانی را بلند بخوانی؟|leise|morgen|Ja, aber langsam.|بله، ولی آهسته.
""")

internal fun classroom() = workshop(3, "کلاس و وسایل یادگیری",
    "هر اسم را با حرف تعریف و جمع آن یاد بگیر. حرف تعریف معرفه برای همهٔ اسم‌های جمع die است. در جمع نکره از ein و eine استفاده نمی‌کنیم.",
    "وسایل روی میزت را نام ببر و تعدادشان را بگو.", """
    das Heft|دفتر|Ist das [ein] Heft?|این یک دفتر است؟|eine|einen|Nein, das ist ein Buch.|نه، این یک کتاب است.
    der Stift|قلم|Wo ist [der] Stift?|قلم کجاست؟|die|das|Er liegt auf dem Boden.|روی زمین است.
    die Tafel|تخته|[Die] Tafel ist sauber.|تخته تمیز است.|Der|Das|Jetzt können wir schreiben.|حالا می‌توانیم بنویسیم.
    die Schere|قیچی|Hast du [eine] Schere?|قیچی داری؟|ein|einen|Hier, bitte!|بفرما!
    der Bleistift|مداد|Ich brauche zwei [Bleistifte].|دو مداد لازم دارم.|Bleistift|Bleistiften|Nimm diese beiden.|این دو تا را بردار.
    das Blatt|برگه|Wie viele [Blätter] brauchst du?|چند برگه لازم داری؟|Blatt|Blattes|Drei, bitte.|سه تا، لطفاً.
    das Wörterbuch|فرهنگ لغت|Das [Wörterbuch] ist schwer.|فرهنگ لغت سنگین است.|Hefte|Bücher|Wir benutzen die App.|ما از برنامه استفاده می‌کنیم.
    der Rucksack|کوله‌پشتی|Das ist [mein] Rucksack.|این کوله‌پشتی من است.|meine|meinen|Dein Name steht darauf.|اسمت روی آن نوشته شده است.
    die Aufgabe|تمرین|[Die] Aufgaben sind fertig.|تمرین‌ها تمام شده‌اند.|Das|Der|Sehr gut gemacht!|خیلی خوب انجام دادی!
    das Lineal|خط‌کش|Ist das [dein] Lineal?|این خط‌کش توست؟|deine|deinen|Nein, es gehört Ben.|نه، مال بِن است.
    der Ordner|کلاسور|Hier [sind] drei Ordner.|اینجا سه کلاسور هست.|ist|bin|Einer ist leer.|یکی خالی است.
    die Tasche|کیف|Sind das deine [Taschen]?|این‌ها کیف‌های تو هستند؟|Tasche|Taschens|Nur die rote ist meine.|فقط قرمزه مال من است.
""")

internal fun family() = workshop(4, "خانواده و زبان‌ها",
    "برای بیان داشتن، ich habe و du hast را تمرین کن. حرف آخر ضمیر ملکی را اسم بعد از آن تعیین می‌کند. برای مثال mein Bruder ولی meine Schwester.",
    "دو نفر از یک خانوادهٔ خیالی و زبان‌هایی را که صحبت می‌کنند معرفی کن.", """
    die Schwester|خواهر|[Meine] Schwester spricht Deutsch.|خواهرم آلمانی صحبت می‌کند.|Mein|Meinen|Sie spricht auch Englisch.|او انگلیسی هم صحبت می‌کند.
    der Bruder|برادر|Wo wohnt [dein] Bruder?|برادرت کجا زندگی می‌کند؟|deine|deinen|In einer kleinen Stadt.|در شهری کوچک.
    die Eltern|پدر و مادر|Meine Eltern [leben] in Bonn.|پدر و مادرم در بن زندگی می‌کنند.|lebt|lebst|Meine wohnen in Wien.|پدر و مادر من در وین زندگی می‌کنند.
    die Tochter|دختر خانواده|Wie alt ist [Ihre] Tochter?|دخترتان چند ساله است؟|Ihr|Ihren|Sie ist sechs Jahre alt.|شش ساله است.
    der Sohn|پسر خانواده|[Sein] Sohn spielt gern Fußball.|پسر او فوتبال دوست دارد.|Seine|Seinen|Unser Sohn spielt Tennis.|پسر ما تنیس بازی می‌کند.
    die Geschwister|خواهر و برادر|[Hast] du Geschwister?|خواهر یا برادر داری؟|Hat|Habt|Ja, zwei Brüder.|بله، دو برادر.
    das Kind|کودک|Wir [haben] ein Kind.|یک فرزند داریم.|habt|hat|Wie heißt es?|اسمش چیست؟
    die Großeltern|پدربزرگ و مادربزرگ|[Unsere] Großeltern kommen morgen.|پدربزرگ و مادربزرگ ما فردا می‌آیند.|Unser|Unseren|Wir kochen zusammen.|با هم آشپزی می‌کنیم.
    die Muttersprache|زبان مادری|Persisch [ist] meine Muttersprache.|فارسی زبان مادری من است.|sind|bin|Bei mir ist es Türkisch.|برای من ترکی است.
    sprechen|صحبت کردن|Welche Sprachen [sprichst] du?|به چه زبان‌هایی صحبت می‌کنی؟|spreche|sprecht|Arabisch und Deutsch.|عربی و آلمانی.
    lernen|یاد گرفتن|Meine Mutter [lernt] Spanisch.|مادرم اسپانیایی یاد می‌گیرد.|lernen|lerne|Mein Vater lernt Italienisch.|پدرم ایتالیایی یاد می‌گیرد.
    die Familie|خانواده|[Ist] deine Familie groß?|خانواده‌ات بزرگ است؟|Sind|Bist|Wir sind zu fünft.|ما پنج نفریم.
""")

internal fun schedule() = workshop(6, "از صبح تا شب",
    "در زمان حال، پیشوند فعل جداشدنی در پایان جملهٔ اصلی می‌آید. برای مثال Ich rufe dich an. وقتی جمله را با زمان شروع می‌کنی فعل همچنان در جایگاه دوم است.",
    "برنامهٔ یک روز کاری را به ترتیب تعریف کن.", """
    aufstehen|از خواب برخاستن|Wann stehst du [auf]?|چه وقت از خواب بلند می‌شوی؟|ein|an|Um halb sieben.|ساعت شش و نیم.
    frühstücken|صبحانه خوردن|Morgens [frühstücke] ich früh.|صبح‌ها زود صبحانه می‌خورم.|frühstückt|frühstückst|Ich trinke nur Tee.|من فقط چای می‌نوشم.
    anfangen|شروع شدن|Der Kurs [fängt] gleich an.|کلاس همین حالا شروع می‌شود.|fängst|fangen|Dann gehen wir rein.|پس داخل می‌رویم.
    arbeiten|کار کردن|Wie lange [arbeitest] du heute?|امروز چقدر کار می‌کنی؟|arbeitet|arbeiten|Bis fünf Uhr.|تا ساعت پنج.
    die Pause|استراحت|Wir machen [eine] Pause.|کمی استراحت می‌کنیم.|ein|einen|Ich hole Kaffee.|می‌روم قهوه بیاورم.
    einkaufen|خرید کردن|Nach der Arbeit kaufe ich [ein].|بعد از کار خرید می‌کنم.|ab|auf|Bring bitte Brot mit.|لطفاً نان هم بیاور.
    anrufen|تلفن کردن|Rufst du mich später [an]?|بعداً به من تلفن می‌کنی؟|aus|auf|Ja, nach dem Essen.|بله، بعد از غذا.
    abholen|دنبال کسی رفتن|Ich hole dich um vier [ab].|ساعت چهار دنبالت می‌آیم.|ein|an|Ich warte vor der Tür.|جلوی در منتظر می‌مانم.
    kochen|آشپزی کردن|Wer [kocht] heute Abend?|امشب چه کسی آشپزی می‌کند؟|kochst|kochen|Heute bin ich dran.|امروز نوبت من است.
    fernsehen|تلویزیون تماشا کردن|Abends sehen wir [fern].|عصرها تلویزیون تماشا می‌کنیم.|an|ein|Was seht ihr gern?|دوست دارید چه چیزی ببینید؟
    schlafen|خوابیدن|Das Baby [schläft] schon.|نوزاد دیگر خوابیده است.|schlafen|schläfst|Dann bin ich leise.|پس سروصدا نمی‌کنم.
    der Wecker|ساعت زنگ‌دار|[Der] Wecker klingelt um sechs.|ساعت زنگ‌دار ساعت شش زنگ می‌زند.|Die|Das|Das ist mir zu früh.|برای من خیلی زود است.
""")

internal fun directions() = workshop(7, "پرسیدن مسیر",
    "برای درخواست رسمی، فعل را پیش از Sie بیاور. mit و zu با داتیو به کار می‌روند. zum کوتاه‌شدهٔ zu dem و zur کوتاه‌شدهٔ zu der است.",
    "از یک رهگذر مسیر ایستگاه را بپرس و سه مرحلهٔ مسیر را بازگو کن.", """
    geradeaus|مستقیم|Gehen Sie [geradeaus].|مستقیم بروید.|zurück|hinein|Bis zur Ampel?|تا چراغ راهنمایی؟
    rechts|سمت راست|Biegen Sie [rechts] ab.|به راست بپیچید.|links|später|Gleich hier?|همین‌جا؟
    links|سمت چپ|Die Schule ist [links].|مدرسه سمت چپ است.|rechts|dort|Jetzt sehe ich sie.|حالا آن را می‌بینم.
    die Kreuzung|چهارراه|An der [Kreuzung] halten Sie an.|سر چهارراه توقف کنید.|Schule|Brücke|Und dann nach links?|و بعد به چپ؟
    die Ampel|چراغ راهنمایی|Die Ampel [ist] rot.|چراغ قرمز است.|sind|bist|Wir warten kurz.|کمی منتظر می‌مانیم.
    der Bus|اتوبوس|Wir fahren mit [dem] Bus.|با اتوبوس می‌رویم.|den|der|Welche Linie nehmen wir?|کدام خط را سوار می‌شویم؟
    der Bahnhof|ایستگاه قطار|Wie komme ich [zum] Bahnhof?|چطور به ایستگاه قطار بروم؟|zur|ins|Nehmen Sie die Linie vier.|خط چهار را سوار شوید.
    die Post|ادارهٔ پست|Ich muss [zur] Post.|باید به ادارهٔ پست بروم.|zum|ins|Die ist gleich hier.|درست همین‌جاست.
    zu Fuß|پیاده|Gehen wir [zu] Fuß?|پیاده برویم؟|mit|am|Ja, es sind nur zehn Minuten.|بله، فقط ده دقیقه راه است.
    die Brücke|پل|Überqueren Sie die [Brücke].|از روی پل رد شوید.|Tür|Uhr|Ist der Park dahinter?|پارک پشت آن است؟
    aussteigen|پیاده شدن|Wo steigen wir [aus]?|کجا پیاده می‌شویم؟|ein|um|An der dritten Haltestelle.|ایستگاه سوم.
    die Nähe|نزدیکی|Gibt es hier in der [Nähe] ein Café?|اینجا در نزدیکی کافه هست؟|Nächten|Namen|Ja, dort an der Ecke.|بله، آنجا سر نبش.
""")

internal fun appointment() = workshop(8, "هماهنگی زمان و قرار",
    "برای روز هفته از am و برای ساعت از um استفاده کن. در جمله با فعل مدال، فعل دوم به شکل مصدر در پایان قرار می‌گیرد.",
    "زمانی پیشنهاد بده، زمان نامناسب را رد کن و قرار تازه‌ای بگذار.", """
    der Montag|دوشنبه|Haben Sie [am] Montag Zeit?|دوشنبه وقت دارید؟|um|im|Am Vormittag geht es.|پیش از ظهر امکان دارد.
    die Uhr|ساعت|Wir treffen uns [um] zehn Uhr.|ساعت ده همدیگر را می‌بینیم.|am|im|Ich bin pünktlich da.|به‌موقع آنجا هستم.
    der Termin|وقت ملاقات|Ich brauche [einen] Termin.|وقت ملاقات لازم دارم.|ein|einem|Geht es am Mittwoch?|چهارشنبه امکان دارد؟
    können|توانستن|[Kannst] du morgen kommen?|می‌توانی فردا بیایی؟|Kann|Könnt|Erst ab drei.|تازه از ساعت سه به بعد.
    müssen|باید|Ich [muss] länger arbeiten.|باید بیشتر کار کنم.|musst|müssen|Dann treffen wir uns später.|پس دیرتر همدیگر را می‌بینیم.
    verschieben|به وقت دیگری انداختن|Können wir den Termin [verschieben]?|می‌توانیم وقت را تغییر دهیم؟|verschiebt|verschiebst|Wie wäre es mit Freitag?|جمعه چطور است؟
    absagen|لغو کردن|Leider muss ich [absagen].|متأسفانه باید لغو کنم.|sage|sagst|Schade, bis bald!|حیف شد، به امید دیدار!
    der Nachmittag|بعدازظهر|Passt es [am] Nachmittag?|بعدازظهر مناسب است؟|um|in|Ja, ab vier Uhr.|بله، از ساعت چهار.
    halb|نیم|Es ist [halb] neun.|ساعت هشت و نیم است.|genau|schon|Wir haben noch dreißig Minuten.|هنوز سی دقیقه وقت داریم.
    die Viertelstunde|یک ربع ساعت|Ich komme eine [Viertelstunde] später.|یک ربع دیرتر می‌رسم.|Stunde|Minute|Danke für die Nachricht.|ممنون که خبر دادی.
    pünktlich|سروقت|Bitte kommen Sie [pünktlich].|لطفاً به‌موقع بیایید.|später|morgen|Ja, natürlich.|بله، حتماً.
    bestätigen|تأیید کردن|Können Sie die Uhrzeit [bestätigen]?|می‌توانید ساعت را تأیید کنید؟|bestätigt|bestätigst|Ja, Dienstag um elf.|بله، سه‌شنبه ساعت یازده.
""")

internal fun room() = workshop(9, "خانه و اتاق",
    "برای معرفی چیزی با es gibt مفعول مستقیم بیاور. وقتی سؤال wo است و جای ثابت را توصیف می‌کنی، پس از in و auf و neben از داتیو استفاده کن. شکل کوتاه in dem برابر im است.",
    "اتاق را برای کسی که تصویر را نمی‌بیند توصیف کن.", """
    das Zimmer|اتاق|Hier gibt es [ein] Zimmer.|اینجا یک اتاق هست.|einen|eine|Ist es noch frei?|هنوز خالی است؟
    der Schrank|کمد|Dort steht [ein] Schrank.|آنجا یک کمد قرار دارد.|einen|eine|Der ist sehr groß.|خیلی بزرگ است.
    das Bett|تخت|Das Buch liegt auf [dem] Bett.|کتاب روی تخت است.|den|die|Ich hole es gleich.|الان آن را می‌آورم.
    das Fenster|پنجره|Der Tisch steht am [Fenster].|میز کنار پنجره است.|Fenstern|Fensters|Dort ist es hell.|آنجا روشن است.
    die Lampe|چراغ|Neben dem Bett steht [eine] Lampe.|کنار تخت یک چراغ است.|ein|einer|Mach sie bitte an.|لطفاً آن را روشن کن.
    die Küche|آشپزخانه|Wir essen in [der] Küche.|در آشپزخانه غذا می‌خوریم.|die|den|Ich decke den Tisch.|من میز را می‌چینم.
    das Regal|قفسه|Die Bücher stehen [im] Regal.|کتاب‌ها در قفسه هستند.|ins|ans|Ganz oben?|در بالاترین قسمت؟
    der Teppich|فرش|Es gibt hier [einen] Teppich.|اینجا یک فرش هست.|ein|einem|Welche Farbe hat er?|چه رنگی است؟
    der Schlüssel|کلید|Wo [liegt] mein Schlüssel?|کلیدم کجاست؟|liegen|liegst|Unter der Zeitung.|زیر روزنامه.
    der Balkon|بالکن|Wir sitzen auf [dem] Balkon.|در بالکن نشسته‌ایم.|den|die|Ist es draußen warm?|بیرون گرم است؟
    die Tür|در|Die Schuhe stehen vor [der] Tür.|کفش‌ها جلوی در هستند.|die|dem|Das sind meine.|آن‌ها مال من هستند.
    das Bad|حمام|Das Bad [ist] rechts.|حمام سمت راست است.|bist|sind|Danke, ich sehe es.|ممنون، آن را می‌بینم.
""")

internal fun trip() = workshop(10, "یک سفر کوتاه",
    "در روایت کوتاه از war و hatte استفاده کن. بعد از und و aber ترتیب جملهٔ اصلی حفظ می‌شود. اگر جمله را با gestern شروع کردی فعل صرف‌شده را بلافاصله بعد از آن بیاور.",
    "از یک روز سفر بگو و یک اتفاق خوب و یک مشکل را شرح بده.", """
    gestern|دیروز|Gestern [war] ich in Bremen.|دیروز در برمن بودم.|warst|waren|Wie war die Stadt?|شهر چطور بود؟
    das Wetter|آب‌وهوا|Das Wetter [war] schön.|هوا خوب بود.|wart|waren|Super für einen Spaziergang!|برای پیاده‌روی عالی بود!
    der Zug|قطار|Unser Zug [hatte] Verspätung.|قطارمان تأخیر داشت.|hatten|hattest|Wie lange musstet ihr warten?|چقدر مجبور شدید منتظر بمانید؟
    die Reise|سفر|Die Reise war kurz, [aber] schön.|سفر کوتاه، اما زیبا بود.|denn|weil|Das freut mich.|خوشحالم که این‌طور بود.
    die Zeit|وقت|Wir [hatten] viel Zeit.|وقت زیادی داشتیم.|hatte|hattet|Dann war es entspannt.|پس آرام و بی‌دغدغه بود.
    das Hotel|هتل|[Wart] ihr im Hotel?|در هتل بودید؟|War|Warst|Nein, bei Freunden.|نه، پیش دوستانمان.
    der Strand|ساحل|Am Strand [waren] viele Kinder.|در ساحل بچه‌های زیادی بودند.|war|warst|Sie hatten viel Spaß.|خیلی خوش گذراندند.
    der Ausflug|گردش کوتاه|Wie war [der] Ausflug?|گردش چطور بود؟|die|das|Ein bisschen anstrengend.|کمی خسته‌کننده بود.
    das Foto|عکس|Ich habe ein Foto [und] eine Karte.|یک عکس و یک کارت دارم.|oder|ohne|Zeig mir bitte das Foto.|لطفاً عکس را نشانم بده.
    der Koffer|چمدان|[War] dein Koffer schwer?|چمدانت سنگین بود؟|Waren|Warst|Nein, er war fast leer.|نه، تقریباً خالی بود.
    die Ferien|تعطیلات|Wo [warst] du in den Ferien?|در تعطیلات کجا بودی؟|war|wart|In den Bergen.|در کوهستان.
    zurück|برگشته|Heute [bin] ich zurück.|امروز برگشته‌ام.|bist|sind|Willkommen zu Hause!|به خانه خوش آمدی!
""")
