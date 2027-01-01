package com.kazemieh.vajehban.drill

import com.kazemieh.vajehban.common.study.a1GrammarDrillId

private val a1GapSource = """
    [1]
    … Zeitung liegt auf dem Sofa.|Die|Der|Das|روزنامه روی مبل است.
    … Mädchen liest im Garten.|Das|Der|Die|دختر در باغ مطالعه می‌کند.
    … Fahrer wartet vor dem Bus.|Der|Die|Das|راننده جلوی اتوبوس منتظر است.
    … Tasche ist blau.|Die|Das|Der|کیف آبی است.
    [2]
    Morgen … wir unsere Tante.|besuchen|wir besuchen|besucht wir|فردا به دیدن خاله‌مان می‌رویم.
    Wo … dein Fahrrad?|steht|dein Fahrrad steht|stehen|دوچرخه‌ات کجاست؟
    Im Garten … die Kinder.|spielen|die Kinder spielen|spielt|بچه‌ها در باغ بازی می‌کنند.
    Heute … Nora früher nach Hause.|geht|Nora geht|gehen|نورا امروز زودتر به خانه می‌رود.
    [6]
    Wir … eine Suppe.|kochen|kocht|kochst|سوپ می‌پزیم.
    Du … oft im Park.|joggst|jogge|joggen|اغلب در پارک آهسته می‌دوی.
    Ihr … die Tür.|öffnet|öffne|öffnen|در را باز می‌کنید.
    Meine Cousine … im Chor.|singt|singst|singen|دخترخاله‌ام در گروه هم‌خوانی می‌خواند.
    [7]
    Um sechs Uhr stehe ich … .|auf|ein|mit|ساعت شش از خواب بلند می‌شوم.
    Der Zug fährt um zehn Uhr … .|ab|aus|zu|قطار ساعت ده حرکت می‌کند.
    Bitte mach das Licht … .|aus|mit|bei|لطفاً چراغ را خاموش کن.
    Meine Schwester ruft mich heute Abend … .|an|aus|zu|خواهرم امشب به من زنگ می‌زند.
    [8]
    Wir … morgen früh losfahren. Der erste Termin ist um acht.|müssen|musst|muss|باید فردا صبح زود راه بیفتیم. اولین قرار ساعت هشت است.
    Ich … heute im Laden aushelfen.|soll|sollen|sollst|قرار است امروز در مغازه کمک کنم.
    Maria … am Wochenende im Garten arbeiten.|will|wollen|willst|ماریا می‌خواهد آخر هفته در باغ کار کند.
    Ihr … eure Passkarten mitbringen.|müsst|musst|muss|باید کارت‌های عبورتان را همراه بیاورید.
    [9]
    eine Hand – zwei …|Hände|Hande|Handen|یک دست، دو دست
    eine Uhr – drei …|Uhren|Uhre|Uhr|یک ساعت، سه ساعت
    ein Schrank – vier …|Schränke|Schranke|Schränken|یک کمد، چهار کمد
    ein Foto – fünf …|Fotos|Foten|Fotoen|یک عکس، پنج عکس
    [21]
    … wohnt Max? – In Kassel.|Wo|Wohin|Wann|ماکس کجا زندگی می‌کند؟ در کاسل.
    … geht ihr? – Zum Markt.|Wohin|Woher|Wann|کجا می‌روید؟ به بازار.
    … kommt Lea zurück? – Am Donnerstag.|Wann|Wo|Wohin|لئا کی برمی‌گردد؟ پنجشنبه.
    … steht der Koffer? – Neben der Tür.|Wo|Wohin|Wann|چمدان کجاست؟ کنار در.
    [22]
    Ich trinke … Milch.|keine|kein|keinen|شیر نمی‌نوشم.
    Da steht … Auto.|kein|keine|keinen|آنجا ماشینی نیست.
    Wir kaufen … Stuhl.|keinen|keine|kein|صندلی نمی‌خریم.
    Nora hat … Geschwister.|keine|keinen|keinem|نورا خواهر یا برادری ندارد.
    [14001]
    Das ist meine Oma. … lebt in Ulm.|Sie|Er|Es|این مادربزرگم است. او در اولم زندگی می‌کند.
    Wo ist das Handy? … liegt hier.|Es|Er|Sie|گوشی کجاست؟ اینجا روی میز است.
    Lea und ich sind müde. … gehen nach Hause.|Wir|Ihr|Du|لئا و من خسته‌ایم. به خانه می‌رویم.
    Das ist der Kursleiter. … heißt Herr Hess.|Er|Sie|Es|این مدرس دوره است. نامش آقای هس است.
    [14002]
    Ich … am Freitag frei.|bin|bist|ist|جمعه وقت آزاد دارم.
    … du schon in der Schule?|Bist|Ist|Bin|الان در مدرسه‌ای؟
    Die Milch … im Kühlschrank.|ist|bin|seid|شیر در یخچال است.
    Wann … ihr in Hamburg?|seid|sind|bist|کی در هامبورگ هستید؟
    [14003]
    Ich … zwei Karten für das Kino.|habe|hat|hast|دو بلیت سینما دارم.
    … du heute Zeit?|Hast|Hat|Habt|امروز وقت داری؟
    Lukas … eine neue Wohnung.|hat|haben|habt|لوکاس خانهٔ تازه‌ای دارد.
    Was … ihr im Rucksack?|habt|hast|hat|در کوله‌پشتی چه دارید؟
    [14004]
    Herr Weber, sprechen … auch Englisch?|Sie|du|ihr|آقای وبر، انگلیسی هم صحبت می‌کنید؟
    Tim, bist … morgen zu Hause?|du|Sie|ihr|تیم، فردا خانه‌ای؟
    Lea und Tom, kommt … mit zum See?|ihr|du|Sie|لئا و تام، با ما به دریاچه می‌آیید؟
    Frau Kaya, möchten … einen Kaffee?|Sie|du|ihr|خانم کایا، قهوه میل دارید؟
    [14005]
    Da steht … Fahrrad.|ein|eine|einen|آنجا یک دوچرخه هست.
    Das ist … Karte für morgen.|eine|ein|einen|این یک بلیت برای فرداست.
    Ist das … Schlüssel?|ein|eine|einen|این یک کلید است؟
    Vor der Küche steht … Person.|eine|ein|einen|جلوی آشپزخانه یک نفر ایستاده است.
    [14006]
    Ich nehme … Mantel.|den|der|dem|پالتو را برمی‌دارم.
    Wir besuchen … Museum.|das|dem|des|از موزه دیدن می‌کنیم.
    Hast du … Tasche dabei?|die|der|dem|کیف را همراه داری؟
    Sie liest … Brief.|den|der|dem|او نامه را می‌خواند.
    [14007]
    Im Park sehe ich … Hund.|einen|ein|eine|در پارک یک سگ می‌بینم.
    Ich brauche … Jacke für den Winter.|eine|ein|einen|برای زمستان یک کاپشن لازم دارم.
    Am Eingang kaufe ich … Ticket.|ein|einen|eine|در ورودی یک بلیت می‌خرم.
    Heute essen wir … Fisch, sondern Gemüse.|keinen|keine|kein|امروز ماهی نمی‌خوریم؛ سبزیجات می‌خوریم.
    [14008]
    Das Wetter ist … schön.|nicht|kein|keine|هوا خوب نیست.
    Sie kann heute … kommen.|nicht|kein|keinen|او امروز نمی‌تواند بیاید.
    Ich finde das Handy … .|nicht|kein|keine|گوشی را پیدا نمی‌کنم.
    Warum trinkst du den Saft … ?|nicht|kein|keinen|چرا آب‌میوه را نمی‌نوشی؟
    [14009]
    … du heute den Bus?|Nimmst|Du nimmst|Nehmen|امروز با اتوبوس می‌روی؟
    … das Fenster offen?|Ist|Das Fenster ist|Sein|پنجره باز است؟
    … ihr hier warten?|Müsst|Ihr müsst|Muss|باید اینجا منتظر بمانید؟
    … wir morgen einkaufen?|Gehen|Wir gehen|Gehst|فردا خرید می‌رویم؟
    [14010]
    … kocht heute? – Jasmin.|Wer|Wen|Was|چه کسی امروز غذا می‌پزد؟ یاسمین.
    … besuchst du? – Meinen Bruder.|Wen|Wer|Was|به دیدن چه کسی می‌روی؟ برادرم.
    … liest du? – Eine Zeitung.|Was|Wer|Wen|چه می‌خوانی؟ یک روزنامه.
    … hilft dir? – Mein Vater.|Wer|Wen|Was|چه کسی کمکت می‌کند؟ پدرم.
    [14011]
    Um acht Uhr … der Kurs.|beginnt|der Kurs beginnt|beginnen|ساعت هشت کلاس آغاز می‌شود.
    Am Montag … ich nach Bonn.|fahre|ich fahre|fahren|دوشنبه به بن می‌روم.
    Nach dem Essen … wir die Küche auf.|räumen|wir räumen|räumt|پس از غذا آشپزخانه را مرتب می‌کنیم.
    Heute Abend … Tom eine Suppe.|kocht|Tom kocht|kochen|تام امشب سوپ می‌پزد.
    [14012]
    Der Bus kommt … sieben Uhr.|um|am|im|اتوبوس ساعت هفت می‌آید.
    Wir spielen … Samstag Fußball.|am|um|im|شنبه فوتبال بازی می‌کنیم.
    Mein Geburtstag ist … Mai.|im|am|um|تولدم در ماه مه است.
    Die Sprechstunde beginnt … halb neun.|um|am|im|ساعت ملاقات از هشت و نیم شروع می‌شود.
    [14013]
    Sie kommt … Österreich.|aus|nach|zu|او اهل اتریش است.
    Nächste Woche fahren wir … Köln.|nach|aus|von|هفتهٔ آینده به کلن می‌رویم.
    Ich komme gerade … der Schule.|aus|nach|durch|همین حالا از مدرسه می‌آیم.
    Fahrt ihr im Sommer … Italien?|nach|aus|von|تابستان به ایتالیا می‌روید؟
    [14014]
    Ich fahre mit … Fahrrad.|dem|das|den|با دوچرخه می‌روم.
    Mara kommt mit … Schwester.|ihrer|ihre|ihren|مارا با خواهرش می‌آید.
    Wir essen mit … Gabel.|einer|eine|einen|با چنگال غذا می‌خوریم.
    Gehst du mit … Kindern zum Spielplatz?|den|die|das|با بچه‌ها به زمین بازی می‌روی؟
    [14015]
    Der Mann hilft … Kind.|dem|das|den|مرد به بچه کمک می‌کند.
    Ich danke … Lehrerin.|der|die|den|از معلمم تشکر می‌کنم.
    Kannst du … beim Lesen helfen?|mir|mich|ich|می‌توانی در خواندن به من کمک کنی؟
    Wir danken … für deine Hilfe.|dir|dich|du|از تو برای کمکت متشکریم.
    [14016]
    Ich habe ein Fahrrad. Das ist … Fahrrad.|mein|meine|meinen|دوچرخه دارم. این دوچرخهٔ من است.
    Du hast eine Tasche. Wo ist … Tasche?|deine|dein|deinen|کیف داری. کیفت کجاست؟
    Ich suche … Schlüssel.|meinen|meine|meinem|دنبال کلیدم می‌گردم.
    Du hast zwei Brüder. Wie heißen … Brüder?|deine|dein|deinen|دو برادر داری. نام برادرانت چیست؟
    [14017]
    Ich … bitte einen Tee.|möchte|möchtest|möchten|لطفاً یک چای می‌خواهم.
    Was … ihr essen?|möchtet|möchtest|möchte|چه می‌خواهید بخورید؟
    Frau Neukirch, … Sie Wasser?|möchten|möchtest|möchtet|خانم نویکیرش، آب میل دارید؟
    Wir … die Rechnung, bitte.|möchten|möchtet|möchte|صورتحساب را می‌خواهیم، لطفاً.
    [14018]
    … ich hier sitzen?|Darf|Dürfen|Darfst|اجازه هست اینجا بنشینم؟
    Ihr … hier nicht rauchen.|dürft|darfst|dürfen|اینجا اجازه ندارید سیگار بکشید.
    Die Kinder … heute länger spielen.|dürfen|dürft|darf|بچه‌ها امروز اجازه دارند بیشتر بازی کنند.
    … du bis neun draußen bleiben?|Darfst|Darf|Dürft|اجازه داری تا نه بیرون بمانی؟
    [14019]
    … du Ski fahren?|Kannst|Kann|Könnt|می‌توانی اسکی کنی؟
    Meine Schwester … gut schwimmen.|kann|kannst|können|خواهرم خوب شنا می‌کند.
    Wir … den Weg zu Fuß gehen.|können|kann|könnt|می‌توانیم مسیر را پیاده برویم.
    … ihr Klavier spielen?|Könnt|Kann|Können|می‌توانید پیانو بزنید؟
    [14020]
    … Sie bitte langsam.|Sprechen|Sprich|Sprecht|لطفاً آهسته صحبت کنید.
    … Sie die Tür bitte zu.|Machen|Mach|Macht|لطفاً در را ببندید.
    … Sie bitte hier.|Warten|Warte|Wartest|لطفاً اینجا منتظر بمانید.
    … Sie sich bitte.|Setzen|Setze|Setzt|لطفاً بنشینید.
    [14021]
    Ich kaufe Brot … Milch.|und|aber|denn|هم نان می‌خرم هم شیر.
    Ich esse gern Fisch, … heute gibt es keinen.|aber|oder|und zwar|ماهی دوست دارم، اما امروز ماهی نداریم.
    Möchtest du Tee … Wasser? Wähle eins.|oder|aber|denn|چای می‌خواهی یا آب؟ یکی را انتخاب کن.
    Ich lese ein Buch … höre gleichzeitig Musik.|und|denn|weil|کتاب می‌خوانم و هم‌زمان موسیقی گوش می‌کنم.
    [14022]
    Du … das Schild.|liest|lese|lesen|تابلو را می‌خوانی.
    Er … das Glas in die Küche.|trägt|trage|tragen|او لیوان را به آشپزخانه می‌برد.
    … du mit dem Auto?|Fährst|Fahrt|Fahren|با ماشین می‌روی؟
    Das Kind … nachts gut.|schläft|schlafe|schlafen|کودک شب‌ها خوب می‌خوابد.
""".trimIndent()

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
            sections.getValue(checkNotNull(topic)).add(gap(prompt, answer, first, second, meaning))
        }
    }
    sections.forEach { (topicId, questions) -> put(a1GrammarDrillId(topicId), questions.toList()) }
}
