package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun jobSearch() = workshop(
    number = 202,
    title = "کاریابی",
    grammar = "جنس و شمار ضمیر موصولی از اسم قبل می‌آید. حالتش را نقش آن در بند موصولی تعیین می‌کند، مثل der Kollegen kennt و den ich kenne. پس از ein و kein، پایان صفت را با حالت، جنس و شمار هماهنگ کن.",
    goal = "آگهی را با تجربهٔ خودت تطبیق بده و برای دو نیاز آگهی یک نمونه بیاور.",
    content = """
        die Ausschreibung|آگهی استخدام|Das ist die Ausschreibung, [die] ich gestern gelesen habe.|این همان آگهی‌ای است که دیروز خواندم.|der|den|Darin steht, welche Unterlagen nötig sind.|در آن نوشته شده چه مدارکی لازم است.
        die Anforderung|پیش‌نیاز شغل|Ich erfülle die Anforderungen, [die] in der Anzeige stehen.|پیش‌نیازهایی را که در آگهی آمده برآورده می‌کنم.|den|das|Bei einer Anforderung muss ich nachfragen.|دربارهٔ یکی از آن‌ها باید سؤال کنم.
        die Teilzeitstelle|شغل پاره‌وقت|Ich suche eine Teilzeitstelle, [die] zu meinem Stundenplan passt.|دنبال شغل پاره‌وقتی هستم که با برنامهٔ کلاسم جور باشد.|der|dem|Diese Stelle hat flexible Arbeitszeiten.|ساعت کاری این شغل انعطاف‌پذیر است.
        der Lebenslauf|رزومه|Hier ist der Lebenslauf, [den] ich für die Bewerbung angepasst habe.|این رزومه‌ای است که برای درخواست شغل تنظیم کردم.|der|dem|Die jüngste Erfahrung steht ganz oben.|تازه‌ترین تجربه در بالای صفحه آمده است.
        das Anschreiben|نامهٔ درخواست کار|Das Anschreiben, [das] du gestern bearbeitet hast, gefällt mir.|از نامهٔ درخواستی که دیروز ویرایش کردی خوشم می‌آید.|der|den|Im letzten Absatz fehlt noch dein Eintrittstermin.|در بند آخر زمان شروع به کارت هنوز نیامده است.
        die Berufserfahrung|سابقهٔ کاری|Die Berufserfahrung, [die] ich in der Werkstatt gesammelt habe, hilft mir hier.|سابقه‌ای که در کارگاه به دست آوردم اینجا به کارم می‌آید.|der|dem|Erwähne ein konkretes Beispiel im Anschreiben.|در نامهٔ درخواستت یک مثال مشخص بزن.
        die Schichtarbeit|کار شیفتی|Die Firma bietet keine [flexiblen] Schichten an.|شرکت شیفت‌های منعطف ارائه نمی‌دهد.|flexibler|flexiblem|Dann passt die Stelle leider nicht zu meinem Kurs.|پس متأسفانه این شغل با زمان کلاس من جور نیست.
        der Arbeitsbeginn|زمان شروع کار|Der Arbeitsbeginn ist ein [wichtiger] Punkt im Gespräch.|زمان شروع کار یکی از نکات مهم گفت‌وگوست.|wichtiges|wichtigen|Ich kann erst ab Mitte August anfangen.|زودتر از اواسط اوت نمی‌توانم شروع کنم.
        die Bewerbungsfrist|مهلت ارسال درخواست|Ich notiere mir die Bewerbungsfrist, [die] am Montag endet.|مهلت ارسال درخواست را که دوشنبه تمام می‌شود یادداشت می‌کنم.|der|dem|Dann schicke ich alles schon am Sonntag ab.|پس همه‌چیز را یکشنبه می‌فرستم.
        das Arbeitszeugnis|گواهی سابقهٔ کار|Das Arbeitszeugnis, [das] mir fehlt, fordere ich heute an.|گواهی سابقهٔ کاری را که ندارم امروز درخواست می‌کنم.|den|deren|Ich habe die Personalabteilung schon informiert.|به بخش منابع انسانی از قبل خبر داده‌ام.
        die Rückmeldung|پاسخ یا بازخورد|Ich warte noch auf eine [schriftliche] Rückmeldung.|هنوز منتظر پاسخ کتبی هستم.|schriftlicher|schriftlichen|Die Firma wollte sich diese Woche melden.|شرکت گفته بود این هفته خبر می‌دهد.
        der Aufgabenbereich|حوزهٔ کاری|Das ist ein Aufgabenbereich, [der] mich besonders interessiert.|این حوزهٔ کاری به‌خصوص برایم جالب است.|den|dem|Er passt gut zu deiner Erfahrung im Service.|با تجربه‌ات در خدمات به مشتری خوب جور است.
    """,
    level = "B1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14204L),
    StudyResource(StudyResourceType.Reading, 12203L),
    StudyResource(StudyResourceType.Listening, 13203L),
))
