package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun sharedMeal() = workshop(
    number = 107,
    title = "غذا و مهمانی",
    grammar = "برای دستور خطاب به چند آشنا از صورت ihr بدون ضمیر استفاده کن. zuerst مرحلهٔ اول و danach مرحلهٔ بعدی را مشخص می‌کند. اندازه‌ها را با عدد و واحد، مثل ein Liter Wasser، بیان کن.",
    goal = "با دوستانت مقدار مواد و ترتیب آماده‌کردن سالاد را مرور کن و مراحل را بازگو کن.",
    content = """
        die Einkaufsliste|فهرست خرید|[Schreibt] zuerst die Einkaufsliste.|اول فهرست خرید را بنویسید.|Schreib|Schreiben|Dann wissen wir, was fehlt.|بعد می‌دانیم چه چیزی کم است.
        die Zutat|مادهٔ مورد نیاز غذا|[Legt] alle Zutaten auf den Tisch.|همهٔ مواد را روی میز بگذارید.|Leg|Legen|Wir brauchen noch das Öl.|هنوز روغن لازم داریم.
        die Schüssel|کاسه|[Nehmt] eine große Schüssel für den Salat.|یک کاسهٔ بزرگ برای سالاد بردارید.|Nimm|Nehmen|Die große steht neben dem Herd.|کاسهٔ بزرگ کنار اجاق است.
        das Schneidebrett|تختهٔ برش|[Holt] zwei Schneidebretter aus dem Schrank.|دو تختهٔ برش از کمد بیاورید.|Hol|Holen|Dann können wir gleichzeitig arbeiten.|این‌طوری می‌توانیم هم‌زمان کار کنیم.
        die Gurke|خیار|[Schneidet] die Gurke zuerst in kleine Stücke.|اول خیار را به تکه‌های کوچک ببرید.|Schneide|Schneiden|Danach schneiden wir die Tomaten.|بعد گوجه‌ها را می‌بریم.
        die Prise|مقدار سرانگشتی|[Gebt] eine Prise Salz in die Schüssel.|یک سرانگشت نمک در کاسه بریزید.|Gib|Geben|Das reicht für diese Menge.|برای این مقدار کافی است.
        der Esslöffel|قاشق غذاخوری|[Messt] zwei Esslöffel Öl ab.|دو قاشق غذاخوری روغن اندازه بگیرید.|Miss|Messen|Das Öl steht schon auf dem Tisch.|روغن از قبل روی میز است.
        der Zitronensaft|آب‌لیمو|[Mischt] den Zitronensaft mit dem Öl.|آب‌لیمو را با روغن مخلوط کنید.|Misch|Mischen|Danach kommt die Mischung über den Salat.|بعد مخلوط را روی سالاد می‌ریزیم.
        der Krug|پارچ|[Füllt] einen Liter Wasser in den Krug.|یک لیتر آب در پارچ بریزید.|Füll|Füllen|Die Gäste kommen in zehn Minuten.|مهمان‌ها ده دقیقهٔ دیگر می‌رسند.
        das Besteck|قاشق و چنگال و کارد|[Bringt] das Besteck auf den Balkon.|قاشق و چنگال و کارد را به بالکن ببرید.|Bring|Bringen|Dort ist Platz für alle.|آنجا برای همه جا هست.
        die Portion|یک وعده یا سهم غذا|[Teilt] den Salat in sechs Portionen.|سالاد را به شش سهم تقسیم کنید.|Teil|Teilen|Ein kleiner Rest bleibt in der Schüssel.|مقدار کمی در کاسه باقی می‌ماند.
        die Serviette|دستمال سفره|[Vergesst] die Servietten nicht.|دستمال‌های سفره را فراموش نکنید.|Vergiss|Vergessen|Sie liegen neben den Tellern.|کنار بشقاب‌ها هستند.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14111L),
    StudyResource(StudyResourceType.Reading, 12109L),
    StudyResource(StudyResourceType.Listening, 13109L),
))
