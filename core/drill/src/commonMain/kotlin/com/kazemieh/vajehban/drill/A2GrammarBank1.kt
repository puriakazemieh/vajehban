package com.kazemieh.vajehban.drill

internal val a2GrammarBank1 = """
    [3] حالت اسم را از نقش آن در جمله یا از حرف اضافه پیش از آن تشخیص بده.
    Der Pilot grüßt … Mechaniker.|den|der|dem|خلبان به تعمیرکار سلام می‌کند.
    Mia zeigt … Nachbarn den Brief.|dem|den|der|میا نامه را به همسایه نشان می‌دهد.
    … Wind ist heute stark.|Der|Den|Dem|باد امروز شدید است.
    Die Farbe … Wagens ist weiß.|des|dem|den|رنگ خودرو سفید است.
    Nico antwortet … Kind.|dem|das|den|نیکو به کودک پاسخ می‌دهد.
    Wir hören … Vogel im Hof.|den|der|dem|صدای پرنده را در حیاط می‌شنویم.
    Die Tasche gehört … Besucherin.|der|die|den|کیف مال خانم بازدیدکننده است.
    Nimm bitte … Rechnung mit.|die|der|dem|لطفاً صورتحساب را همراه ببر.
    Am Ende … Weges steht eine Bank.|des|dem|den|در پایان مسیر یک نیمکت هست.
    Die Mütze steht … Jungen gut.|dem|der|den|کلاه به پسر می‌آید.
    Du kannst … Licht ausschalten.|das|dem|des|می‌توانی چراغ را خاموش کنی.
    Der Hund folgt … Frau zum Tor.|der|die|den|سگ دنبال زن تا دروازه می‌رود.
    Die Tür … Busses ist offen.|des|dem|den|درِ اتوبوس باز است.
    … Gast aus Kiel kommt zuerst.|Der|Dem|Den|مهمان اهل کیل اول می‌رسد.
    Sie bringt … Kindern frisches Obst.|den|der|das|او برای بچه‌ها میوهٔ تازه می‌آورد.
    Ich gebe … Mädchen das Spiel zurück.|dem|das|den|بازی را به دختر پس می‌دهم.
    Der Fotograf sieht … Wolke.|die|der|dem|عکاس ابر را می‌بیند.
    Der Name … Hotels steht auf der Karte.|des|dem|den|نام هتل روی کارت نوشته شده است.
    Das Fahrrad gehört … Fahrer.|dem|den|der|دوچرخه مال راننده است.
    Lena findet … Schlüssel unter der Zeitung.|den|dem|der|لنا کلید را زیر روزنامه پیدا می‌کند.
    [4] حرف اضافهٔ دوحالته برای مکان ثابت داتیو و برای مقصد آکوزاتیو می‌گیرد.
    Die Katze schläft unter … Sessel.|dem|den|das|گربه زیر صندلی خوابیده است.
    Die Katze kriecht unter … Sessel.|den|dem|der|گربه به زیر صندلی می‌خزد.
    Der Besen steht hinter … Tür.|der|die|den|جارو پشت در قرار دارد.
    Stell den Besen hinter … Tür.|die|der|dem|جارو را پشت در بگذار.
    Das Schild hängt neben … Fenster.|dem|das|den|تابلو کنار پنجره آویزان است.
    Häng das Schild neben … Fenster.|das|dem|den|تابلو را کنار پنجره آویزان کن.
    Wir warten vor … Kino.|dem|das|den|ما جلوی سینما منتظریم.
    Wir treten vor … Kino und warten dort.|das|dem|den|به جلوی سینما می‌رویم و آنجا منتظر می‌مانیم.
    Die Uhr hängt an … Wand.|der|die|den|ساعت به دیوار آویزان است.
    Er hängt die Uhr an … Wand.|die|der|dem|او ساعت را به دیوار می‌زند.
    Nora sitzt zwischen … Stühlen.|den|die|das|نورا میان صندلی‌ها نشسته است.
    Nora setzt sich zwischen … Stühle.|die|den|dem|نورا بین صندلی‌ها می‌نشیند.
    Die Mappe liegt in … Regal.|dem|das|den|پوشه در قفسه قرار دارد.
    Leg die Mappe in … Regal.|das|dem|den|پوشه را در قفسه بگذار.
    Das Flugzeug bleibt über … See.|dem|den|der|هواپیما بالای دریاچه می‌ماند.
    Der Pilot fliegt vom Ufer über … See hinaus.|den|dem|der|خلبان از ساحل به بالای دریاچه پرواز می‌کند.
    Die Tasse steht auf … Tisch.|dem|den|das|فنجان روی میز است.
    Ich stelle die Tasse auf … Tisch.|den|dem|das|فنجان را روی میز می‌گذارم.
    Die Schuhe stehen vor … Wohnungstür.|der|die|den|کفش‌ها جلوی در آپارتمان هستند.
    Stell deine Schuhe vor … Wohnungstür.|die|der|dem|کفش‌هایت را جلوی در آپارتمان بگذار.
    [10] زمان پرفکت از فعل کمکیِ صرف‌شده و صورت گذشتهٔ فعل اصلی ساخته می‌شود.
    Der Hausmeister … die Klingel geprüft.|hat|ist|haben|سرایدار زنگ را بررسی کرده است.
    Laleh und Yara … nach dem Konzert heimgegangen.|sind|haben|seid|لاله و یارا بعد از کنسرت به خانه رفتند.
    Ich bin noch eine Stunde am Meer ….|geblieben|bleiben|gebleibt|یک ساعت دیگر کنار دریا ماندم.
    Wir haben mit der Kursleiterin ….|gesprochen|gesprecht|sprechen|با مسئول دوره صحبت کردیم.
    Wann … du den Brief abgeschickt?|hast|bist|hat|چه زمانی نامه را فرستادی؟
    Mein Bruder … heute erst spät aufgestanden.|ist|hat|sind|برادرم امروز دیر از جا بلند شد.
    Habt ihr den Eingang …?|gefunden|gefindet|finden|ورودی را پیدا کردید؟
    Ich bin noch nie in Porto ….|gewesen|gesein|seiend|تا حالا در پورتو نبوده‌ام.
    Die Nachbarn … ihre Pflanzen gegossen.|haben|sind|habt|همسایه‌ها به گیاهانشان آب دادند.
    Marta ist an der letzten Haltestelle ….|eingestiegen|einsteigen|eingestiegt|مارتا در آخرین ایستگاه سوار شد.
    Er hat seiner Tante eine Karte ….|geschickt|geschicken|schicken|او برای خاله‌اش کارت فرستاد.
    Ich … zwei Stunden durch die Stadt gelaufen.|bin|habe|sind|دو ساعت در شهر پیاده‌روی کردم.
    Die Kinder haben einen Plan ….|gezeichnet|gezeichnen|zeichnen|بچه‌ها یک نقشه کشیدند.
    Ihr … ohne Jacken losgegangen.|seid|habt|sind|شما بدون کاپشن راه افتادید.
    Der Bus ist an der Ampel rechts ….|abgebogen|abbiegen|abgebiegt|اتوبوس سر چراغ راهنمایی به راست پیچید.
    Ich … meinen Termin abgesagt.|habe|bin|hat|وقتم را لغو کردم.
    Er hat die Tassen in den Schrank ….|eingeräumt|eingeräumen|einräumen|او فنجان‌ها را در کمد چید.
    Um acht … alle Besucher gegangen.|sind|haben|hat|ساعت هشت همهٔ بازدیدکنندگان رفتند.
    Luca hat beim Laufen seine Mütze ….|verloren|verliert|gevorloren|لوکا هنگام دویدن کلاهش را گم کرد.
    Die Praxis … mir gestern geantwortet.|hat|ist|hast|مطب دیروز جوابم را داد.
    [11] قرینهٔ گذشته کمک می‌کند صورت Präteritum را انتخاب کنی. فعل را با فاعل هم هماهنگ کن.
    Gestern … ich beim Bäcker.|war|bin|waren|دیروز در نانوایی بودم.
    Letzte Woche … wir im Theater.|waren|war|warst|هفتهٔ قبل به تئاتر رفتیم.
    Am Montag … du viel zu tun.|hattest|hast|hatte|دوشنبه کار زیادی داشتی.
    Früher … unser Haus keinen Balkon.|hatte|haben|hat|قبلاً خانه‌مان بالکن نداشت.
    Als Kind … meine Schwester schon gut schwimmen.|konnte|kann|konnten|خواهرم در کودکی خوب شنا می‌کرد.
    Gestern … die Arbeiter draußen warten.|mussten|müssen|musstet|دیروز کارگران مجبور بودند بیرون منتظر بمانند.
    Ich … früher Lokführerin werden.|wollte|will|wolltest|قبلاً می‌خواستم رانندهٔ قطار شوم.
    An der alten Schule … wir im Hof Ball spielen.|durften|dürfen|durftet|در مدرسهٔ قبلی اجازه داشتیم در حیاط توپ‌بازی کنیم.
    Letzten Freitag … ich um sechs dort sein.|sollte|soll|sollten|جمعهٔ گذشته باید ساعت شش آنجا می‌بودم.
    … ihr am Sonntag zu Hause?|Wart|Waren|Seid|یکشنبه خانه بودید؟
    Unsere Freunde … damals kein Auto.|hatten|habt|hattet|دوستانمان آن زمان خودرو نداشتند.
    Warum … du gestern so früh aufstehen?|musstest|musst|musste|چرا باید دیروز آن‌قدر زود بیدار می‌شدی؟
    … das Wasser heute Morgen kalt?|War|Seid|Waren|آب امروز صبح سرد بود؟
    Ihr … die Datei gestern nicht öffnen.|konntet|könnt|konnte|شما دیروز نتوانستید فایل را باز کنید.
    Wir … am Sonntag eigentlich grillen.|wollten|wollt|wollte|قرار بود یکشنبه در اصل کباب درست کنیم.
    … Emil als Kind so lange wach bleiben?|Durfte|Darf|Durftest|امیل در کودکی اجازه داشت آن‌قدر بیدار بماند؟
    Mein Großvater … früher einen kleinen Laden.|hatte|hattest|haben|پدربزرگم قبلاً مغازهٔ کوچکی داشت.
    … du vorhin im Garten?|Warst|War|Bist|چند دقیقه پیش در باغ بودی؟
    Die Schüler … damals ihre Bücher selbst kaufen.|sollten|sollt|sollte|آن زمان قرار بود دانش‌آموزان کتاب‌هایشان را خودشان بخرند.
    Bei dem Lärm … ich gestern nicht einschlafen.|konnte|können|konntet|دیروز با آن سروصدا نتوانستم به خواب بروم.
    [12] ضمیر مفعولی را با حالت فعل یا حرف اضافه و با مرجع ضمیر هماهنگ کن.
    Kannst du … morgen abholen?|mich|mir|ich|می‌توانی فردا دنبال من بیایی؟
    Ich zeige … gleich den Weg.|dir|dich|du|همین حالا راه را به تو نشان می‌دهم.
    Wo ist dein Cousin? Ich habe … gesucht.|ihn|ihm|er|پسرعمویت کجاست؟ دنبالش گشتم.
    Hier ist der Brief für Emil. Gib ihn … bitte gleich.|ihm|ihn|er|این نامه برای امیل است. لطفاً همین حالا آن را به او بده.
    Nora kommt später. Wir sehen … im Café.|sie|ihr|ihnen|نورا دیرتر می‌آید. او را در کافه می‌بینیم.
    Unsere Chefin hat Geburtstag. Ich schenke … Blumen.|ihr|sie|ihren|تولد رئیسمان است. به او گل هدیه می‌دهم.
    Könnt ihr … nach Hause fahren?|uns|wir|unser|می‌توانید ما را به خانه برسانید؟
    Mia und Tim, ich rufe … um acht an.|euch|ihr|euer|میا و تیم، ساعت هشت به شما زنگ می‌زنم.
    Da sind die Nachbarn. Ich winke ….|ihnen|sie|ihr|همسایه‌ها آنجا هستند. برایشان دست تکان می‌دهم.
    Frau Wolf, ich habe … vorhin gesehen.|Sie|Ihnen|Ihr|خانم ولف، چند دقیقه پیش شما را دیدم.
    Herr Berg, ich höre … zu.|Ihnen|Sie|Ihr|آقای برگ، به شما گوش می‌دهم.
    Ich besuche … Bruder im Krankenhaus.|meinen|meinem|mein|به دیدن برادرم در بیمارستان می‌روم.
    Ich schreibe … Onkel eine E-Mail.|meinem|meinen|mein|برای عمویم ایمیل می‌نویسم.
    Kannst du … Mutter das Foto schicken?|deiner|deine|deinen|می‌توانی عکس را برای مادرت بفرستی؟
    Wo hast du … Brille gefunden?|deine|deiner|deinen|عینکت را کجا پیدا کردی؟
    Wir holen … Sohn von der Schule ab.|unseren|unserem|unser|دنبال پسرمان به مدرسه می‌رویم.
    Wir erzählen … Sohn eine Geschichte.|unserem|unseren|unser|برای پسرمان داستان تعریف می‌کنیم.
    Lara hat … Fahrkarte verloren.|ihre|ihrer|ihren|لارا بلیت سفرش را گم کرده است.
    Ben fährt mit … Schwester nach Wien.|seiner|seine|seinen|بن با خواهرش به وین می‌رود.
    Sara und Tim, zeigt … Vater das Foto.|eurem|euren|euer|سارا و تیم، عکس را به پدرتان نشان دهید.
    [13] برای مقایسهٔ دو چیز از تفضیلی و برای بالاترین درجه در گروه از عالی استفاده کن.
    Heute ist es … als gestern.|wärmer|warm|am wärmsten|امروز از دیروز گرم‌تر است.
    Von den vier Tickets ist dieses ….|am billigsten|billiger|billig|از میان چهار بلیت، این ارزان‌ترین است.
    Die U-Bahn ist … als der Bus.|schneller|schnell|am schnellsten|مترو از اتوبوس سریع‌تر است.
    Der zweite Plan gefällt mir … als der erste.|besser|gut|am besten|طرح دوم را از اولی بیشتر می‌پسندم.
    Von allen Straßen ist diese ….|am längsten|länger|lang|از میان همهٔ خیابان‌ها، این از همه بلندتر است.
    Mein Zimmer ist … als das Zimmer von Amir.|kleiner|klein|am kleinsten|اتاق من از اتاق امیر کوچک‌تر است.
    Der neue Turm ist … als der alte.|höher|hoch|am höchsten|برج تازه از برج قدیمی بلندتر است.
    Von den drei Tagen war der Montag ….|am kältesten|kälter|kalt|از آن سه روز، دوشنبه از همه سردتر بود.
    Ben fährt … mit dem Rad als mit dem Auto.|lieber|gern|am liebsten|بن بیشتر دلش می‌خواهد با دوچرخه برود تا با ماشین.
    Unter uns kommt Mira immer ….|am frühesten|früher|früh|در میان ما همیشه میرا زودتر از همه می‌رسد.
    Meine Mappe ist … als deine.|schwerer|schwer|am schwersten|پوشه‌ام از مال تو سنگین‌تر است.
    Das Hotel liegt … am Bahnhof als die Jugendherberge.|näher|nah|am nächsten|هتل از هاستل به ایستگاه قطار نزدیک‌تر است.
    Von allen Geräten ist dieses ….|am lautesten|lauter|laut|از میان همهٔ دستگاه‌ها این بیشترین صدا را دارد.
    Die neue Tasche ist … groß wie die alte.|so|am|als|کیف جدید به بزرگی کیف قدیمی است.
    Von den vier Stühlen ist der am Fenster ….|am bequemsten|bequemer|bequem|از میان چهار صندلی، صندلی کنار پنجره راحت‌ترین است.
    Die Waschmaschine kostet … als der Herd.|mehr|viel|am meisten|ماشین لباس‌شویی از اجاق گران‌تر است.
    Meine Tante ist … als meine Mutter.|jünger|jung|am jüngsten|خاله‌ام از مادرم جوان‌تر است.
    Von den drei Routen kostet die Fahrt über Bonn ….|am wenigsten|weniger|wenig|از میان سه مسیر، سفر از راه بن کمترین هزینه را دارد.
    Der neue Tisch ist … als das Regal.|breiter|breit|am breitesten|میز تازه از قفسه پهن‌تر است.
    Deine Uhr geht genauso genau … meine.|wie|als|am|ساعتت به دقت ساعت من کار می‌کند.
    [23] ضمیر انعکاسی را با فاعل هماهنگ کن. اگر مفعول مستقیم دیگری باشد، ضمیر انعکاسی ممکن است داتیو باشد.
    Ich beeile …, der Film beginnt gleich.|mich|mir|ich|عجله می‌کنم، فیلم به‌زودی شروع می‌شود.
    Erinnerst du … an dieses Haus?|dich|dir|du|این خانه را به خاطر می‌آوری؟
    Ben interessiert … für Geschichte.|sich|ihn|ihm|بن به تاریخ علاقه دارد.
    Wir haben … am Bahnhof verabredet.|uns|wir|unser|با هم در ایستگاه قرار گذاشتیم.
    Freut ihr … auf die Reise?|euch|ihr|euer|برای سفر خوشحالید؟
    Die Kinder waschen … vor dem Essen.|sich|sie|ihnen|بچه‌ها قبل از غذا خودشان را می‌شویند.
    Ich wasche … die Hände.|mir|mich|ich|دست‌هایم را می‌شویم.
    Ziehst du … die Jacke an?|dir|dich|du|کاپشنت را می‌پوشی؟
    Frau Klein, setzen Sie … bitte.|sich|ihr|sie|خانم کلاین، لطفاً بنشینید.
    Wir kümmern … heute um die Katzen.|uns|wir|unser|امروز از گربه‌ها مراقبت می‌کنیم.
    Ich bedanke … für Ihre Hilfe.|mich|mir|ich|از کمکتان تشکر می‌کنم.
    Wo trefft ihr … nach der Schule?|euch|ihr|euer|بعد از مدرسه همدیگر را کجا می‌بینید؟
    Vor dem Spiegel kämmt Hugo ….|sich|ihn|ihm|هوگو جلوی آینه موهایش را شانه می‌کند.
    Du kannst … auf mich verlassen.|dich|dir|du|می‌توانی روی من حساب کنی.
    Meine Eltern ruhen … am Nachmittag aus.|sich|ihnen|sie|والدینم بعدازظهر استراحت می‌کنند.
    Ich merke … deine Telefonnummer.|mir|mich|ich|شماره تلفنت را به خاطر می‌سپارم.
    Der Junge hat … beim Spielen verletzt.|sich|ihm|er|پسر هنگام بازی به خودش آسیب زد.
    Wir entschuldigen … für die Verspätung.|uns|wir|unser|بابت تأخیر عذرخواهی می‌کنیم.
    Du putzt … gerade die Zähne.|dir|dich|du|الان دندان‌هایت را مسواک می‌زنی.
    Macht … keine Sorgen um uns.|euch|ihr|euer|نگران ما نباشید.
    [24] فعل‌های دارای پیشوند جدانشدنی و فعل‌های پایان‌یافته به ieren در Partizip II پیشوند ge نمی‌گیرند.
    Wir haben eine Ausstellung ….|besucht|gebesucht|besuchen|از یک نمایشگاه دیدن کردیم.
    Nils hat die Lampe ….|repariert|gerepariert|reparieren|نیلس چراغ را تعمیر کرد.
    Oma hat mir den Fahrplan ….|erklärt|geerklärt|erklären|مادربزرگ جدول حرکت را برایم توضیح داد.
    Mein Vater hat in Graz ….|studiert|gestudiert|studieren|پدرم در گراتس دانشگاه رفته است.
    Zara hat ihr altes Rad ….|verkauft|geverkäuft|verkaufen|زارا دوچرخهٔ قدیمی‌اش را فروخت.
    Ich habe eine Suppe ….|bestellt|gebestellt|bestellen|سوپ سفارش دادم.
    Du hast lange mit Leni ….|telefoniert|getelefoniert|telefonieren|مدت زیادی با لنی تلفنی حرف زدی.
    Wir haben den Fehler zu spät ….|bemerkt|gebemerkt|bemerken|دیر متوجه اشتباه شدیم.
    Der Lehrer hat den Satz ….|korrigiert|gekorrigiert|korrigieren|معلم جمله را تصحیح کرد.
    Sie hat uns einen Witz ….|erzählt|geerzählt|erzählen|او برایمان لطیفه تعریف کرد.
    Ihr habt einen schönen Weg ….|entdeckt|geentdeckt|entdecken|شما یک مسیر زیبا پیدا کردید.
    Wir haben Plätze im Zug ….|reserviert|gereserviert|reservieren|در قطار صندلی رزرو کردیم.
    Leo hat die Getränke ….|bezahlt|gebezahlt|bezahlen|لئو پول نوشیدنی‌ها را پرداخت کرد.
    Wer hat das Fest …?|geplant|plant|planen|چه کسی جشن را برنامه‌ریزی کرد؟
    Mila hat Post aus Lissabon ….|bekommen|gebekommt|bekommt|میلا از لیسبون نامه دریافت کرد.
    Ich habe die alten Häuser ….|fotografiert|gefotografiert|fotografieren|از خانه‌های قدیمی عکس گرفتم.
    Tom hat seine Lehrerin sofort ….|erkannt|geerkannt|erkennt|تام فوراً معلمش را شناخت.
    Wir haben den Kuchen zu viert ….|geteilt|geteiltet|teilen|کیک را بین چهار نفر تقسیم کردیم.
    Die Praxis hat uns über den Ausfall ….|informiert|geinformiert|informieren|مطب ما را از لغو نوبت آگاه کرد.
    Sie hat die letzte Bahn ….|verpasst|geverpasst|verpassen|او به آخرین قطار نرسید.
    [14101] فعل‌های گذرا و بسیاری از فعالیت‌ها در پرفکت با haben می‌آیند. صورت فعل کمکی به فاعل بستگی دارد.
    Ich … die Wohnung geputzt.|habe|bin|hast|خانه را تمیز کردم.
    Du … die Tomaten geschnitten.|hast|bist|hat|تو گوجه‌ها را خرد کردی.
    Mina … die Blumen gegossen.|hat|ist|haben|مینا به گل‌ها آب داد.
    Wir … in der Küche gegessen.|haben|sind|hat|در آشپزخانه غذا خوردیم.
    Ihr … sehr laut gelacht.|habt|seid|hat|شما خیلی بلند خندیدید.
    Lena und Klaus … den Tisch gedeckt.|haben|sind|hat|لنا و کلاوس میز را چیدند.
    Ich … die Wäsche gefaltet.|habe|bin|haben|لباس‌ها را تا کردم.
    Warum … du den Bildschirm ausgeschaltet?|hast|hat|bist|چرا نمایشگر را خاموش کردی؟
    Der Techniker … die Anlage getestet.|hat|ist|hast|تعمیرکار دستگاه را آزمایش کرد.
    Wir … schon mit dem Vermieter gesprochen.|haben|sind|habt|قبلاً با صاحب‌خانه صحبت کردیم.
    Was … ihr im Museum gezeichnet?|habt|seid|haben|در موزه چه چیزی کشیدید؟
    Meine Cousinen … den ganzen Abend getanzt.|haben|sind|hat|دخترخاله‌هایم تمام عصر رقصیدند.
    Das Baby … zwei Stunden geschlafen.|hat|ist|haben|نوزاد دو ساعت خوابید.
    … ihr die Kisten verkauft?|Habt|Haben|Seid|شما صندوق‌ها را فروختید؟
    Frau Wolff, … Sie die Einladung gelesen?|haben|hat|sind|خانم ولف، دعوت‌نامه را خواندید؟
    Der Vater … das Dach gestrichen.|hat|ist|haben|پدر سقف را رنگ کرد.
    Ich … dir gestern eine Sprachnachricht geschickt.|habe|hast|bin|دیروز برایت پیام صوتی فرستادم.
    Wo … ihr das Sofa gekauft?|habt|seid|hast|مبل را کجا خریدید؟
    Du … die Tasche zugenäht.|hast|bist|hat|تو درز کیف را دوختی.
    Die Kinder … die Bilder verglichen.|haben|hat|sind|بچه‌ها تصویرها را مقایسه کردند.
    [14102] برای تغییر مکان یا حالت، بسیاری از فعل‌ها در پرفکت با sein می‌آیند. bleiben نیز sein می‌گیرد.
    Ich … am falschen Bahnhof ausgestiegen.|bin|habe|bist|در ایستگاه اشتباهی پیاده شدم.
    Du … durch den ganzen Park gerannt.|bist|hast|ist|سرتاسر پارک را دویدی.
    Am Wochenende … er über die Grenze gefahren.|ist|hat|sind|آخر هفته از مرز گذشت.
    Wir … nach Innsbruck gezogen.|sind|haben|seid|به اینسبروک نقل مکان کردیم.
    Ihr … im falschen Stockwerk gelandet.|seid|habt|sind|شما سر از طبقهٔ اشتباهی درآوردید.
    Die Kinder … über die Pfütze gesprungen.|sind|haben|ist|بچه‌ها از روی چالهٔ آب پریدند.
    Ich … bei der Fahrt eingeschlafen.|bin|habe|ist|در مسیر خوابم برد.
    Wann … du heute aufgewacht?|bist|ist|hast|امروز چه ساعتی بیدار شدی؟
    Das Handy … in den Bach gefallen.|ist|hat|sind|گوشی در جوی آب افتاد.
    An der Kreuzung … wir links abgebogen.|sind|haben|seid|در چهارراه به چپ پیچیدیم.
    Wie lange … ihr am Strand geblieben?|seid|sind|habt|چقدر در ساحل ماندید؟
    Die Gäste … pünktlich angekommen.|sind|ist|haben|مهمان‌ها به‌موقع رسیدند.
    Maras Bruder … letzten Herbst nach Prag geflogen.|ist|hat|sind|برادر مارا پاییز گذشته به پراگ پرواز کرد.
    Wo … die Kinder hingegangen?|sind|haben|seid|بچه‌ها کجا رفتند؟
    Ich … von meinem Stuhl aufgestanden.|bin|bist|ist|از روی صندلی‌ام بلند شدم.
    Die Gruppe … um sechs aufgebrochen.|ist|hat|sind|گروه ساعت شش راه افتاد.
    Wann … ihr in den Zug eingestiegen?|seid|habt|bist|چه زمانی سوار قطار شدید؟
    Die Milch … sauer geworden.|ist|sind|hat|شیر ترش شد.
    Wir … nach dem Kurs noch ins Café gegangen.|sind|seid|haben|بعد از دوره به کافه هم رفتیم.
    Du … zu früh zurückgekommen.|bist|hast|ist|خیلی زود برگشتی.
""".trimIndent()
