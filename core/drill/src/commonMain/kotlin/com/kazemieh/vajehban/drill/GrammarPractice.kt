package com.kazemieh.vajehban.drill

/** The correct form stays attached to its sentence until practiceSet shuffles the options. */
internal fun gap(sentence: String, answer: String, first: String, second: String, meaning: String): MultipleChoiceDrillItem {
    val solved = sentence.replace("…", answer)
    return MultipleChoiceDrillItem(
        prompt = sentence, subtitle = meaning, options = listOf(answer, first, second),
        correctIndex = 0, germanKey = solved, persianHint = meaning, explanationFa = solved,
    )
}

val grammarPractice: Map<String, List<MultipleChoiceDrillItem>> = linkedMapOf(
    "presentVerb" to listOf(
        gap("Ich … nach Hause.", "gehe", "gehst", "geht", "به خانه می‌روم."),
        gap("Du … sehr gut Deutsch.", "sprichst", "sprecht", "sprechen", "خیلی خوب آلمانی صحبت می‌کنی."),
        gap("Er … einen Apfel.", "isst", "esse", "esst", "او یک سیب می‌خورد."),
        gap("Wir … zusammen.", "lernen", "lernt", "lernst", "با هم درس می‌خوانیم."),
        gap("Ihr … in Berlin.", "wohnt", "wohne", "wohnen", "شما در برلین زندگی می‌کنید."),
        gap("Meine Eltern … morgen.", "kommen", "kommt", "kommst", "والدینم فردا می‌آیند."),
    ),
    "pastAux" to listOf(
        gap("Ich … nach Hause gegangen.", "bin", "habe", "ist", "به خانه رفته‌ام."),
        gap("Wir … das Spiel gewonnen.", "haben", "sind", "seid", "بازی را برده‌ایم."),
        gap("Sie … ein Buch gelesen.", "hat", "ist", "bin", "او کتابی خوانده است."),
        gap("Du … früh aufgestanden.", "bist", "hast", "seid", "زود بیدار شده‌ای."),
        gap("Ihr … in Köln geblieben.", "seid", "habt", "sind", "در کلن مانده‌اید."),
        gap("Die Kinder … zusammen gespielt.", "haben", "sind", "hat", "بچه‌ها با هم بازی کرده‌اند."),
    ),
    "participle" to listOf(
        gap("Ich habe lange ….", "geschlafen", "geschlaft", "schlief", "مدت زیادی خوابیدم."),
        gap("Wir haben viel ….", "gesehen", "geseht", "sahen", "چیزهای زیادی دیدیم."),
        gap("Sie hat Tee ….", "getrunken", "getrinkt", "trank", "او چای نوشید."),
        gap("Er hat Brot ….", "gekauft", "gekaufen", "kaufte", "او نان خرید."),
        gap("Ich habe den Brief ….", "geschrieben", "geschreibt", "schrieb", "نامه را نوشتم."),
        gap("Wir sind früh ….", "gekommen", "gekommt", "kamen", "زود آمدیم."),
    ),
    "modalVerb" to listOf(
        gap("Ich … schwimmen.", "kann", "können", "kannst", "می‌توانم شنا کنم."),
        gap("Du … hier warten.", "musst", "müssen", "muss", "باید اینجا منتظر بمانی."),
        gap("Ihr … draußen spielen.", "dürft", "darf", "dürfen", "اجازه دارید بیرون بازی کنید."),
        gap("Wir … morgen verreisen.", "wollen", "will", "wollt", "می‌خواهیم فردا سفر کنیم."),
        gap("Er … mehr schlafen.", "soll", "sollen", "sollst", "باید بیشتر بخوابد."),
        gap("Meine Kinder … schon lesen.", "können", "kann", "könnt", "فرزندانم دیگر می‌توانند بخوانند."),
    ),
    "pluralForm" to listOf(
        gap("ein Buch – zwei …", "Bücher", "Buche", "Buchen", "دو کتاب"),
        gap("ein Haus – drei …", "Häuser", "Hause", "Hausen", "سه خانه"),
        gap("ein Kind – vier …", "Kinder", "Kinde", "Kinds", "چهار کودک"),
        gap("ein Apfel – zwei …", "Äpfel", "Apfeln", "Äpfeln", "دو سیب"),
        gap("eine Stadt – fünf …", "Städte", "Stadte", "Städten", "پنج شهر"),
        gap("ein Zug – zwei …", "Züge", "Zügen", "Zuge", "دو قطار"),
    ),
    "negativeForm" to listOf(
        gap("Ich habe … Zeit.", "keine", "keinen", "kein", "وقت ندارم."),
        gap("Das ist … Problem.", "kein", "keine", "keiner", "مشکلی نیست."),
        gap("Wir haben … Hund.", "keinen", "kein", "keine", "سگ نداریم."),
        gap("Hier ist … Platz.", "kein", "keinen", "keine", "اینجا جا نیست."),
        gap("Ich sehe … Kinder.", "keine", "keinen", "kein", "هیچ بچه‌ای نمی‌بینم."),
        gap("Er hilft … Menschen.", "keinem", "keiner", "kein", "او به هیچ انسانی کمک نمی‌کند."),
    ),
    "pronouns" to listOf(
        gap("Hilfst du …?", "mir", "mich", "ich", "به من کمک می‌کنی؟"),
        gap("Ich sehe ….", "dich", "dir", "du", "تو را می‌بینم."),
        gap("Das gehört ….", "ihm", "ihn", "er", "این مال اوست."),
        gap("Sie ruft … an.", "mich", "mir", "ich", "او به من زنگ می‌زند."),
        gap("Ich danke ….", "dir", "dich", "du", "از تو سپاسگزارم."),
        gap("Wir besuchen ….", "ihn", "ihm", "er", "به دیدن او می‌رویم."),
    ),
    "comparison" to listOf(
        gap("Berlin ist … als Bonn.", "größer", "groß", "größte", "برلین بزرگ‌تر از بن است."),
        gap("Heute ist es … als gestern.", "wärmer", "warm", "wärmsten", "امروز گرم‌تر از دیروز است."),
        gap("Der Zug ist … als der Bus.", "schneller", "schnell", "schnellste", "قطار سریع‌تر از اتوبوس است."),
        gap("Das geht … als vorher.", "besser", "gut", "beste", "این بهتر از قبل پیش می‌رود."),
        gap("Meine Schwester ist … als ich.", "älter", "alt", "älteste", "خواهرم از من بزرگ‌تر است."),
        gap("Der Tisch ist … als der Stuhl.", "höher", "hoch", "höchste", "میز بلندتر از صندلی است."),
    ),
    "reflexive" to listOf(
        gap("Ich freue … auf morgen.", "mich", "sich", "mir", "مشتاق فردا هستم."),
        gap("Du erinnerst … an Berlin.", "dich", "dir", "sich", "برلین را به یاد می‌آوری."),
        gap("Wir setzen ….", "uns", "euch", "sich", "می‌نشینیم."),
        gap("Ihr beeilt ….", "euch", "uns", "sich", "عجله می‌کنید."),
        gap("Er interessiert … für Musik.", "sich", "ihm", "euch", "او به موسیقی علاقه دارد."),
        gap("Ich putze … die Zähne.", "mir", "mich", "sich", "دندان‌هایم را مسواک می‌زنم."),
    ),
    "questionWord" to listOf(
        gap("… wohnst du? – In Bonn.", "Wo", "Wann", "Wer", "کجا زندگی می‌کنی؟ در بن."),
        gap("… beginnt der Kurs? – Um neun.", "Wann", "Wer", "Woher", "کلاس چه موقع شروع می‌شود؟ ساعت نه."),
        gap("… kommt mit? – Lina.", "Wer", "Wo", "Wie", "چه کسی همراه می‌آید؟ لینا."),
        gap("… kostet das? – Zehn Euro.", "Wie viel", "Wie lange", "Woher", "این چقدر است؟ ده یورو."),
        gap("… kommst du? – Aus Wien.", "Woher", "Wohin", "Wer", "از کجا می‌آیی؟ از وین."),
        gap("… bleibst du? – Drei Tage.", "Wie lange", "Wer", "Wie oft", "چقدر می‌مانی؟ سه روز."),
    ),
    "separable" to listOf(
        gap("Ich stehe um sieben ….", "auf", "an", "mit", "ساعت هفت از خواب بلند می‌شوم."),
        gap("Wir kaufen heute ….", "ein", "ab", "aus", "امروز خرید می‌کنیم."),
        gap("Er ruft mich ….", "an", "ein", "mit", "او به من زنگ می‌زند."),
        gap("Der Zug fährt um acht ….", "ab", "ein", "mit", "قطار ساعت هشت حرکت می‌کند."),
        gap("Mach bitte das Fenster ….", "zu", "mit", "an", "لطفاً پنجره را ببند."),
        gap("Ich bringe einen Kuchen ….", "mit", "an", "aus", "یک کیک همراه می‌آورم."),
    ),
) + a1GrammarPractice + a2GrammarPractice + b1GrammarPractice + b2GrammarPractice + c1GrammarPractice + c2GrammarPractice
