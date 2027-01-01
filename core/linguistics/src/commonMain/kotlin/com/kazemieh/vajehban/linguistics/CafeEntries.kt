package com.kazemieh.vajehban.linguistics

// Keep IDs stable for history and bookmarks. Levels follow the A1 café chapter.
internal val cafeEntries = listOf(
    DictEntryModel(
        id = 78, lemma = "Kaffee", pos = "اسم", article = "der", plural = "die Kaffees",
        ipa = "ˈkafeː", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("قهوه"), relatedLemmas = listOf("Tee"),
        examples = listOf(
            DictExampleSentence("Einen Kaffee, bitte.", "یک قهوه لطفاً.", "A1"),
            DictExampleSentence("Der Kaffee ist mir zu stark.", "این قهوه برای من زیادی غلیظ است.", "A1"),
        ),
        inflections = mapOf("kaffees" to "Plural"),
    ),
    DictEntryModel(
        id = 79, lemma = "Milch", pos = "اسم", article = "die", plural = null,
        ipa = "mɪlç", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("شیر"), relatedLemmas = listOf("Kaffee"),
        examples = listOf(
            DictExampleSentence("Sie bestellt warme Milch.", "او شیر گرم سفارش می‌دهد.", "A1"),
            DictExampleSentence("Ist die Milch noch frisch?", "شیر هنوز تازه است؟", "A1"),
        ),
    ),
    DictEntryModel(
        id = 80, lemma = "Kuchen", pos = "اسم", article = "der", plural = "die Kuchen",
        ipa = "ˈkuːxn̩", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("کیک"), relatedLemmas = listOf("Café"),
        examples = listOf(
            DictExampleSentence("Der Kuchen ist frisch.", "کیک تازه است.", "A1"),
            DictExampleSentence("Wir teilen uns ein Stück Kuchen.", "یک تکه کیک را با هم تقسیم می‌کنیم.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 81, lemma = "Tee", pos = "اسم", article = "der", plural = "die Tees",
        ipa = "teː", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("چای"), relatedLemmas = listOf("Zitrone"),
        examples = listOf(
            DictExampleSentence("Der Tee zieht fünf Minuten.", "چای پنج دقیقه دم می‌کشد.", "A1"),
            DictExampleSentence("Möchtest du noch eine Tasse Tee?", "یک فنجان چای دیگر می‌خواهی؟", "A1"),
        ),
        inflections = mapOf("tees" to "Plural"),
    ),
    DictEntryModel(
        id = 82, lemma = "Tasse", pos = "اسم", article = "die", plural = "die Tassen",
        ipa = "ˈtasə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("فنجان"), relatedLemmas = listOf("Tee"),
        examples = listOf(
            DictExampleSentence("Meine Tasse hat einen Henkel.", "فنجان من یک دسته دارد.", "A1"),
            DictExampleSentence("Die blaue Tasse gehört mir.", "فنجان آبی مال من است.", "A1"),
        ),
        inflections = mapOf("tassen" to "Plural"),
    ),
    DictEntryModel(
        id = 83, lemma = "Glas", pos = "اسم", article = "das", plural = "die Gläser",
        ipa = "ɡlaːs", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("لیوان"), relatedLemmas = listOf("Wasser"),
        examples = listOf(
            DictExampleSentence("Das Glas ist aus Kristall.", "لیوان از جنس کریستال است.", "A1"),
            DictExampleSentence("Kann ich ein Glas Wasser haben?", "می‌توانم یک لیوان آب بگیرم؟", "A1"),
        ),
        inflections = mapOf("gläser" to "Plural"),
    ),
    DictEntryModel(
        id = 84, lemma = "Zucker", pos = "اسم", article = "der", plural = null,
        ipa = "ˈt͡sʊkɐ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("شکر"), relatedLemmas = listOf("Honig"),
        examples = listOf(
            DictExampleSentence("Ich trinke meinen Kaffee ohne Zucker.", "قهوه‌ام را بدون شکر می‌نوشم.", "A1"),
            DictExampleSentence("Wie viel Zucker brauchst du?", "چقدر شکر لازم داری؟", "A1"),
        ),
    ),
    DictEntryModel(
        id = 85, lemma = "Löffel", pos = "اسم", article = "der", plural = "die Löffel",
        ipa = "ˈlœfl̩", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("قاشق"), relatedLemmas = listOf("Gabel"),
        examples = listOf(
            DictExampleSentence("Mit dem Löffel rühre ich um.", "با قاشق هم می‌زنم.", "A1"),
            DictExampleSentence("Ein Löffel fehlt noch.", "هنوز یک قاشق کم داریم.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 86, lemma = "Gabel", pos = "اسم", article = "die", plural = "die Gabeln",
        ipa = "ˈɡaːbl̩", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("چنگال"), relatedLemmas = listOf("Messer"),
        examples = listOf(
            DictExampleSentence("Die Gabel hat vier Zinken.", "چنگال چهار شاخه دارد.", "A1"),
            DictExampleSentence("Ich brauche eine saubere Gabel.", "یک چنگال تمیز لازم دارم.", "A1"),
        ),
        inflections = mapOf("gabeln" to "Plural"),
    ),
    DictEntryModel(
        id = 87, lemma = "Messer", pos = "اسم", article = "das", plural = "die Messer",
        ipa = "ˈmɛsɐ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("چاقو"), relatedLemmas = listOf("Gabel"),
        examples = listOf(
            DictExampleSentence("Das Messer ist sehr scharf.", "چاقو خیلی تیز است.", "A1"),
            DictExampleSentence("Das Messer liegt neben dem Brot.", "چاقو کنار نان است.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 88, lemma = "Teller", pos = "اسم", article = "der", plural = "die Teller",
        ipa = "ˈtɛlɐ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("بشقاب"), relatedLemmas = listOf("Löffel"),
        examples = listOf(
            DictExampleSentence("Auf dem Teller liegt ein Brötchen.", "یک نان کوچک در بشقاب است.", "A1"),
            DictExampleSentence("Bitte bring noch zwei Teller.", "لطفاً دو بشقاب دیگر بیاور.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 89, lemma = "Brot", pos = "اسم", article = "das", plural = "die Brote",
        ipa = "bʁoːt", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("نان"), relatedLemmas = listOf("Butter"),
        examples = listOf(
            DictExampleSentence("Das Brot kommt frisch aus dem Ofen.", "نان تازه از فر بیرون می‌آید.", "A1"),
            DictExampleSentence("Dieses Brot schmeckt mir besonders gut.", "این نان را خیلی دوست دارم.", "A1"),
        ),
        inflections = mapOf("brote" to "Plural"),
    ),
    DictEntryModel(
        id = 90, lemma = "Butter", pos = "اسم", article = "die", plural = null,
        ipa = "ˈbʊtɐ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("کره"), relatedLemmas = listOf("Brot"),
        examples = listOf(
            DictExampleSentence("Ich streiche Butter auf mein Brot.", "روی نانم کره می‌مالم.", "A1"),
            DictExampleSentence("Die Butter ist im Kühlschrank.", "کره در یخچال است.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 91, lemma = "Käse", pos = "اسم", article = "der", plural = null,
        ipa = "ˈkɛːzə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("پنیر"), relatedLemmas = listOf("Brot"),
        examples = listOf(
            DictExampleSentence("Dieser Käse kommt aus der Schweiz.", "این پنیر از سوئیس است.", "A1"),
            DictExampleSentence("Möchtest du etwas Käse zum Brot?", "کمی پنیر همراه نان می‌خواهی؟", "A1"),
        ),
    ),
    DictEntryModel(
        id = 92, lemma = "Ei", pos = "اسم", article = "das", plural = "die Eier",
        ipa = "aɪ̯", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("تخم‌مرغ"), relatedLemmas = listOf("Frühstück"),
        examples = listOf(
            DictExampleSentence("Das Ei kocht sechs Minuten.", "تخم‌مرغ شش دقیقه می‌پزد.", "A1"),
            DictExampleSentence("Für den Kuchen brauchen wir drei Eier.", "برای کیک سه تخم‌مرغ لازم داریم.", "A1"),
        ),
        inflections = mapOf("eier" to "Plural"),
    ),
    DictEntryModel(
        id = 93, lemma = "Saft", pos = "اسم", article = "der", plural = "die Säfte",
        ipa = "zaft", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("آب‌میوه"), relatedLemmas = listOf("Glas"),
        examples = listOf(
            DictExampleSentence("Wir pressen frischen Saft aus Orangen.", "از پرتقال‌ها آب‌میوهٔ تازه می‌گیریم.", "A1"),
            DictExampleSentence("Der Saft ist heute im Angebot.", "آبمیوه امروز تخفیف دارد.", "A1"),
        ),
        inflections = mapOf("säfte" to "Plural"),
    ),
    DictEntryModel(
        id = 94, lemma = "Zitrone", pos = "اسم", article = "die", plural = "die Zitronen",
        ipa = "t͡siˈtʁoːnə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("لیموترش"), relatedLemmas = listOf("Tee"),
        examples = listOf(
            DictExampleSentence("Ich nehme eine Scheibe Zitrone zum Tee.", "با چای یک برش لیمو می‌خورم.", "A1"),
            DictExampleSentence("Ich nehme meinen Tee mit Zitrone.", "چایم را با لیمو می‌خورم.", "A1"),
        ),
        inflections = mapOf("zitronen" to "Plural"),
    ),
    DictEntryModel(
        id = 95, lemma = "Honig", pos = "اسم", article = "der", plural = null,
        ipa = "ˈhoːnɪç", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("عسل"), relatedLemmas = listOf("Zucker"),
        examples = listOf(
            DictExampleSentence("Die Bienen machen Honig.", "زنبورها عسل درست می‌کنند.", "A1"),
            DictExampleSentence("Zum Frühstück esse ich Brot mit Honig.", "صبحانه نان و عسل می‌خورم.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 96, lemma = "Speisekarte", pos = "اسم", article = "die", plural = "die Speisekarten",
        ipa = "ˈʃpaɪ̯zəˌkaʁtə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("منو"), relatedLemmas = listOf("Bestellung"),
        examples = listOf(
            DictExampleSentence("Auf der Speisekarte stehen alle Gerichte.", "همهٔ غذاها در منو نوشته شده‌اند.", "A1"),
            DictExampleSentence("Kann ich bitte die Speisekarte sehen?", "می‌توانم لطفاً منو را ببینم؟", "A1"),
        ),
        inflections = mapOf("speisekarten" to "Plural"),
    ),
    DictEntryModel(
        id = 97, lemma = "Rechnung", pos = "اسم", article = "die", plural = "die Rechnungen",
        ipa = "ˈʁɛçnʊŋ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("صورت‌حساب"), relatedLemmas = listOf("Trinkgeld"),
        examples = listOf(
            DictExampleSentence("Können wir bitte die Rechnung haben?", "ممکن است لطفاً صورت‌حساب را بیاورید؟", "A1"),
            DictExampleSentence("Auf der Rechnung stehen zwei Kaffee.", "در صورت‌حساب دو قهوه نوشته شده است.", "A1"),
        ),
        inflections = mapOf("rechnungen" to "Plural"),
    ),
    DictEntryModel(
        id = 98, lemma = "Trinkgeld", pos = "اسم", article = "das", plural = "die Trinkgelder",
        ipa = "ˈtʁɪŋkˌɡɛlt", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("انعام"), relatedLemmas = listOf("Rechnung"),
        examples = listOf(
            DictExampleSentence("Wir geben zwei Euro Trinkgeld.", "دو یورو انعام می‌دهیم.", "A1"),
            DictExampleSentence("Wir geben fünf Euro Trinkgeld.", "پنج یورو انعام می‌دهیم.", "A1"),
        ),
        inflections = mapOf("trinkgelder" to "Plural"),
    ),
    DictEntryModel(
        id = 99, lemma = "Bestellung", pos = "اسم", article = "die", plural = "die Bestellungen",
        ipa = "bəˈʃtɛlʊŋ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("سفارش"), relatedLemmas = listOf("Speisekarte"),
        examples = listOf(
            DictExampleSentence("Die Kellnerin nimmt unsere Bestellung auf.", "پیشخدمت سفارش ما را می‌گیرد.", "A1"),
            DictExampleSentence("Ist meine Bestellung schon fertig?", "سفارشم آماده شده است؟", "A1"),
        ),
        inflections = mapOf("bestellungen" to "Plural"),
    ),
    DictEntryModel(
        id = 100, lemma = "Tisch", pos = "اسم", article = "der", plural = "die Tische",
        ipa = "tɪʃ", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("میز"), relatedLemmas = listOf("Stuhl"),
        examples = listOf(
            DictExampleSentence("Der Tisch am Fenster ist frei.", "میز کنار پنجره خالی است.", "A1"),
            DictExampleSentence("Am Fenster ist noch ein Tisch frei.", "کنار پنجره هنوز یک میز خالی است.", "A1"),
        ),
        inflections = mapOf("tische" to "Plural"),
    ),
    DictEntryModel(
        id = 101, lemma = "Stuhl", pos = "اسم", article = "der", plural = "die Stühle",
        ipa = "ʃtuːl", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("صندلی"), relatedLemmas = listOf("Tisch"),
        examples = listOf(
            DictExampleSentence("Der Stuhl hat vier Beine und eine Lehne.", "صندلی چهار پایه و یک تکیه‌گاه دارد.", "A1"),
            DictExampleSentence("Ist dieser Stuhl noch frei?", "این صندلی خالی است؟", "A1"),
        ),
        inflections = mapOf("stühle" to "Plural"),
    ),
    DictEntryModel(
        id = 102, lemma = "Serviette", pos = "اسم", article = "die", plural = "die Servietten",
        ipa = "zɛʁˈvi̯ɛtə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("دستمال سفره"), relatedLemmas = listOf("Teller"),
        examples = listOf(
            DictExampleSentence("Ich wische mir den Mund mit der Serviette ab.", "دهانم را با دستمال سفره پاک می‌کنم.", "A1"),
            DictExampleSentence("Kann ich noch eine Serviette bekommen?", "می‌توانم یک دستمال سفرهٔ دیگر بگیرم؟", "A1"),
        ),
        inflections = mapOf("servietten" to "Plural"),
    ),
    DictEntryModel(
        id = 103, lemma = "Frühstück", pos = "اسم", article = "das", plural = "die Frühstücke",
        ipa = "ˈfʁyːʃtʏk", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("صبحانه"), relatedLemmas = listOf("Ei"),
        examples = listOf(
            DictExampleSentence("Das Frühstück gibt es bis zehn Uhr.", "صبحانه تا ساعت ده سرو می‌شود.", "A1"),
            DictExampleSentence("Das Frühstück beginnt um sieben Uhr.", "صبحانه از ساعت هفت شروع می‌شود.", "A1"),
        ),
        inflections = mapOf("frühstücke" to "Plural"),
    ),
    DictEntryModel(
        id = 104, lemma = "Suppe", pos = "اسم", article = "die", plural = "die Suppen",
        ipa = "ˈzʊpə", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("سوپ"), relatedLemmas = listOf("Löffel"),
        examples = listOf(
            DictExampleSentence("Ich esse die Suppe mit einem Löffel.", "سوپ را با قاشق می‌خورم.", "A1"),
            DictExampleSentence("Heute gibt es Suppe mit Brot.", "امروز سوپ با نان داریم.", "A1"),
        ),
        inflections = mapOf("suppen" to "Plural"),
    ),
    DictEntryModel(
        id = 105, lemma = "Eis", pos = "اسم", article = "das", plural = null,
        ipa = "aɪ̯s", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("بستنی"), relatedLemmas = listOf("Café"),
        examples = listOf(
            DictExampleSentence("Im Sommer esse ich gern Eis.", "تابستان دوست دارم بستنی بخورم.", "A1"),
            DictExampleSentence("Die Kinder möchten ein Eis.", "بچه‌ها یک بستنی می‌خواهند.", "A1"),
        ),
    ),
    DictEntryModel(
        id = 106, lemma = "Café", pos = "اسم", article = "das", plural = "die Cafés",
        ipa = "kaˈfeː", cefrLevel = "A1", freqRank = null, accentTag = "DE",
        meaningsFa = listOf("کافه"), relatedLemmas = listOf("Kaffee"),
        examples = listOf(
            DictExampleSentence("Das Café öffnet um acht Uhr.", "کافه ساعت هشت باز می‌شود.", "A1"),
            DictExampleSentence("Im Café treffen wir unsere Freunde.", "در کافه دوستانمان را می‌بینیم.", "A1"),
        ),
        inflections = mapOf("cafés" to "Plural"),
    ),
)
