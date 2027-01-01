package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun jobInterview() = workshop(
    number = 203,
    title = "مصاحبهٔ شغلی",
    grammar = "برای بیان هدفِ همان فاعل از um … zu استفاده کن. برای بیان هدف با فاعل متفاوت از damit استفاده کن. در فعل جداشدنی، zu میان پیشوند و بن فعل می‌آید، مثل mitzubringen.",
    goal = "در یک دقیقه تجربه‌ات را با یک مثال بگو و توضیح بده برای چه هدفی این شغل را می‌خواهی.",
    content = """
        das Vorstellungsgespräch|مصاحبهٔ شغلی|Lina hat morgen ein Vorstellungsgespräch. Sie nimmt den Bus, [um] pünktlich anzukommen.|لینا فردا مصاحبهٔ کاری دارد. با اتوبوس می‌رود تا به‌موقع برسد.|ob|denn|Sie fährt lieber zehn Minuten früher los.|ترجیح می‌دهد ده دقیقه زودتر راه بیفتد.
        die Berufserfahrung|تجربهٔ کاری|Ich habe im Verkauf gearbeitet, [um Berufserfahrung zu sammeln].|در بخش فروش کار کرده‌ام تا تجربهٔ کاری به دست بیاورم.|weil Berufserfahrung sammeln|damit Berufserfahrung sammeln|Dort habe ich täglich mit Kunden gesprochen.|آنجا هر روز با مشتریان صحبت می‌کردم.
        das Beispiel|نمونه یا مثال|Sie nennt ein Beispiel, damit das Team ihre Erfahrung besser [versteht].|مثالی می‌زند تا تیم تجربه‌اش را بهتر بفهمد.|versteht besser|verstehen|Sie erzählt von einem schwierigen Auftrag.|دربارهٔ یک سفارش دشوار صحبت می‌کند.
        die Einarbeitung|آشنایی و آموزش آغاز کار|Er fragt nach der Einarbeitung, [um sich vorzubereiten].|دربارهٔ آموزش آغاز کار می‌پرسد تا خودش را آماده کند.|um sich vorbereiten|um sich zu vorbereiten|Am ersten Tag lernt er das Team kennen.|روز اول با تیم آشنا می‌شود.
        die Zuständigkeit|حوزهٔ مسئولیت|Die Leiterin erklärt die Zuständigkeiten, [damit] ich weiß, an wen ich mich wenden kann.|سرپرست مسئولیت‌ها را توضیح می‌دهد تا بدانم باید به چه کسی مراجعه کنم.|um|denn|Bei technischen Fragen frage ich also Herrn Beck.|پس سؤال‌های فنی را از آقای بک می‌پرسم.
        die Arbeitsprobe|نمونهٔ کار|Die Firma bittet mich, eine Arbeitsprobe [mitzubringen].|شرکت از من می‌خواهد نمونه‌ای از کارم همراه بیاورم.|zu mitbringen|mitbringen zu|Ich zeige ein kurzes Projekt aus meinem letzten Kurs.|یک پروژهٔ کوتاه از دورهٔ قبلی‌ام نشان می‌دهم.
        das Ziel|هدف|Ich möchte lernen, mit anderen Abteilungen [zusammenzuarbeiten].|می‌خواهم همکاری با بخش‌های دیگر را یاد بگیرم.|zu zusammenarbeiten|zusammenarbeiten zu|In meinem letzten Job habe ich meistens allein gearbeitet.|در کار قبلی‌ام اغلب تنها کار می‌کردم.
        die Rückfrage|سؤال برای روشن‌شدن موضوع|Ich habe eine Rückfrage gestellt, [um die Aufgabe besser zu verstehen].|سؤال دیگری پرسیدم تا وظیفه را بهتر بفهمم.|um die Aufgabe zu besser verstehen|damit die Aufgabe besser verstehen|Danach konnte ich sofort anfangen.|بعد از آن توانستم بلافاصله شروع کنم.
        die Stärke|نقطهٔ قوت|Sie versucht, ihre Stärke an einem Beispiel [zu zeigen].|تلاش می‌کند نقطهٔ قوتش را با یک مثال نشان دهد.|zeigen zu|gezeigt zu|Sie erzählt, wie sie einen neuen Kollegen unterstützt hat.|می‌گوید چطور به یک همکار تازه کمک کرده است.
        die Schicht|نوبت کاری|Wir besprechen die Schichten gemeinsam, damit alle ihre Termine [planen können].|دربارهٔ شیفت‌ها با هم صحبت می‌کنیم تا همه بتوانند قرارهایشان را برنامه‌ریزی کنند.|können planen|kann planen|Für Änderungen gibt es eine gemeinsame Liste.|برای تغییرها یک فهرست مشترک داریم.
        das Fachgespräch|گفت‌وگوی تخصصی|Vor dem Fachgespräch nimmt sich Ben Zeit, die wichtigsten Wörter [aufzuschreiben].|بن پیش از گفت‌وگوی تخصصی وقت می‌گذارد تا واژه‌های مهم را یادداشت کند.|zu aufschreiben|aufschreiben zu|Er übt auch eine kurze Vorstellung.|یک معرفی کوتاه را هم تمرین می‌کند.
        die Rückmeldung|پاسخ یا خبر بعدی|Die Mitarbeiterin nennt einen Termin, damit ich weiß, wann ich mit einer Rückmeldung [rechnen kann].|کارمند زمانی تعیین می‌کند تا بدانم کی باید منتظر پاسخ باشم.|kann rechnen|rechnen kannst|Ich höre bis Ende nächster Woche von ihr.|تا پایان هفتهٔ آینده از او خبر می‌گیرم.
    """,
    level = "B1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14205L),
    StudyResource(StudyResourceType.Reading, 12205L),
    StudyResource(StudyResourceType.Listening, 13204L),
))
