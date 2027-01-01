package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun movingDay() = workshop(
    number = 102,
    title = "اسباب‌کشی",
    grammar = "برای محل ثابت با wo از داتیو استفاده کن. اگر مقصد قرار دادن چیزی را با wohin بیان می‌کنی، حرف اضافهٔ دوحالته با آکوزاتیو می‌آید. مثال را با legen و liegen مقایسه کن.",
    goal = "به هم‌خانه بگو سه وسیله را کجا بگذارد. سپس بگو هر وسیله حالا کجاست.",
    content = """
        der Umzug|اسباب‌کشی|Für den Umzug stellen wir die Kartons [in den] Flur.|برای اسباب‌کشی جعبه‌ها را در راهرو می‌گذاریم.|im|in dem|Dort können wir sie gleich abholen.|می‌توانیم همین حالا آن‌ها را از آنجا برداریم.
        der Karton|جعبهٔ مقوایی|Der schwere Karton steht noch [im] Keller.|جعبهٔ سنگین هنوز در زیرزمین است.|in den|in die|Ich hole ihn nach der Pause.|بعد از استراحت آن را می‌آورم.
        das Regal|قفسه|Stell das Regal bitte [an die] Wand.|لطفاً قفسه را کنار دیوار بگذار.|an der|an dem|Dann bleibt in der Mitte mehr Platz.|آن‌وقت وسط اتاق جای بیشتری می‌ماند.
        die Wand|دیوار|Das Bild hängt [an der] Wand neben der Tür.|تابلو روی دیوار کنار در آویزان است.|an die|an das|Dort kann man es sofort sehen.|آنجا می‌شود آن را فوراً دید.
        der Vorhang|پرده|Wir hängen den Vorhang [vor das] Fenster.|پرده را جلوی پنجره آویزان می‌کنیم.|vor dem|vor der|So kann niemand von draußen hineinsehen.|این‌طوری کسی از بیرون داخل را نمی‌بیند.
        die Schublade|کشو|Leg bitte die Schere [in die] Schublade.|لطفاً قیچی را داخل کشو بگذار.|in der|im|Dann finde ich sie morgen schnell.|آن‌وقت فردا زود پیدایش می‌کنم.
        der Teppich|قالی|Der Teppich liegt [unter dem] Tisch.|قالی زیر میز است.|unter den|unter die|Er passt gut zu den Stühlen.|با صندلی‌ها خوب جور درمی‌آید.
        der Kleiderschrank|کمد لباس|Den Kleiderschrank stellen wir [neben die] Tür.|کمد لباس را کنار در می‌گذاریم.|neben der|neben dem|Hier ist die Wand breit genug.|دیوار اینجا به‌اندازهٔ کافی پهن است.
        die Leiter|نردبان|Die Leiter steht [hinter der] Kommode.|نردبان پشت دراور است.|hinter die|hinter das|Hol sie bitte, ich will die Lampe wechseln.|لطفاً آن را بیاور، می‌خواهم لامپ را عوض کنم.
        die Kommode|دراور|Die Schlüssel liegen [auf der] Kommode.|کلیدها روی دراورند.|auf die|auf das|Nimm sie bitte mit, wenn du gehst.|لطفاً وقتی می‌روی آن‌ها را با خودت ببر.
        die Ecke|گوشه|Schieb den Sessel [in die] Ecke.|مبل تک‌نفره را به گوشه هل بده.|in der|in dem|So kommen wir besser zur Balkontür.|این‌طوری راحت‌تر به در بالکن می‌رسیم.
        der Abstellraum|انباری|Die Putzmittel stehen schon [im] Abstellraum.|مواد نظافت از قبل در انباری‌اند.|in den|in die|Ich brauche jetzt nur noch einen Eimer.|حالا فقط یک سطل لازم دارم.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14104L),
    StudyResource(StudyResourceType.Reading, 12102L),
    StudyResource(StudyResourceType.Listening, 13103L),
))
