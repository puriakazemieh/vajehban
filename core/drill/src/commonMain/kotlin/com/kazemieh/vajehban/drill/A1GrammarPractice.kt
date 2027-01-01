package com.kazemieh.vajehban.drill

import com.kazemieh.vajehban.common.study.a1GrammarDrillId

private val a1GapSource = """
    [1]
    … Zeitung liegt auf dem Sofa.|Die|Der|Das|روزنامه روی مبل است.
    … Mädchen liest im Garten.|Das|Der|Die|دختر در باغ مطالعه می‌کند.
    … Fahrer wartet vor dem Bus.|Der|Die|Das|راننده جلوی اتوبوس منتظر است.
    … Tasche ist blau.|Die|Das|Der|کیف آبی است.
    … Fenster ist offen.|Das|Der|Die|پنجره باز است.
    … Lampe steht neben dem Bett.|Die|Der|Das|چراغ کنار تخت است.
    … Schlüssel liegt im Flur.|Der|Die|Das|کلید در راهرو است.
    … Brot ist noch warm.|Das|Der|Die|نان هنوز گرم است.
    … Jacke hängt an der Tür.|Die|Der|Das|کاپشن به در آویزان است.
    … Löffel liegt auf dem Teller.|Der|Die|Das|قاشق روی بشقاب است.
    … Kind malt einen Baum.|Das|Der|Die|کودک یک درخت می‌کشد.
    … Uhr geht nicht mehr.|Die|Der|Das|ساعت دیگر کار نمی‌کند.
    … Schrank ist zu klein.|Der|Die|Das|کمد بیش از حد کوچک است.
    … Bild ist an der Wand.|Das|Der|Die|عکس روی دیوار است.
    … Flasche ist leer.|Die|Der|Das|بطری خالی است.
    … Bus hält am Rathaus.|Der|Die|Das|اتوبوس کنار شهرداری می‌ایستد.
    … Messer ist in der Küche.|Das|Der|Die|چاقو در آشپزخانه است.
    … Tür bleibt heute offen.|Die|Der|Das|در امروز باز می‌ماند.
    … Platz neben mir ist frei.|Der|Die|Das|جای کنار من خالی است.
    … Fahrrad gehört meiner Mutter.|Das|Der|Die|دوچرخه مال مادرم است.
    [2]
    Morgen … wir unsere Tante.|besuchen|wir besuchen|besucht wir|فردا به دیدن خاله‌مان می‌رویم.
    Wo … dein Fahrrad?|steht|dein Fahrrad steht|stehen|دوچرخه‌ات کجاست؟
    Im Garten … die Kinder.|spielen|die Kinder spielen|spielt|بچه‌ها در باغ بازی می‌کنند.
    Heute … Nora früher nach Hause.|geht|Nora geht|gehen|نورا امروز زودتر به خانه می‌رود.
    Um sieben … der Film.|beginnt|der Film beginnt|beginnen|فیلم ساعت هفت شروع می‌شود.
    Im Bad … Paul seine Brille.|sucht|Paul sucht|suchen|پاول در حمام دنبال عینکش می‌گردد.
    Vor der Tür … der Hund.|wartet|der Hund wartet|warten|سگ جلوی در منتظر است.
    Nach dem Sport … wir Wasser.|trinken|wir trinken|trinkt|بعد از ورزش آب می‌نوشیم.
    Was … der Junge?|liest|der Junge liest|lesen|پسر چه می‌خواند؟
    Jetzt … das Kind endlich.|schläft|das Kind schläft|schlafen|بچه بالاخره حالا خوابیده است.
    Dort … ich oft gute Bücher.|finde|ich finde|findet|آنجا اغلب کتاب‌های خوبی پیدا می‌کنم.
    Heute … meine Eltern länger.|arbeiten|meine Eltern arbeiten|arbeitet|والدینم امروز بیشتر کار می‌کنند.
    Wo … die Zahl vier?|steht|die Zahl steht|stehen|عدد چهار کجاست؟
    Am Abend … wir die U-Bahn.|nehmen|wir nehmen|nehmt|عصر با مترو می‌رویم.
    Was … die Suppe?|kostet|die Suppe kostet|kosten|سوپ چقدر قیمت دارد؟
    Hier … ich gern am Fenster.|sitze|ich sitze|sitzt|اینجا دوست دارم کنار پنجره بنشینم.
    Wann … das Geschäft?|öffnet|das Geschäft öffnet|öffnen|فروشگاه چه ساعتی باز می‌شود؟
    In welcher Stadt … dein Bruder?|wohnt|dein Bruder wohnt|wohnen|برادرت در کدام شهر زندگی می‌کند؟
    Am Sonntag … Mara eine E-Mail.|schreibt|Mara schreibt|schreiben|مارا یکشنبه ایمیل می‌نویسد.
    Wo … die Gäste den Eingang?|finden|die Gäste finden|findet|مهمان‌ها ورودی را کجا پیدا می‌کنند؟
    [6]
    Wir … eine Suppe.|kochen|kocht|kochst|سوپ می‌پزیم.
    Du … oft im Park.|joggst|jogge|joggen|اغلب در پارک آهسته می‌دوی.
    Ihr … die Tür.|öffnet|öffne|öffnen|در را باز می‌کنید.
    Meine Cousine … im Chor.|singt|singst|singen|دخترخاله‌ام در گروه هم‌خوانی می‌خواند.
    Ich … jetzt Deutsch.|lerne|lernst|lernen|حالا آلمانی یاد می‌گیرم.
    Du … das Bild an die Wand.|hängst|hängt|hänge|عکس را به دیوار می‌آویزی.
    Du … den Kaffee mit Karte.|bezahlst|bezahlt|bezahlen|هزینهٔ قهوه را با کارت می‌پردازی.
    Die Frau … nach der Adresse.|fragt|fragst|fragen|خانم نشانی را می‌پرسد.
    Er … uns ein Foto.|schickt|schicken|schickst|او برایمان عکس می‌فرستد.
    Ich … heute das Bad.|putze|putzt|putzen|امروز حمام را تمیز می‌کنم.
    Ihr … jeden Montag Karten.|spielt|spielen|spielst|شما دوشنبه‌ها ورق بازی می‌کنید.
    Wir … am See eine Pause.|machen|macht|machst|کنار دریاچه استراحت می‌کنیم.
    Wir … unseren Koffer.|suchen|sucht|suchst|دنبال چمدانمان می‌گردیم.
    Das Kind … das Paket.|öffnet|öffnest|öffnen|بچه بسته را باز می‌کند.
    Du … eine warme Jacke ein.|packst|packt|packen|یک کاپشن گرم در کیف می‌گذاری.
    Ich … morgen die Rechnung.|zahle|zahlt|zahlst|فردا صورتحساب را می‌پردازم.
    Ihr … gerade Musik.|hört|hören|hörst|شما همین حالا موسیقی گوش می‌دهید.
    Die Nachbarn … auf dem Markt ein.|kaufen|kauft|kaufst|همسایه‌ها از بازار خرید می‌کنند.
    Die Gruppe … vor dem Kino.|wartet|warten|wartest|گروه جلوی سینما منتظر است.
    Die Gäste … bis Mitternacht.|tanzen|tanzt|tanze|مهمان‌ها تا نیمه‌شب می‌رقصند.
    [7]
    Um sechs Uhr stehe ich … .|auf|ein|mit|ساعت شش از خواب بلند می‌شوم.
    Der Zug fährt um zehn Uhr … .|ab|aus|zu|قطار ساعت ده حرکت می‌کند.
    Bitte mach das Licht … .|aus|mit|bei|لطفاً چراغ را خاموش کن.
    Meine Schwester ruft mich heute Abend … .|an|aus|zu|خواهرم امشب به من زنگ می‌زند.
    Wir kaufen heute für das Frühstück … .|ein|aus|ab|امروز برای صبحانه خرید می‌کنیم.
    Kommst du morgen zum Konzert … ?|mit|zu|ab|فردا برای کنسرت با ما می‌آیی؟
    Es ist kalt. Mach bitte das Fenster … .|zu|an|ein|هوا سرد است. لطفاً پنجره را ببند.
    Wann kommt der Zug in Mainz … ?|an|ab|aus|قطار چه ساعتی به ماینتس می‌رسد؟
    Wir holen die Gäste am Bahnhof … .|ab|an|ein|به ایستگاه قطار می‌رویم تا مهمان‌ها را بیاوریم.
    Die Lehrerin liest den Text für die Klasse … .|vor|hin|ab|معلم متن را با صدای بلند برای کلاس می‌خواند.
    Die Bibliothek macht um neun … .|auf|mit|ab|کتابخانه ساعت نه باز می‌شود.
    An der nächsten Haltestelle steigen wir … .|aus|an|vor|ایستگاه بعد پیاده می‌شویم.
    Wir steigen in Kassel in einen anderen Zug … .|um|vor|zu|در کاسل قطار عوض می‌کنیم.
    Morgen zieht unsere Nachbarin in ihre neue Wohnung … .|ein|aus|weg|همسایه‌مان فردا به خانهٔ تازه‌اش نقل مکان می‌کند.
    Gib mir das Buch bitte morgen … .|zurück|vor|zu|لطفاً کتاب را فردا به من پس بده.
    Es ist dunkel. Mach bitte das Licht … .|an|aus|ab|هوا تاریک است. لطفاً چراغ را روشن کن.
    Die Kinder heben das Papier vom Boden … .|auf|ein|ab|بچه‌ها کاغذ را از روی زمین برمی‌دارند.
    Wir werfen leere Kartons … .|weg|an|vor|جعبه‌های خالی را دور می‌اندازیم.
    Bring bitte Brot von zu Hause … .|mit|ab|vor|لطفاً از خانه نان همراه بیاور.
    Ich fülle das Formular … .|aus|weg|zu|فرم را پر می‌کنم.
    [8]
    Wir … morgen früh losfahren. Der erste Termin ist um acht.|müssen|musst|muss|باید فردا صبح زود راه بیفتیم. اولین قرار ساعت هشت است.
    Ich … heute im Laden aushelfen.|soll|sollen|sollst|قرار است امروز در مغازه کمک کنم.
    Maria … am Wochenende im Garten arbeiten.|will|wollen|willst|ماریا می‌خواهد آخر هفته در باغ کار کند.
    Ihr … eure Passkarten mitbringen.|müsst|musst|muss|باید کارت‌های عبورتان را همراه بیاورید.
    Ich … jetzt gehen. Mein Bus kommt gleich.|muss|musst|müssen|باید همین حالا بروم. اتوبوسم به‌زودی می‌رسد.
    Mia hat angerufen. Du … sie zurückrufen.|sollst|soll|sollen|میا زنگ زد. باید به او زنگ بزنی.
    Meine Freunde … zusammen kochen.|wollen|will|wollt|دوستانم می‌خواهند با هم آشپزی کنند.
    Ihr … am Eingang eure Tickets zeigen.|müsst|müssen|musst|باید بلیت‌هایتان را در ورودی نشان دهید.
    Nora … heute allein lernen.|will|willst|wollen|نورا می‌خواهد امروز تنها درس بخواند.
    Wir … den Text bis Freitag lesen.|sollen|soll|sollt|قرار است متن را تا جمعه بخوانیم.
    … du morgen früh arbeiten?|Musst|Muss|Müssen|باید فردا صبح زود کار کنی؟
    … du ein Foto machen?|Willst|Will|Wollt|می‌خواهی عکس بگیری؟
    Paul … im Büro anrufen.|soll|sollt|sollst|قرار است پاول به دفتر زنگ بزند.
    Das Kind … um acht im Bett sein.|muss|musst|müsst|بچه باید ساعت هشت در تخت باشد.
    Warum … ihr schon gehen?|wollt|will|willst|چرا می‌خواهید به این زودی بروید؟
    Was … ich für die Reise einpacken?|soll|sollst|sollen|قرار است برای سفر چه چیزهایی بردارم؟
    Die Kinder … draußen spielen.|wollen|wollt|will|بچه‌ها می‌خواهند بیرون بازی کنند.
    Die Besucher … am Eingang warten.|müssen|muss|müsst|بازدیدکنندگان باید در ورودی منتظر بمانند.
    Ihr … die Antwort aufschreiben.|sollt|sollst|sollen|قرار است پاسخ را بنویسید.
    Ich … dieses Wochenende zu Hause bleiben.|will|wollt|wollen|می‌خواهم این آخر هفته در خانه بمانم.
    [9]
    eine Hand – zwei …|Hände|Hande|Handen|یک دست، دو دست
    eine Uhr – drei …|Uhren|Uhre|Uhr|یک ساعت، سه ساعت
    ein Schrank – vier …|Schränke|Schranke|Schränken|یک کمد، چهار کمد
    ein Foto – fünf …|Fotos|Foten|Fotoen|یک عکس، پنج عکس
    ein Apfel – vier …|Äpfel|Apfeln|Apfels|یک سیب، چهار سیب
    ein Buch – zwei …|Bücher|Buche|Buchs|یک کتاب، دو کتاب
    eine Tasse – drei …|Tassen|Tasse|Tassens|یک فنجان، سه فنجان
    ein Kind – zwei …|Kinder|Kinds|Kindes|یک کودک، دو کودک
    ein Tisch – zehn …|Tische|Tischer|Tischs|یک میز، ده میز
    ein Fahrrad – zwei …|Fahrräder|Fahrrade|Fahrrads|یک دوچرخه، دو دوچرخه
    ein Fenster – fünf …|Fenster|Fenstere|Fensteren|یک پنجره، پنج پنجره
    ein Bahnhof – zwei …|Bahnhöfe|Bahnhofs|Bahnhofe|یک ایستگاه قطار، دو ایستگاه قطار
    ein Kugelschreiber – drei …|Kugelschreiber|Kugelschreibere|Kugelschreibern|یک خودکار، سه خودکار
    ein Schuh – zwei …|Schuhe|Schuhen|Schuhes|یک کفش، دو کفش
    eine Stadt – vier …|Städte|Stadte|Stadten|یک شهر، چهار شهر
    ein Arzt – zwei …|Ärzte|Arzte|Ärztern|یک پزشک، دو پزشک
    ein Haus – zwölf …|Häuser|Hauser|Hausen|یک خانه، دوازده خانه
    eine Jacke – drei …|Jacken|Jacke|Jackes|یک کاپشن، سه کاپشن
    ein Glas – sechs …|Gläser|Glase|Glasen|یک لیوان، شش لیوان
    eine Küche – zwei …|Küchen|Küche|Küches|یک آشپزخانه، دو آشپزخانه
    [21]
    … wohnt Max? – In Kassel.|Wo|Wohin|Wann|ماکس کجا زندگی می‌کند؟ در کاسل.
    … geht ihr? – Zum Markt.|Wohin|Woher|Wann|کجا می‌روید؟ به بازار.
    … kommt Lea zurück? – Am Donnerstag.|Wann|Wo|Wohin|لئا کی برمی‌گردد؟ پنجشنبه.
    … steht der Koffer? – Neben der Tür.|Wo|Wohin|Wann|چمدان کجاست؟ کنار در.
    … ist der Eingang? – Neben dem Café.|Wo|Wohin|Wann|ورودی کجاست؟ کنار کافه.
    … fahrt ihr am Wochenende? – Nach Bremen.|Wohin|Wo|Wann|آخر هفته کجا می‌روید؟ به برمن.
    … beginnt der Unterricht? – Um acht Uhr.|Wann|Wo|Wohin|کلاس چه زمانی شروع می‌شود؟ ساعت هشت.
    … arbeitet dein Vater? – In einer Bäckerei.|Wo|Wohin|Wann|پدرت کجا کار می‌کند؟ در یک نانوایی.
    … bringst du die Stühle? – Auf den Balkon.|Wohin|Wo|Wann|صندلی‌ها را کجا می‌بری؟ به بالکن.
    … macht ihr Mittagspause? – Um halb eins.|Wann|Wo|Wohin|چه ساعتی وقت ناهار استراحت می‌کنید؟ دوازده و نیم.
    … ist meine Jacke? – An der Garderobe.|Wo|Wohin|Wann|کاپشنم کجاست؟ روی جالباسی.
    … legst du den Brief? – Auf deinen Tisch.|Wohin|Wo|Wann|نامه را کجا می‌گذاری؟ روی میزت.
    … hast du frei? – Am Dienstag.|Wann|Wo|Wohin|چه روزی تعطیلی؟ سه‌شنبه.
    … übernachtet ihr? – Im Hotel am Park.|Wo|Wohin|Wann|شب را کجا می‌مانید؟ در هتل کنار پارک.
    … läuft der Hund? – In den Garten.|Wohin|Wo|Wann|سگ به کجا می‌دود؟ به داخل باغ.
    … kommt der nächste Zug? – Um zehn nach drei.|Wann|Wo|Wohin|قطار بعدی چه ساعتی می‌آید؟ سه و ده دقیقه.
    … finde ich den Aufzug? – Dort links.|Wo|Wohin|Wann|آسانسور را کجا پیدا می‌کنم؟ آن سمت چپ.
    … hängt Theo das Foto? – Über das Sofa.|Wohin|Wo|Wann|تئو عکس را کجا آویزان می‌کند؟ بالای مبل.
    … öffnet die Post? – Am Montag um neun.|Wann|Wo|Wohin|ادارهٔ پست چه زمانی باز می‌شود؟ دوشنبه ساعت نه.
    … steht euer Auto? – Hinter dem Haus.|Wo|Wohin|Wann|ماشینتان کجاست؟ پشت خانه.
    [22]
    Ich trinke … Milch.|keine|kein|keinen|شیر نمی‌نوشم.
    Da steht … Auto.|kein|keine|keinen|آنجا ماشینی نیست.
    Wir kaufen … Stuhl.|keinen|keine|kein|صندلی نمی‌خریم.
    Nora hat … Geschwister.|keine|keinen|keinem|نورا خواهر یا برادری ندارد.
    Heute kaufe ich … Kuchen.|keinen|kein|keine|امروز کیک نمی‌خرم.
    Im Zimmer steht … Lampe.|keine|kein|keinen|در اتاق چراغی نیست.
    Wir brauchen … Wörterbuch für die Stunde.|kein|keinen|keine|برای کلاس به فرهنگ لغت نیاز نداریم.
    Nina hat … Regenschirm dabei.|keinen|keine|kein|نینا چتر همراهش ندارد.
    Wir bestellen … Getränke.|keine|kein|keinem|نوشیدنی سفارش نمی‌دهیم.
    Das ist … Spielzeug.|kein|keine|keinen|این اسباب‌بازی نیست.
    Tom trägt heute … Pullover.|keinen|kein|keine|تام امروز پلیور نپوشیده است.
    Ich ziehe … Jacke an.|keine|kein|keinen|کاپشن نمی‌پوشم.
    Im Korb liegen … Äpfel.|keine|keinen|keinem|در سبد سیبی نیست.
    Auf dem Tisch liegt … Heft.|kein|keinen|keine|روی میز دفتری نیست.
    Ich esse morgens … Eier.|keine|keinen|kein|صبح‌ها تخم‌مرغ نمی‌خورم.
    Der Junge braucht … Eis.|kein|keinen|keinem|پسر بستنی نمی‌خواهد.
    Ich finde dort … Parkplatz.|keinen|keine|kein|آنجا جای پارکی پیدا نمی‌کنم.
    Mila hat morgen … Schule.|keine|kein|keinem|میلا فردا مدرسه ندارد.
    Wir hören hier … Verkehr.|keinen|kein|keine|اینجا صدای رفت‌وآمد را نمی‌شنویم.
    Er hat … Handy dabei.|kein|keinen|keine|او گوشی همراهش ندارد.
    [14001]
    Das ist meine Oma. … lebt in Ulm.|Sie|Er|Es|این مادربزرگم است. او در اولم زندگی می‌کند.
    Wo ist das Handy? … liegt hier.|Es|Er|Sie|گوشی کجاست؟ همین‌جاست.
    Lea und ich sind müde. … gehen nach Hause.|Wir|Ihr|Du|لئا و من خسته‌ایم. به خانه می‌رویم.
    Das ist der Kursleiter. … heißt Herr Hess.|Er|Sie|Es|این مدرس دوره است. نامش آقای هس است.
    Lukas und ich kochen gern. … machen heute Pizza.|Wir|Ihr|Sie|لوکاس و من آشپزی دوست داریم. امروز پیتزا درست می‌کنیم.
    Mein Opa ist achtzig. … wohnt allein.|Er|Sie|Es|پدربزرگم هشتاد سال دارد. او تنها زندگی می‌کند.
    Da steht ein Glas. … ist leer.|Es|Er|Sie|آنجا یک لیوان هست. خالی است.
    Das ist Annas Schwester. … arbeitet im Café.|Sie|Er|Es|این خواهر آناست. در کافه کار می‌کند.
    Max und Sara, … seid heute dran.|Ihr|Wir|Du|ماکس و سارا، امروز نوبت شماست.
    Hallo, … heiße Mira und komme aus Wien.|Ich|Du|Wir|سلام، من میرا هستم و اهل وینم.
    Tobias, … hast eine Nachricht von Lea.|Du|Ihr|Er|توبیاس، از لئا برایت پیامی آمده است.
    Meine Eltern sind in Bonn. … kommen morgen zurück.|Sie|Er|Es|والدینم در بن هستند. فردا برمی‌گردند.
    Der Film beginnt gleich. … dauert zwei Stunden.|Er|Sie|Es|فیلم به‌زودی شروع می‌شود. دو ساعت طول می‌کشد.
    Das Kind schläft. … ist sehr müde.|Es|Er|Sie|بچه خواب است. خیلی خسته است.
    Die Suppe ist fertig. … steht auf dem Herd.|Sie|Er|Es|سوپ آماده است. روی اجاق است.
    Mein Bruder und ich sind zu Hause. … warten auf die Gäste.|Wir|Ihr|Du|برادرم و من خانه هستیم. منتظر مهمان‌ها هستیم.
    Kinder, … habt noch zehn Minuten.|Ihr|Wir|Du|بچه‌ها، هنوز ده دقیقه وقت دارید.
    Mein Onkel ist zu Besuch. … bleibt bis Montag.|Er|Es|Sie|عمویم مهمان ماست. تا دوشنبه می‌ماند.
    Wo ist das Fahrrad? … steht im Keller.|Es|Er|Sie|دوچرخه کجاست؟ در زیرزمین است.
    Meine Schuhe sind alt. … sind aber noch bequem.|Sie|Es|Er|کفش‌هایم کهنه‌اند. ولی هنوز راحت‌اند.
    [14002]
    Ich … am Freitag frei.|bin|bist|ist|جمعه وقت آزاد دارم.
    … du schon in der Schule?|Bist|Ist|Bin|الان در مدرسه‌ای؟
    Die Milch … im Kühlschrank.|ist|bin|seid|شیر در یخچال است.
    Wann … ihr in Hamburg?|seid|sind|bist|کی در هامبورگ هستید؟
    Meine Eltern … noch bei der Arbeit.|sind|ist|seid|والدینم هنوز سر کارند.
    Ich … heute zu Hause.|bin|bist|sind|امروز خانه‌ام.
    Der Laden … am Sonntag zu.|ist|sind|bist|فروشگاه یکشنبه بسته است.
    Ihr … schon fertig.|seid|sind|ist|شما کارتان را تمام کرده‌اید.
    Du … heute sehr früh hier.|bist|ist|bin|امروز خیلی زود اینجا هستی.
    … Sie Frau König?|Sind|Seid|Ist|شما خانم کونیگ هستید؟
    Wir … zum ersten Mal in Köln.|sind|seid|ist|برای اولین بار در کلن هستیم.
    Die Suppe … noch heiß.|ist|sind|seid|سوپ هنوز داغ است.
    … Max im Büro?|Ist|Sind|Bist|ماکس در دفتر است؟
    … ihr schon in der Schule?|Seid|Sind|Bist|شما الان مدرسه هستید؟
    Ich … erst seit gestern hier.|bin|bist|ist|من تازه از دیروز اینجا هستم.
    Warum … das Fenster offen?|ist|sind|bin|چرا پنجره باز است؟
    Die Bücher … auf dem Regal.|sind|ist|seid|کتاب‌ها روی قفسه‌اند.
    Wo … du gerade?|bist|bin|seid|الان کجایی؟
    Herr Berg, woher … Sie?|sind|seid|ist|آقای برگ، اهل کجایید؟
    Das Hotel … neben dem Bahnhof.|ist|bin|sind|هتل کنار ایستگاه قطار است.
    [14003]
    Ich … zwei Karten für das Kino.|habe|hat|hast|دو بلیت سینما دارم.
    … du heute Zeit?|Hast|Hat|Habt|امروز وقت داری؟
    Lukas … eine neue Wohnung.|hat|haben|habt|لوکاس خانهٔ تازه‌ای دارد.
    Was … ihr im Rucksack?|habt|hast|hat|در کوله‌پشتی چه دارید؟
    … dein Vater einen Führerschein?|Hat|Habt|Hast|پدرت گواهینامه دارد؟
    Wie viele Koffer … du?|hast|habe|hat|چند چمدان داری؟
    Ihr … noch fünf Minuten.|habt|hast|habe|هنوز پنج دقیقه وقت دارید.
    Wir … morgen keinen Unterricht.|haben|hat|habt|فردا کلاس نداریم.
    Ich … einen Stift für dich.|habe|hat|hast|یک خودکار برایت دارم.
    Mein Hund … Hunger.|hat|haben|habt|سگم گرسنه است.
    Die Kinder … neue Schuhe.|haben|hat|habt|بچه‌ها کفش‌های نو دارند.
    … Sie einen Termin bei Frau Wolf?|Haben|Habt|Hat|با خانم ولف قرار دارید؟
    Warum … du nasse Schuhe?|hast|hat|habt|چرا کفش‌هایت خیس‌اند؟
    Ich … morgen Geburtstag.|habe|hast|haben|تولدم فرداست.
    Das Hotel … einen kleinen Garten.|hat|haben|hast|هتل یک باغ کوچک دارد.
    … ihr am Freitag Zeit?|Habt|Hast|Hat|شما جمعه وقت دارید؟
    Wie viele Plätze … wir noch?|haben|hat|hast|چند جای خالی دیگر داریم؟
    Ich … meine Fahrkarte schon.|habe|hast|hat|بلیت سفرم را از قبل دارم.
    Sofia … eine Frage zur Aufgabe.|hat|haben|habt|سوفیا دربارهٔ تکلیف یک سؤال دارد.
    Die Läden … heute länger offen.|haben|habt|hast|فروشگاه‌ها امروز بیشتر باز می‌مانند.
    [14004]
    Herr Weber, sprechen … auch Englisch?|Sie|du|ihr|آقای وبر، انگلیسی هم صحبت می‌کنید؟
    Tim, bist … morgen zu Hause?|du|Sie|ihr|تیم، فردا خانه‌ای؟
    Lea und Tom, kommt … mit zum See?|ihr|du|Sie|لئا و تام، با ما به دریاچه می‌آیید؟
    Frau Kaya, möchten … einen Kaffee?|Sie|du|ihr|خانم کایا، قهوه میل دارید؟
    Herr Roth, wo wohnen … ?|Sie|du|ihr|آقای روت، کجا زندگی می‌کنید؟
    Tina, was machst … morgen?|du|Sie|ihr|تینا، فردا چه کار می‌کنی؟
    Kinder, seid … schon müde?|ihr|Sie|du|بچه‌ها، از حالا خسته شده‌اید؟
    Frau Yilmaz, brauchen … eine Tasche?|Sie|du|ihr|خانم ییلماز، کیف لازم دارید؟
    Oma, magst … diesen Kuchen?|du|Sie|ihr|مامان‌بزرگ، این کیک را دوست داری؟
    Timo und Julia, habt … die Schlüssel?|ihr|Sie|du|تیمو و یولیا، کلیدها را دارید؟
    Herr Becker, können … heute länger bleiben?|Sie|du|ihr|آقای بکر، می‌توانید امروز بیشتر بمانید؟
    Nora, wo bist … gerade?|du|Sie|ihr|نورا، الان کجایی؟
    Anna und Max, wo wartet … auf uns?|ihr|Sie|du|آنا و ماکس، کجا منتظرمان می‌مانید؟
    Frau Klein, lesen … die Zeitung online?|Sie|du|ihr|خانم کلاین، روزنامه را آنلاین می‌خوانید؟
    Opa, kommst … am Sonntag zu uns?|du|Sie|ihr|بابابزرگ، یکشنبه پیش ما می‌آیی؟
    Lea und Nils, wann fahrt … nach Hause?|ihr|Sie|du|لئا و نیلس، کی به خانه می‌روید؟
    Herr Meier, suchen … den Aufzug?|Sie|du|ihr|آقای مایر، دنبال آسانسور می‌گردید؟
    Tom, hast … heute Sport?|du|Sie|ihr|تام، امروز ورزش داری؟
    Sara und Paul, kennt … den Weg zum Bahnhof?|ihr|Sie|du|سارا و پاول، راه ایستگاه قطار را بلدید؟
    Frau Lang, unterschreiben … bitte hier.|Sie|du|ihr|خانم لانگ، لطفاً اینجا امضا کنید.
    [14005]
    Da steht … Fahrrad.|ein|eine|einen|آنجا یک دوچرخه هست.
    Das ist … Karte für morgen.|eine|ein|einen|این یک بلیت برای فرداست.
    Ist das … Schlüssel?|ein|eine|einen|این یک کلید است؟
    Vor der Küche steht … Person.|eine|ein|einen|جلوی آشپزخانه یک نفر ایستاده است.
    Da liegt … Brief für dich.|ein|eine|einen|آنجا نامه‌ای برایت هست.
    Neben dem Fenster steht … Pflanze.|eine|ein|einen|کنار پنجره یک گلدان گیاه هست.
    In der Küche steht … Tisch.|ein|eine|einen|در آشپزخانه یک میز هست.
    Im Schrank liegt … Handtuch.|ein|eine|einen|در کمد یک حوله هست.
    Vor der Schule ist … Bushaltestelle.|eine|ein|einen|جلوی مدرسه یک ایستگاه اتوبوس هست.
    Draußen sitzt … Vogel auf dem Zaun.|ein|eine|einen|بیرون پرنده‌ای روی حصار نشسته است.
    Hier fehlt … Seite.|eine|ein|einen|اینجا یک صفحه کم است.
    Ist das … Geschenk für Lara?|ein|eine|einen|این یک هدیه برای لاراست؟
    Auf dem Papier steht … Telefonnummer.|eine|ein|einen|روی کاغذ یک شماره تلفن نوشته شده است.
    Im Zimmer schläft … Baby.|ein|eine|einen|در اتاق نوزادی خوابیده است.
    Auf der Straße liegt … Mütze.|eine|ein|einen|روی خیابان یک کلاه افتاده است.
    An der Wand hängt … Kalender.|ein|eine|einen|تقویمی به دیوار آویزان است.
    Ist das … neue Kamera?|eine|ein|einen|این یک دوربین جدید است؟
    Da kommt … Bus aus Bonn.|ein|eine|einen|آنجا یک اتوبوس از بن می‌آید.
    Auf dem Teller liegt … Birne.|eine|ein|einen|روی بشقاب یک گلابی هست.
    Unter dem Sofa liegt … Spielzeugauto.|ein|eine|einen|زیر مبل یک ماشین اسباب‌بازی هست.
    [14006]
    Ich nehme … Mantel.|den|der|dem|پالتو را برمی‌دارم.
    Wir besuchen … Museum.|das|dem|des|از موزه دیدن می‌کنیم.
    Hast du … Tasche dabei?|die|der|dem|کیف را همراه داری؟
    Sie liest … Brief.|den|der|dem|او نامه را می‌خواند.
    Er schließt … Schrank.|den|der|dem|او کمد را می‌بندد.
    Wir räumen … Zimmer auf.|das|dem|des|اتاق را مرتب می‌کنیم.
    Nina holt … Zeitung aus der Küche.|die|der|dem|نینا روزنامه را از آشپزخانه می‌آورد.
    Maria öffnet … Koffer im Flur.|den|der|dem|ماریا چمدان را در راهرو باز می‌کند.
    Paul wäscht … Auto vor dem Haus.|das|dem|des|پاول ماشین را جلوی خانه می‌شوید.
    Seht ihr … Brücke dort?|die|der|dem|آن پل را آنجا می‌بینید؟
    Timo schiebt … Wagen zur Kasse.|den|der|dem|تیمو چرخ خرید را تا صندوق هل می‌دهد.
    Ich hole … Salz aus dem Schrank.|das|dem|des|نمک را از کمد می‌آورم.
    Wir hängen … Jacke an den Haken.|die|der|dem|کاپشن را به قلاب آویزان می‌کنیم.
    Lea fotografiert … Baum im Garten.|den|der|dem|لئا از درخت باغ عکس می‌گیرد.
    Kannst du … Fenster öffnen?|das|dem|des|می‌توانی پنجره را باز کنی؟
    Ich stelle … Flasche in den Kühlschrank.|die|der|dem|بطری را در یخچال می‌گذارم.
    Wir nehmen heute … Bus zur Schule.|den|der|dem|امروز با اتوبوس به مدرسه می‌رویم.
    Der Hund frisst … Brot.|das|dem|des|سگ نان را می‌خورد.
    Adam nimmt … Teller vom Tisch.|die|der|dem|آدام بشقاب‌ها را از روی میز برمی‌دارد.
    Die Kinder wecken … Opa.|den|der|dem|بچه‌ها پدربزرگ را بیدار می‌کنند.
    [14007]
    Im Park sehe ich … Hund.|einen|ein|eine|در پارک یک سگ می‌بینم.
    Ich brauche … Jacke für den Winter.|eine|ein|einen|برای زمستان یک کاپشن لازم دارم.
    Am Eingang kaufe ich … Ticket.|ein|einen|eine|در ورودی یک بلیت می‌خرم.
    Heute essen wir … Fisch, sondern Gemüse.|keinen|keine|kein|امروز ماهی نمی‌خوریم؛ سبزیجات می‌خوریم.
    Lina kauft … Regenschirm.|einen|ein|eine|لینا یک چتر می‌خرد.
    Mama bringt … Handtuch.|ein|einen|eine|مادر یک حوله می‌آورد.
    Für die Post brauche ich … Briefmarke.|eine|einen|ein|برای نامه‌فرستادن یک تمبر لازم دارم.
    Wir bestellen … Kaffee mit Milch.|einen|eine|ein|یک قهوه با شیر سفارش می‌دهیم.
    Zum Geburtstag bekommt Emil … Fahrrad.|ein|einen|eine|امیل برای تولد یک دوچرخه می‌گیرد.
    Die Gäste suchen … Bank zum Sitzen.|eine|ein|einen|مهمان‌ها دنبال نیمکتی برای نشستن می‌گردند.
    Wir brauchen … Schrank, sondern ein Regal.|keinen|kein|keine|کمد لازم نداریم، یک قفسه لازم داریم.
    Er liest … Buch, sondern eine Zeitschrift.|kein|keine|keinen|او کتاب نمی‌خواند، مجله می‌خواند.
    Nora trägt … Mütze, sondern einen Hut.|keine|keinen|kein|نورا کلاه بافتنی نپوشیده، کلاه لبه‌دار پوشیده است.
    Der Junge malt … Bild für seine Oma.|ein|eine|einen|پسر برای مادربزرگش یک نقاشی می‌کشد.
    Wir finden … Platz im Schatten.|einen|eine|ein|یک جا در سایه پیدا می‌کنیم.
    Mia schickt … Nachricht an ihren Bruder.|eine|ein|einen|میا برای برادرش یک پیام می‌فرستد.
    Er trägt … Korb in die Küche.|einen|ein|eine|او یک سبد به آشپزخانه می‌برد.
    Ich kaufe … Jacke, sondern einen Mantel.|keine|kein|keinen|کاپشن نمی‌خرم، پالتو می‌خرم.
    Wir hören … Ansage am Bahnhof.|eine|ein|einen|در ایستگاه قطار یک اعلان می‌شنویم.
    Ich brauche … Glas für den Saft.|ein|einen|eine|برای آب‌میوه یک لیوان لازم دارم.
    [14008]
    Das Wetter ist … schön.|nicht|kein|keine|هوا خوب نیست.
    Sie kann heute … kommen.|nicht|kein|keinen|او امروز نمی‌تواند بیاید.
    Ich finde das Handy … .|nicht|kein|keine|گوشی را پیدا نمی‌کنم.
    Warum trinkst du den Saft … ?|nicht|kein|keinen|چرا آب‌میوه را نمی‌نوشی؟
    Das Brot ist … frisch.|nicht|kein|keine|نان تازه نیست.
    Der Park ist abends … offen.|nicht|kein|keine|پارک عصرها باز نیست.
    Ich kenne diese Straße … .|nicht|kein|keine|این خیابان را نمی‌شناسم.
    Die Jacke ist … teuer.|nicht|kein|keine|کاپشن گران نیست.
    Er spricht heute … laut.|nicht|kein|keine|او امروز بلند حرف نمی‌زند.
    Das Kind mag den Tee … .|nicht|kein|keine|بچه آن چای را دوست ندارد.
    Du musst morgen … arbeiten.|nicht|kein|keine|فردا لازم نیست کار کنی.
    Dieser Weg ist … kurz.|nicht|kein|keine|این راه کوتاه نیست.
    Wir schlafen am Wochenende … lange.|nicht|kein|keine|آخر هفته تا دیروقت نمی‌خوابیم.
    Dein Handy ist … kaputt.|nicht|kein|keine|گوشی‌ات خراب نیست.
    Ich höre die Musik … .|nicht|kein|keine|صدای موسیقی را نمی‌شنوم.
    Das Wasser ist … kalt.|nicht|kein|keine|آب سرد نیست.
    Dieser Stuhl ist … frei.|nicht|kein|keine|این صندلی خالی نیست.
    Sie kann den Text … lesen.|nicht|kein|keine|او نمی‌تواند آن متن را بخواند.
    Mein Bruder ist … da.|nicht|kein|keine|برادرم اینجا نیست.
    Warum ist die Tür … offen?|nicht|kein|keine|چرا در باز نیست؟
    [14009]
    … du heute den Bus?|Nimmst|Du nimmst|Nehmen|امروز با اتوبوس می‌روی؟
    … das Fenster offen?|Ist|Das Fenster ist|Sein|پنجره باز است؟
    … ihr hier warten?|Müsst|Ihr müsst|Muss|باید اینجا منتظر بمانید؟
    … wir morgen einkaufen?|Gehen|Wir gehen|Gehst|فردا خرید می‌رویم؟
    … dein Bruder heute lange?|Arbeitet|Dein Bruder arbeitet|Arbeiten|برادرت امروز تا دیروقت کار می‌کند؟
    … ihr nach der Schule zu uns?|Kommt|Ihr kommt|Kommen|بعد از مدرسه به خانهٔ ما می‌آیید؟
    … du hier einen Stuhl?|Findest|Du findest|Finden|اینجا یک صندلی پیدا می‌کنی؟
    … das Glas auf dem Tisch?|Steht|Das Glas steht|Stehen|لیوان روی میز است؟
    … du gerade die Zeitung?|Liest|Du liest|Lesen|الان داری روزنامه می‌خوانی؟
    … Mia in dieser Straße?|Wohnt|Mia wohnt|Wohnen|میا در این خیابان زندگی می‌کند؟
    … Sie morgen einen Tisch für zwei Personen?|Haben|Sie haben|Habt|برای فردا میز دونفره دارید؟
    … wir zusammen zum Sport?|Gehen|Wir gehen|Geht|با هم به ورزش می‌رویم؟
    … Ada frisches Brot?|Kauft|Ada kauft|Kaufen|آدا نان تازه می‌خرد؟
    … die Suppe gut?|Schmeckt|Die Suppe schmeckt|Schmecken|سوپ خوشمزه است؟
    … die Gäste schon da?|Sind|Die Gäste sind|Seid|مهمان‌ها از حالا اینجا هستند؟
    … du den Koffer allein?|Trägst|Du trägst|Tragen|چمدان را تنها می‌بری؟
    … ihr morgen Unterricht?|Habt|Ihr habt|Haben|فردا کلاس دارید؟
    … der Hund durch den Garten?|Läuft|Der Hund läuft|Laufen|سگ از میان باغ می‌دود؟
    … der Zug pünktlich?|Ist|Der Zug ist|Sind|قطار به‌موقع می‌رسد؟
    … Mara einen neuen Job?|Hat|Mara hat|Haben|مارا شغل جدیدی دارد؟
    [14010]
    … kocht heute? – Jasmin.|Wer|Wen|Was|چه کسی امروز غذا می‌پزد؟ یاسمین.
    … besuchst du? – Meinen Bruder.|Wen|Wer|Was|به دیدن چه کسی می‌روی؟ برادرم.
    … liest du? – Eine Zeitung.|Was|Wer|Wen|چه می‌خوانی؟ یک روزنامه.
    … hilft dir? – Mein Vater.|Wer|Wen|Was|چه کسی کمکت می‌کند؟ پدرم.
    … kommt morgen mit? – Unsere Nachbarin.|Wer|Wen|Was|چه کسی فردا همراه می‌آید؟ همسایه‌مان.
    … rufst du an? – Meinen Vater.|Wen|Wer|Was|به چه کسی زنگ می‌زنی؟ به پدرم.
    … hängt an der Wand? – Ein Bild.|Was|Wer|Wen|چه چیزی به دیوار آویزان است؟ یک عکس.
    … hat den Schlüssel? – Frau Weber.|Wer|Wen|Was|کلید دست کیست؟ دست خانم وبر.
    … holst du ab? – Meine Tante.|Wen|Wer|Was|دنبال چه کسی می‌روی؟ دنبال خاله‌ام.
    … nimmst du zum Picknick mit? – Obst und Brot.|Was|Wer|Wen|برای پیک‌نیک چه می‌بری؟ میوه و نان.
    … wohnt über uns? – Herr Roth.|Wer|Wen|Was|چه کسی بالای خانهٔ ما زندگی می‌کند؟ آقای روت.
    … fragst du nach dem Weg? – Einen Polizisten.|Wen|Wer|Was|راه را از چه کسی می‌پرسی؟ از یک پلیس.
    … braucht ihr für das Rezept? – Tomaten.|Was|Wer|Wen|برای این دستور غذا چه لازم دارید؟ گوجه‌فرنگی.
    … bringt die Getränke? – Mein Bruder.|Wer|Wen|Was|چه کسی نوشیدنی‌ها را می‌آورد؟ برادرم.
    … lädt Nora ein? – Ihre Freundin.|Wen|Wer|Was|نورا چه کسی را دعوت می‌کند؟ دوستش را.
    … hast du im Rucksack? – Ein Buch.|Was|Wer|Wen|در کوله‌پشتی‌ات چه داری؟ یک کتاب.
    … spielt heute Klavier? – Das Mädchen dort.|Wer|Wen|Was|امروز چه کسی پیانو می‌زند؟ آن دختر.
    … sieht dein Bruder im Park? – Einen Freund.|Wen|Wer|Was|برادرت چه کسی را در پارک می‌بیند؟ یک دوست را.
    … ist in der Flasche? – Wasser.|Was|Wer|Wen|داخل بطری چیست؟ آب.
    … öffnet das Fenster? – Die Lehrerin.|Wer|Wen|Was|چه کسی پنجره را باز می‌کند؟ معلم.
    [14011]
    Um acht Uhr … der Kurs.|beginnt|der Kurs beginnt|beginnen|ساعت هشت کلاس آغاز می‌شود.
    Am Montag … ich nach Bonn.|fahre|ich fahre|fahren|دوشنبه به بن می‌روم.
    Nach dem Essen … wir die Küche auf.|räumen|wir räumen|räumt|پس از غذا آشپزخانه را مرتب می‌کنیم.
    Heute Abend … Tom eine Suppe.|kocht|Tom kocht|kochen|تام امشب سوپ می‌پزد.
    Nach der Arbeit … ich Deutsch.|lerne|ich lerne|lernt|پس از کار آلمانی می‌خوانم.
    Am Nachmittag … meine Oma zu Besuch.|kommt|meine Oma kommt|kommen|بعدازظهر مادربزرگم به دیدنمان می‌آید.
    Im Sommer … wir oft ans Meer.|fahren|wir fahren|fährt|تابستان اغلب به کنار دریا می‌رویم.
    Vor dem Kurs … Nils die Bücher.|holt|Nils holt|holen|پیش از کلاس نیلس کتاب‌ها را می‌آورد.
    Jeden Samstag … Lina Tennis.|spielt|Lina spielt|spielen|لینا هر شنبه تنیس بازی می‌کند.
    Nach der Schule … ich Brot.|kaufe|ich kaufe|kauft|بعد از مدرسه نان می‌خرم.
    Vor dem Eingang … die Schüler.|warten|die Schüler warten|wartet|دانش‌آموزان جلوی ورودی منتظرند.
    Zuerst … der Kellner die Karte.|bringt|der Kellner bringt|bringen|اول پیشخدمت منو را می‌آورد.
    Zum Frühstück … ich meistens Tee.|trinke|ich trinke|trinkt|برای صبحانه معمولاً چای می‌نوشم.
    Nach dem Regen … das Kind in den Garten.|läuft|das Kind läuft|laufen|بعد از باران بچه به باغ می‌دود.
    In der Pause … Tina eine Nachricht.|schreibt|Tina schreibt|schreiben|در وقت استراحت، تینا پیام می‌نویسد.
    Nach dem Film … die Gäste nach Hause.|gehen|die Gäste gehen|geht|بعد از فیلم مهمان‌ها به خانه می‌روند.
    Am Dienstag … die Post erst am Nachmittag.|kommt|die Post kommt|kommen|سه‌شنبه پست تازه بعدازظهر می‌رسد.
    Vor dem Spaziergang … Paul seine Jacke an.|zieht|Paul zieht|ziehen|قبل از پیاده‌روی پاول کاپشنش را می‌پوشد.
    Auf dem Schreibtisch … die Bücher für morgen.|liegen|die Bücher liegen|liegt|کتاب‌های فردا روی میز تحریر هستند.
    Im Winter … wir gern in der warmen Küche.|sitzen|wir sitzen|sitzt|زمستان دوست داریم در آشپزخانهٔ گرم بنشینیم.
    [14012]
    Der Bus kommt … sieben Uhr.|um|am|im|اتوبوس ساعت هفت می‌آید.
    Wir spielen … Samstag Fußball.|am|um|im|شنبه فوتبال بازی می‌کنیم.
    Mein Geburtstag ist … Mai.|im|am|um|تولدم در ماه مه است.
    Die Sprechstunde beginnt … halb neun.|um|am|im|ساعت ملاقات از هشت و نیم شروع می‌شود.
    Der Laden ist … Freitag länger offen.|am|um|im|فروشگاه جمعه بیشتر باز می‌ماند.
    Wir treffen uns … zwölf Uhr am Eingang.|um|am|im|ساعت دوازده کنار ورودی همدیگر را می‌بینیم.
    … Juni haben wir Urlaub.|Im|Am|Um|در ماه ژوئن مرخصی داریم.
    Die Bibliothek ist … Sonntag zu.|am|um|im|کتابخانه یکشنبه بسته است.
    Der Film beginnt … Viertel nach acht.|um|am|im|فیلم ساعت هشت و ربع شروع می‌شود.
    … Frühling blühen viele Blumen.|Im|Am|Um|در بهار گل‌های زیادی می‌شکفند.
    Ich arbeite lieber … Vormittag.|am|um|im|ترجیح می‌دهم پیش از ظهر کار کنم.
    … sechs klingelt mein Wecker.|Um|Am|Im|ساعت شش زنگ ساعت بیدارباشم به صدا درمی‌آید.
    Viele Kinder spielen … Winter im Schnee.|im|um|am|بسیاری از بچه‌ها زمستان در برف بازی می‌کنند.
    … Mittwoch gehen wir ins Schwimmbad.|Am|Um|Im|چهارشنبه به استخر می‌رویم.
    Die letzte Bahn fährt … Mitternacht.|um|am|im|آخرین قطار نیمه‌شب حرکت می‌کند.
    Meine Schwester beginnt … September eine Ausbildung.|im|um|am|خواهرم در سپتامبر دورهٔ آموزش حرفه‌ای را شروع می‌کند.
    Ich gehe … Wochenende in den Park.|am|um|im|آخر هفته به پارک می‌روم.
    Der Kurs endet … Dezember.|im|um|am|کلاس در دسامبر تمام می‌شود.
    Die Apotheke schließt … halb sieben.|um|am|im|داروخانه شش و نیم می‌بندد.
    Wir besuchen Oma … 4. April.|am|um|im|چهارم آوریل به دیدن مادربزرگ می‌رویم.
    [14013]
    Sie kommt … Österreich.|aus|nach|zu|او اهل اتریش است.
    Nächste Woche fahren wir … Köln.|nach|aus|von|هفتهٔ آینده به کلن می‌رویم.
    Ich komme gerade … der Schule.|aus|nach|durch|همین حالا از مدرسه می‌آیم.
    Fahrt ihr im Sommer … Italien?|nach|aus|von|تابستان به ایتالیا می‌روید؟
    Eva fliegt morgen … Berlin.|nach|aus|zu|اوا فردا به برلین پرواز می‌کند.
    Mein Kollege kommt … Tunesien.|aus|nach|zu|همکارم اهل تونس است.
    Der Bus fährt direkt … Potsdam.|nach|aus|zu|اتوبوس مستقیم به پوتسدام می‌رود.
    Woher kommt der Brief? – … Frankreich.|Aus|Nach|Zu|نامه از کجا می‌آید؟ از فرانسه.
    Er nimmt die Brille … der Tasche.|aus|nach|zu|او عینک را از داخل کیف برمی‌دارد.
    Fahrt ihr im Herbst … Spanien?|nach|aus|zu|پاییز به اسپانیا می‌روید؟
    Das Wasser läuft … der Flasche.|aus|nach|zu|آب از بطری بیرون می‌ریزد.
    Wann zieht Mira … Dresden?|nach|aus|zu|میرا کی به درسدن نقل مکان می‌کند؟
    Die Gäste kommen gerade … dem Kino.|aus|nach|zu|مهمان‌ها همین الان از سینما بیرون می‌آیند.
    Wir gehen nach dem Essen … Hause.|nach|aus|zu|بعد از غذا به خانه می‌رویم.
    Der Zug fährt … Jena weiter.|nach|aus|zu|قطار به مسیرش تا ینا ادامه می‌دهد.
    Sie holt den Kuchen … dem Ofen.|aus|nach|zu|او کیک را از فر بیرون می‌آورد.
    Das ist eine Postkarte … Japan.|aus|nach|zu|این یک کارت‌پستال از ژاپن است.
    Meine Eltern reisen nächste Woche … Polen.|nach|aus|zu|والدینم هفتهٔ آینده به لهستان سفر می‌کنند.
    Die Jacke ist … Wolle.|aus|nach|zu|کاپشن از پشم است.
    Morgen fahren wir mit dem Zug … Basel.|nach|aus|zu|فردا با قطار به بازل می‌رویم.
    [14014]
    Ich fahre mit … Fahrrad.|dem|das|den|با دوچرخه می‌روم.
    Mara kommt mit … Schwester.|ihrer|ihre|ihren|مارا با خواهرش می‌آید.
    Wir essen mit … Gabel.|einer|eine|einen|با چنگال غذا می‌خوریم.
    Gehst du mit … Kindern zum Spielplatz?|den|die|das|با بچه‌ها به زمین بازی می‌روی؟
    Wir fahren mit … Zug nach Hause.|dem|den|das|با قطار به خانه می‌رویم.
    Tina spricht mit … Lehrerin.|der|die|den|تینا با معلم حرف می‌زند.
    Eva spielt mit … Nachbarn Karten.|den|die|das|اوا با همسایه‌ها ورق بازی می‌کند.
    Ich gehe mit … Vater einkaufen.|meinem|meinen|mein|با پدرم برای خرید می‌روم.
    Er schneidet das Papier mit … Schere.|einer|eine|ein|کاغذ را با یک قیچی می‌برد.
    Du fährst mit … Bus zur Arbeit.|dem|den|das|با اتوبوس به محل کار می‌روی.
    Mila kommt mit … Tante zum Fest.|ihrer|ihre|ihren|میلا با خاله‌اش به جشن می‌آید.
    Sie schreibt mit … Bleistift.|einem|ein|einen|او با یک مداد می‌نویسد.
    Ich spiele mit … Freunden Fußball.|meinen|meine|meinem|با دوستانم فوتبال بازی می‌کنم.
    Wir kommen mit … Straßenbahn.|der|die|den|با تراموا می‌آییم.
    Nora malt mit … Pinsel.|dem|den|das|نورا با قلم‌مو نقاشی می‌کند.
    Paul isst die Suppe mit … Löffel.|einem|einen|ein|پاول سوپ را با یک قاشق می‌خورد.
    Lea teilt das Zimmer mit … Freundin.|einer|eine|einen|لئا اتاق را با یک دوست شریک است.
    Der Gast zahlt mit … Handy.|dem|den|das|مهمان با گوشی پرداخت می‌کند.
    Sara wohnt mit … Bruder zusammen.|ihrem|ihren|ihr|سارا با برادرش زندگی می‌کند.
    Wir öffnen das Paket mit … Schere.|der|die|den|بسته را با قیچی باز می‌کنیم.
    [14015]
    Der Mann hilft … Kind.|dem|das|den|مرد به بچه کمک می‌کند.
    Ich danke … Lehrerin.|der|die|den|از معلم تشکر می‌کنم.
    Kannst du … beim Lesen helfen?|mir|mich|ich|می‌توانی در خواندن به من کمک کنی؟
    Wir danken … für deine Hilfe.|dir|dich|du|از تو برای کمکت متشکریم.
    Nina hilft … Fahrer beim Tragen.|dem|den|das|نینا در حمل وسایل به راننده کمک می‌کند.
    Tim dankt … Kollegin für den Tipp.|der|die|den|تیم از همکارش بابت راهنمایی تشکر می‌کند.
    Sie hilft … beim Umzug.|uns|wir|unser|او در اسباب‌کشی به ما کمک می‌کند.
    Der Junge ist neu. Die Klasse hilft … .|ihm|ihn|er|پسر تازه‌وارد است. کلاس به او کمک می‌کند.
    Wir danken … für das Geschenk.|euch|ihr|euer|از شما بابت هدیه تشکر می‌کنیم.
    Der Lehrer hilft … Schülern mit der Aufgabe.|den|die|das|معلم در انجام تکلیف به دانش‌آموزان کمک می‌کند.
    Hilfst du … mit meiner Tasche?|mir|mich|ich|برای بردن کیفم به من کمک می‌کنی؟
    Oma hat gekocht. Ich danke … dafür.|ihr|sie|ihren|مادربزرگ غذا پخته است. برای این کار از او تشکر می‌کنم.
    Herr Weber, ich danke … für Ihre Nachricht.|Ihnen|Sie|Ihr|آقای وبر، از شما بابت پیامتان تشکر می‌کنم.
    Ich helfe … gern bei deiner Arbeit.|dir|dich|du|با خوشحالی در کارت به تو کمک می‌کنم.
    Die Lehrerin dankt … Vater für seinen Anruf.|dem|den|der|معلم از پدر بابت تماسش تشکر می‌کند.
    Max hilft … Freundin bei der Suche.|einer|eine|ein|ماکس در جست‌وجو به یکی از دوستانش کمک می‌کند.
    Meine Eltern haben mir geholfen. Ich danke … .|ihnen|sie|ihr|والدینم به من کمک کرده‌اند. از آن‌ها تشکر می‌کنم.
    Emil hilft … Frau mit dem Koffer.|der|die|das|امیل برای حمل چمدان به خانم کمک می‌کند.
    Wir danken … Trainer für das Spiel.|unserem|unseren|unser|از مربی‌مان بابت بازی تشکر می‌کنیم.
    Das Mädchen hilft … Kind auf dem Spielplatz.|einem|einen|ein|دختر در زمین بازی به یک کودک کمک می‌کند.
    [14016]
    Ich habe ein Fahrrad. Das ist … Fahrrad.|mein|meine|meinen|دوچرخه دارم. این دوچرخهٔ من است.
    Du hast eine Tasche. Wo ist … Tasche?|deine|dein|deinen|کیف داری. کیفت کجاست؟
    Ich suche … Schlüssel.|meinen|meine|meinem|دنبال کلیدم می‌گردم.
    Du hast zwei Brüder. Wie heißen … Brüder?|deine|dein|deinen|دو برادر داری. نام برادرانت چیست؟
    Ich arbeite hier. Das ist … Büro.|mein|meinen|meine|من اینجا کار می‌کنم. این دفتر من است.
    Du fährst morgen ab. Wo ist … Fahrkarte?|deine|dein|deinen|فردا راه می‌افتی. بلیت سفرت کجاست؟
    Das ist Evas Sohn. … Kinderärztin heißt Frau Roth.|Seine|Sein|Seinen|این پسر اواست. نام پزشک کودکانش خانم روت است.
    Jonas hat ein Fahrrad. Das ist … Fahrrad.|sein|seine|seinen|یوناس دوچرخه دارد. این دوچرخهٔ اوست.
    Wir haben eine Katze. … Katze heißt Mimi.|Unsere|Unser|Unseren|ما گربه داریم. اسم گربه‌مان میمی است.
    Kinder, hier ist … Zimmer.|euer|eure|euren|بچه‌ها، این اتاق شماست.
    Die Gäste nehmen … Jacken mit.|ihre|ihr|ihren|مهمان‌ها کاپشن‌هایشان را با خود می‌برند.
    Herr Wolf, zeigen Sie bitte … Pass.|Ihren|Ihre|Ihr|آقای ولف، لطفاً گذرنامه‌تان را نشان دهید.
    Ich rufe … Schwester an.|meine|mein|meinen|به خواهرم زنگ می‌زنم.
    Du hast einen Stift. Darf ich … Stift nehmen?|deinen|deine|dein|خودکار داری. می‌توانم خودکارت را بردارم؟
    Tim sucht … Schuhe.|seine|sein|seinen|تیم دنبال کفش‌هایش می‌گردد.
    Wir wohnen hier. Das ist … Haus.|unser|unsere|unseren|اینجا زندگی می‌کنیم. این خانهٔ ماست.
    Sara und Paul, nehmt … Bücher mit!|eure|euer|euren|سارا و پاول، کتاب‌هایتان را همراه ببرید.
    Lukas packt … Handy ein.|sein|seinen|seine|لوکاس گوشی‌اش را در کیف می‌گذارد.
    Das ist Ninas Koffer. Sie holt … Koffer vom Bus.|ihren|ihre|ihr|این چمدان نیناست. او چمدانش را از اتوبوس برمی‌دارد.
    Frau Lang, hier liegt … Brille.|Ihre|Ihren|Ihr|خانم لانگ، عینکتان اینجاست.
    [14017]
    Ich … bitte einen Tee.|möchte|möchtest|möchten|لطفاً یک چای می‌خواهم.
    Was … ihr essen?|möchtet|möchtest|möchte|چه می‌خواهید بخورید؟
    Frau Neukirch, … Sie Wasser?|möchten|möchtest|möchtet|خانم نویکیرش، آب میل دارید؟
    Wir … die Rechnung, bitte.|möchten|möchtet|möchte|صورتحساب را می‌خواهیم، لطفاً.
    Ich … eine Fahrkarte nach Ulm.|möchte|möchtest|möchtet|یک بلیت به مقصد اولم می‌خواهم.
    … Sie ein Stück Kuchen, Frau Braun?|Möchten|Möchtest|Möchtet|خانم براون، یک تکه کیک میل دارید؟
    Wann … du kommen?|möchtest|möchte|möchtet|کی می‌خواهی بیایی؟
    Wir … heute bar bezahlen.|möchten|möchte|möchtet|می‌خواهیم امروز نقدی پرداخت کنیم.
    Was … ihr nach dem Essen machen?|möchtet|möchten|möchte|بعد از غذا می‌خواهید چه کار کنید؟
    Sara … einen Tisch am Fenster.|möchte|möchten|möchtest|سارا یک میز کنار پنجره می‌خواهد.
    Meine Eltern … länger bleiben.|möchten|möchtet|möchte|والدینم می‌خواهند بیشتر بمانند.
    … du auch einen Apfel?|Möchtest|Möchte|Möchtet|تو هم یک سیب می‌خواهی؟
    Ich … bitte ein Zimmer für zwei Nächte.|möchte|möchtest|möchtet|لطفاً یک اتاق برای دو شب می‌خواهم.
    … ihr in den Garten gehen, Kinder?|Möchtet|Möchten|Möchtest|بچه‌ها می‌خواهید به باغ بروید؟
    Herr Paul, wie … Sie bezahlen?|möchten|möchtet|möchte|آقای پاول، چطور می‌خواهید پرداخت کنید؟
    Der Gast … eine Speisekarte.|möchte|möchtet|möchtest|مهمان یک منو می‌خواهد.
    Die Kinder … noch ein Spiel spielen.|möchten|möchtet|möchtest|بچه‌ها می‌خواهند یک بازی دیگر هم بکنند.
    Ich … das Geschenk einpacken lassen.|möchte|möchten|möchtet|می‌خواهم هدیه را برایم کادو کنند.
    Was … du trinken?|möchtest|möchtet|möchte|چه می‌خواهی بنوشی؟
    Wir … morgen früh abreisen.|möchten|möchte|möchtet|می‌خواهیم فردا صبح زود راه بیفتیم.
    [14018]
    … ich hier sitzen?|Darf|Dürfen|Darfst|اجازه هست اینجا بنشینم؟
    Ihr … hier nicht rauchen.|dürft|darfst|dürfen|اینجا اجازه ندارید سیگار بکشید.
    Die Kinder … heute länger spielen.|dürfen|dürft|darf|بچه‌ها امروز اجازه دارند بیشتر بازی کنند.
    … du bis neun draußen bleiben?|Darfst|Darf|Dürft|اجازه داری تا نه بیرون بمانی؟
    … wir hier fotografieren?|Dürfen|Dürft|Darf|اجازه هست اینجا عکس بگیریم؟
    Niko … heute bis zehn wach bleiben.|darf|dürfen|dürft|نیکو امروز اجازه دارد تا ساعت ده بیدار بماند.
    Du … mein Fahrrad nehmen.|darfst|darf|dürfen|اجازه داری دوچرخه‌ام را برداری.
    In der Bibliothek … ihr leise sprechen.|dürft|darfst|dürfen|در کتابخانه اجازه دارید آهسته صحبت کنید.
    … ich die Tür schließen?|Darf|Darfst|Dürfen|اجازه دارم در را ببندم؟
    Die Gäste … den Aufzug benutzen.|dürfen|dürft|darf|مهمان‌ها اجازه دارند از آسانسور استفاده کنند.
    … du deine Freunde mitbringen?|Darfst|Darf|Dürft|اجازه داری دوستانت را همراه بیاوری؟
    … ihr hier Ball spielen?|Dürft|Darfst|Dürfen|اجازه دارید اینجا توپ بازی کنید؟
    Wir … am Sonntag nicht im Hof parken.|dürfen|darf|dürft|اجازه نداریم یکشنبه در حیاط پارک کنیم.
    Der Hund … hier nicht hinein.|darf|darfst|dürfen|سگ اجازه ندارد اینجا وارد شود.
    Frau Berg, Sie … sich hier hinsetzen.|dürfen|dürft|darfst|خانم برگ، می‌توانید اینجا بنشینید.
    Ich … im Zug kein Fahrrad mitnehmen.|darf|dürfen|dürft|اجازه ندارم دوچرخه را به داخل قطار ببرم.
    Die Schüler … sich einen Platz aussuchen.|dürfen|darf|dürft|دانش‌آموزان اجازه دارند جای خودشان را انتخاب کنند.
    Du … den Stift behalten.|darfst|dürft|darf|اجازه داری خودکار را نگه داری.
    Das Kind … ohne Ticket mitfahren.|darf|dürft|dürfen|کودک اجازه دارد بدون بلیت سوار شود.
    Kinder, ihr … jetzt in den Garten gehen.|dürft|darfst|darf|بچه‌ها، حالا اجازه دارید به باغ بروید.
    [14019]
    … du Ski fahren?|Kannst|Kann|Könnt|می‌توانی اسکی کنی؟
    Meine Schwester … gut schwimmen.|kann|kannst|können|خواهرم خوب شنا می‌کند.
    Wir … den Weg zu Fuß gehen.|können|kann|könnt|می‌توانیم مسیر را پیاده برویم.
    … ihr Klavier spielen?|Könnt|Kann|Können|می‌توانید پیانو بزنید؟
    Ich … die Nummer nicht lesen.|kann|kannst|könnt|نمی‌توانم شماره را بخوانم.
    Wo … du dein Handy laden?|kannst|kann|könnt|گوشی‌ات را کجا می‌توانی شارژ کنی؟
    Mira … sehr gut zeichnen.|kann|können|kannst|میرا خیلی خوب نقاشی می‌کند.
    Wir … am Abend zusammen lernen.|können|könnt|kann|می‌توانیم شب با هم درس بخوانیم.
    Wie … ihr zum Flughafen kommen?|könnt|kannst|können|چطور می‌توانید به فرودگاه بروید؟
    … dein Bruder Brot backen?|Kann|Kannst|Können|برادرت می‌تواند نان بپزد؟
    … du mir deine Adresse schicken?|Kannst|Könnt|Kann|می‌توانی نشانی‌ات را برایم بفرستی؟
    … Sie mir helfen, Frau Kurz?|Können|Könnt|Kannst|خانم کورتس، می‌توانید کمکم کنید؟
    Die Gäste … im Hof Pause machen.|können|kann|könnt|مهمان‌ها می‌توانند در حیاط استراحت کنند.
    Das Baby … noch nicht sprechen.|kann|kannst|können|نوزاد هنوز نمی‌تواند حرف بزند.
    Ihr … das Spiel hier spielen.|könnt|können|kannst|شما می‌توانید این بازی را اینجا انجام دهید.
    … ich hier mit Karte zahlen?|Kann|Können|Kannst|می‌توانم اینجا با کارت پرداخت کنم؟
    Mein Vater … das Fahrrad reparieren.|kann|kannst|könnt|پدرم می‌تواند دوچرخه را تعمیر کند.
    Wir … das Wasser nicht trinken.|können|kann|könnt|نمی‌توانیم این آب را بنوشیم.
    Warum … du morgen nicht kommen?|kannst|können|könnt|چرا نمی‌توانی فردا بیایی؟
    … ihr den Tisch zusammen tragen?|Könnt|Kann|Kannst|می‌توانید میز را با هم حمل کنید؟
    [14020]
    … Sie bitte langsam.|Sprechen|Sprich|Sprecht|لطفاً آهسته صحبت کنید.
    … Sie die Tür bitte zu.|Machen|Mach|Macht|لطفاً در را ببندید.
    … Sie bitte hier.|Warten|Warte|Wartest|لطفاً اینجا منتظر بمانید.
    … Sie sich bitte.|Setzen|Setze|Setzt|لطفاً بنشینید.
    … Sie bitte den ersten Satz.|Lesen|Lies|Lest|لطفاً جملهٔ اول را بخوانید.
    … Sie bitte den Bus zur Stadtmitte.|Nehmen|Nimm|Nehmt|لطفاً با اتوبوس به مرکز شهر بروید.
    … Sie bitte am Montag wieder.|Kommen|Komm|Kommt|لطفاً دوشنبه دوباره بیایید.
    … Sie mir bitte Ihr Ticket.|Zeigen|Zeigst|Zeigt|لطفاً بلیتتان را به من نشان دهید.
    … Sie Ihren Namen auf das Blatt.|Schreiben|Schreib|Schreibt|نامتان را روی برگه بنویسید.
    … Sie bitte noch einen Moment hier.|Bleiben|Bleib|Bleibt|لطفاً یک لحظهٔ دیگر اینجا بمانید.
    … Sie an der nächsten Haltestelle aus.|Steigen|Steig|Steigt|ایستگاه بعد پیاده شوید.
    … Sie sich bitte den Dialog an.|Hören|Hör|Hört|لطفاً به گفت‌وگو گوش کنید.
    … Sie mir bitte den Schlüssel.|Geben|Gib|Gebt|لطفاً کلید را به من بدهید.
    … Sie bitte das Fenster.|Öffnen|Öffne|Öffnet|لطفاً پنجره را باز کنید.
    … Sie morgen im Büro an.|Rufen|Ruf|Ruft|فردا به دفتر زنگ بزنید.
    … Sie bitte geradeaus.|Fahren|Fahr|Fahrt|لطفاً مستقیم برانید.
    … Sie bitte um neun Uhr hier.|Seien|Sei|Seid|لطفاً ساعت نه اینجا باشید.
    … Sie bitte ein Glas Wasser.|Trinken|Trink|Trinkt|لطفاً یک لیوان آب بنوشید.
    … Sie bitte am Empfang nach.|Fragen|Frag|Fragt|لطفاً از پذیرش سؤال کنید.
    … Sie bitte die Adresse noch einmal.|Prüfen|Prüfe|Prüft|لطفاً نشانی را دوباره بررسی کنید.
    [14021]
    Ich kaufe Brot … Milch.|und|aber|denn|هم نان می‌خرم هم شیر.
    Ich esse gern Fisch, … heute gibt es keinen.|aber|oder|und zwar|ماهی دوست دارم، اما امروز ماهی نداریم.
    Möchtest du Tee … Wasser? Wähle eins.|oder|aber|denn|چای می‌خواهی یا آب؟ یکی را انتخاب کن.
    Ich lese ein Buch … höre gleichzeitig Musik.|und|denn|weil|کتاب می‌خوانم و هم‌زمان موسیقی گوش می‌کنم.
    Wir brauchen Milch … Wasser. Bitte bring beides mit.|und|aber|oder|شیر و آب لازم داریم. لطفاً هر دو را همراه بیاور.
    Das Café ist klein, … sehr gemütlich.|aber|und|oder|کافه کوچک است، اما خیلی دنج است.
    Was nimmst du: ein Glas … eine Tasse?|oder|und|aber|کدام را برمی‌داری، یک لیوان یا یک فنجان؟
    Paul … Sara kommen heute zu zweit.|und|aber|oder|پاول و سارا امروز دونفری می‌آیند.
    Er ist schon am Bahnhof, … der Zug ist noch nicht da.|aber|und|oder|او به ایستگاه رسیده است، اما قطار هنوز نرسیده.
    Möchtest du bar … mit Karte zahlen? Du kannst nur eins wählen.|oder|und|aber|نقدی می‌خواهی پرداخت کنی یا با کارت؟ فقط می‌توانی یکی را انتخاب کنی.
    Wir besuchen Opa … Oma. Beide freuen sich schon.|und|aber|oder|به دیدن پدربزرگ و مادربزرگ می‌رویم. هر دو از حالا خوشحال‌اند.
    Ich habe Zeit, … ich bin heute zu müde.|aber|und|oder|وقت دارم، اما امروز خیلی خسته‌ام.
    Treffen wir uns um acht … um neun? Entscheide du.|oder|und|aber|ساعت هشت همدیگر را ببینیم یا نه؟ تو انتخاب کن.
    Auf dem Frühstückstisch stehen Brot … Käse. Ich nehme von beidem etwas.|und|aber|oder|روی میز صبحانه نان و پنیر هست. از هر دو کمی برمی‌دارم.
    Die Schuhe gefallen mir, … sie sind zu klein.|aber|und|oder|از کفش‌ها خوشم می‌آید، اما خیلی کوچک‌اند.
    Entweder wir gehen zu Fuß … wir nehmen den Bus.|oder|und|aber|یا پیاده می‌رویم یا با اتوبوس.
    Nina spricht Deutsch … Englisch. Beide Sprachen hat sie in der Schule gelernt.|und|aber|oder|نینا آلمانی و انگلیسی حرف می‌زند. هر دو زبان را در مدرسه یاد گرفته است.
    Das Fahrrad ist alt, … es fährt noch gut.|aber|und|oder|دوچرخه کهنه است، اما هنوز خوب کار می‌کند.
    Entweder du kommst jetzt … wir warten bis morgen.|oder|und|aber|یا الان می‌آیی یا تا فردا صبر می‌کنیم.
    Heute scheint die Sonne, … es ist kalt.|aber|und|oder|امروز آفتاب می‌تابد، اما هوا سرد است.
    [14022]
    Du … das Schild.|liest|lese|lesen|تابلو را می‌خوانی.
    Er … das Glas in die Küche.|trägt|trage|tragen|او لیوان را به آشپزخانه می‌برد.
    … du mit dem Auto?|Fährst|Fahrt|Fahren|با ماشین می‌روی؟
    Das Kind … nachts gut.|schläft|schlafe|schlafen|کودک شب‌ها خوب می‌خوابد.
    Am Morgen … du einen Apfel.|isst|essen|esst|صبح یک سیب می‌خوری.
    Der Verkäufer … mir den Bon.|gibt|geben|gebe|فروشنده رسید را به من می‌دهد.
    Du … die Straßenbahn zur Schule.|nimmst|nehme|nehmen|با تراموا به مدرسه می‌روی.
    Der Bus … zum Flughafen.|fährt|fahre|fahren|اتوبوس به فرودگاه می‌رود.
    Warum … du den Vogel nicht?|siehst|sehe|sehen|چرا پرنده را نمی‌بینی؟
    Nora … die Nachricht auf dem Handy.|liest|lese|lesen|نورا پیام را روی گوشی می‌خواند.
    Du … schon gut Deutsch.|sprichst|spreche|sprecht|از حالا به‌خوبی آلمانی حرف می‌زنی.
    Das Mädchen … nach Hause.|läuft|laufe|laufen|دختر به خانه می‌دود.
    Meine Nachbarin … uns beim Packen.|hilft|helfen|helft|همسایه‌ام در بسته‌بندی به ما کمک می‌کند.
    Du … heute einen roten Mantel.|trägst|tragst|tragt|امروز پالتوی قرمز پوشیده‌ای.
    Tim … oft seinen Schlüssel.|vergisst|vergessen|vergesse|تیم اغلب کلیدش را فراموش می‌کند.
    Der Zug … in Mainz.|hält|haltet|halten|قطار در ماینتس توقف می‌کند.
    Du … deiner Schwester die Tasche.|gibst|gebe|geben|کیف را به خواهرت می‌دهی.
    Der Junge … den Ball mit.|nimmt|nehmt|nehmen|پسر توپ را همراه می‌برد.
    Mara … das Obst.|wäscht|wascht|waschen|مارا میوه‌ها را می‌شوید.
    Du … am Sonntag oft bis neun.|schläfst|schlafe|schlafen|یکشنبه اغلب تا ساعت نه می‌خوابی.
""".trimIndent()

private val a1RuleFeedback = mapOf(
    1L to "حرف تعریف را با جنس اسم هماهنگ کن. گروه اسمی در این جمله فاعل است.",
    2L to "در جملهٔ خبری و پرسشِ دارای واژهٔ پرسشی، فعل صرف‌شده در جایگاه دوم می‌آید.",
    6L to "پایان فعل در زمان حال با شخص و شمار فاعل عوض می‌شود.",
    7L to "بخش جداشدنیِ فعل صرف‌شده در پایان جملهٔ اصلی می‌آید. معنی جمله نشان می‌دهد کدام فعل درست است.",
    8L to "فعل مدال را با فاعل هماهنگ کن و فعل اصلی را به‌صورت مصدر در پایان بگذار.",
    9L to "پس از عددِ بیشتر از یک، صورت جمع اسم لازم است. املای جمع را همراه با تغییرهای احتمالی ریشه یاد بگیر.",
    21L to "برای مکان ثابت «Wo»، برای مقصد «Wohin» و برای زمان «Wann» بپرس. پاسخِ جمله راهنمای انتخاب است.",
    22L to "برای منفی کردن اسم بدون حرف تعریف معین از «kein» استفاده کن. پایان آن را با جنس، شمار و حالت اسم هماهنگ کن.",
    14001L to "ضمیر فاعلی باید با شخص، شمار و در سوم‌شخص مفرد با جنس دستوری اسم هماهنگ باشد.",
    14002L to "برای فعل «sein» شکل مناسب فاعل را انتخاب کن. شکل جمعِ خطاب رسمی نیز «sind» است.",
    14003L to "شکل فعل «haben» تابع فاعل است. برای «du» از «hast» و برای سوم‌شخص مفرد از «hat» استفاده کن.",
    14004L to "برای یک مخاطب خودمانی «du»، برای چند مخاطب خودمانی «ihr» و برای خطاب رسمی «Sie» به کار می‌رود.",
    14005L to "در حالت فاعلی، حرف تعریف نکرهٔ مذکر و خنثی «ein» و حرف تعریف نکرهٔ مؤنث «eine» است.",
    14006L to "حرف تعریف معین در مفعول مستقیم فقط برای مذکر مفرد از «der» به «den» تغییر می‌کند.",
    14007L to "در مفعول مستقیم، شکل نکرهٔ مذکر مفرد «einen» و شکل منفی آن «keinen» است. پایان مؤنث و خنثی را جداگانه بررسی کن.",
    14008L to "برای منفی کردن ویژگی، فعل یا جمله حاوی اسم معین از «nicht» استفاده کن. جای آن به بخشی بستگی دارد که منفی می‌شود.",
    14009L to "در پرسش بله یا خیر، فعل صرف‌شده پیش از فاعل می‌آید.",
    14010L to "«Wer» دربارهٔ فاعل انسانی و «Wen» دربارهٔ مفعول مستقیم انسانی می‌پرسد. برای اشیا و کارها معمولاً «Was» می‌آید.",
    14011L to "عبارت زمان یا مکان می‌تواند آغاز جمله باشد. در این حالت فعل صرف‌شده جایگاه دوم و فاعل بعد از آن است.",
    14012L to "برای ساعت از «um»، برای روز و تاریخ از «am» و برای ماه و فصل از «im» استفاده کن.",
    14013L to "«aus» مبدأ یا خروج از داخل را نشان می‌دهد. «nach» پیش از نام شهر و بیشتر کشورهایی که حرف تعریف ندارند، مقصد را نشان می‌دهد.",
    14014L to "حرف اضافهٔ «mit» همیشه داتیو می‌گیرد. حرف تعریف یا صفت ملکی را با جنس و شمار اسم هماهنگ کن.",
    14015L to "شخصی که به او کمک می‌کنی یا از او تشکر می‌کنی، بعد از «helfen» و «danken» در حالت داتیو می‌آید.",
    14016L to "ریشهٔ صفت ملکی از صاحب می‌آید. پایان آن به جنس، شمار و حالت اسمِ بعد از جای خالی بستگی دارد.",
    14017L to "برای بیان خواستهٔ مؤدبانه صورت «möchte» و صرف مناسبِ فاعل را به کار ببر.",
    14018L to "برای اجازه و منع از «dürfen» استفاده کن. صورت فعل را با فاعل هماهنگ کن.",
    14019L to "برای بیان توانایی یا امکان از «können» استفاده کن. مصدرِ فعل اصلی بدون «zu» در انتها می‌آید.",
    14020L to "در دستور رسمی فعل را پیش از «Sie» بگذار. در فعل جداشدنی، بخش جداشدنی در پایان می‌آید.",
    14021L to "«und» دو مورد را جمع می‌کند، «aber» تضاد را نشان می‌دهد و «oder» بین گزینه‌ها انتخاب می‌گذارد.",
    14022L to "در برخی فعل‌ها واکهٔ ریشه برای «du» و سوم‌شخص مفرد تغییر می‌کند. صورت مناسب را با فاعل جمله تطبیق بده.",
)

internal val a1GrammarPractice: Map<String, List<MultipleChoiceDrillItem>> = buildMap {
    var topic: Long? = null
    val sections = linkedMapOf<Long, MutableList<MultipleChoiceDrillItem>>()
    a1GapSource.lineSequence().filter { it.isNotBlank() }.forEach { line ->
        if (line.startsWith('[')) {
            val id = line.removeSurrounding("[", "]").toLong()
            check(sections.put(id, mutableListOf()) == null) { "Duplicate A1 topic $id" }
            topic = id
        } else {
            val fields = line.split('|')
            require(fields.size == 5 && fields.none { it.isBlank() })
            val (prompt, answer, first, second, meaning) = fields
            require(prompt.count { it == '…' } == 1 && setOf(answer, first, second).size == 3)
            val id = checkNotNull(topic)
            val question = gap(prompt, answer, first, second, meaning)
            sections.getValue(id).add(question.copy(explanationFa = a1RuleFeedback.getValue(id)))
        }
    }
    sections.forEach { (topicId, questions) -> put(a1GrammarDrillId(topicId), questions.toList()) }
}
