package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun missedClass() = workshop(
    number = 108,
    title = "آموزشگاه و کلاس جبرانی",
    grammar = "در بند با dass یا wenn، فعل صرف‌شده در پایان می‌آید. Präteritum فعل‌های مدال مانند konnte و musste در گفتار هم رایج است.",
    goal = "دلیل غیبت را کوتاه توضیح بده، تکلیف را بپرس و زمان کلاس جبرانی را تأیید کن.",
    content = """
        die Abwesenheit|غیبت|Ich melde meine Abwesenheit, weil ich heute nicht kommen [kann].|غیبتم را خبر می‌دهم چون امروز نمی‌توانم بیایم.|können|kannst|Ich schreibe der Lehrerin eine kurze Nachricht.|برای معلم یک پیام کوتاه می‌نویسم.
        die Kursleitung|مسئول دوره|Die Kursleitung sagt, dass der Raum heute geschlossen [ist].|مسئول دوره می‌گوید اتاق امروز بسته است.|sind|sein|Wir treffen uns stattdessen online.|به‌جایش آنلاین همدیگر را می‌بینیم.
        die Ersatzstunde|جلسهٔ جبرانی|Wenn die Ersatzstunde später [beginnt], kann ich daran teilnehmen.|اگر جلسهٔ جبرانی دیرتر شروع شود، می‌توانم در آن شرکت کنم.|beginnen|beginnst|Frag bitte nach der genauen Uhrzeit.|لطفاً ساعت دقیق را بپرس.
        die Aufgabe|تکلیف یا تمرین|Ich habe gehört, dass wir die Aufgabe bis Freitag abgeben [müssen].|شنیده‌ام که باید تکلیف را تا جمعه تحویل بدهیم.|muss|müsst|Dann fange ich heute Abend damit an.|پس امشب شروعش می‌کنم.
        das Arbeitsblatt|کاربرگ|Gestern [konnte] ich das Arbeitsblatt nicht öffnen.|دیروز نتوانستم کاربرگ را باز کنم.|konnte ich|konnten|Kannst du mir die Datei noch einmal schicken?|می‌توانی فایل را یک بار دیگر برایم بفرستی؟
        der Unterricht|کلاس یا تدریس|Der Unterricht [musste] gestern früher enden.|کلاس دیروز ناچار زودتر تمام شد.|mussten|musstet|Wir besprechen den Rest am Donnerstag.|باقی را پنج‌شنبه بررسی می‌کنیم.
        die Nachricht|پیام|Ich habe deine Nachricht gelesen und weiß, dass du morgen [fehlst].|پیامت را خوانده‌ام و می‌دانم فردا غیبت داری.|fehlt|fehlen|Ich schicke dir später meine Notizen.|بعداً یادداشت‌هایم را برایت می‌فرستم.
        der Nachholtermin|وقت جبرانی|Wenn der Nachholtermin feststeht, [schreiben] wir ihn in den Kalender.|وقتی وقت جبرانی قطعی شد، آن را در تقویم می‌نویسیم.|wir schreiben|schreibt|Sag mir bitte Bescheid, sobald du mehr weißt.|لطفاً به محض اینکه خبر بیشتری داشتی به من بگو.
        der Kursraum|کلاس یا اتاق دوره|Ich musste warten, weil ich den Kursraum nicht finden [konnte].|مجبور شدم منتظر بمانم چون نمی‌توانستم اتاق کلاس را پیدا کنم.|konnte finden|konnten|Beim nächsten Mal schaue ich vorher auf den Plan.|دفعهٔ بعد از قبل نقشه را نگاه می‌کنم.
        die Frist|مهلت|Die Lehrerin schreibt, dass die Frist am Montag [endet].|معلم نوشته مهلت دوشنبه تمام می‌شود.|enden|endest|Am Montagmorgen ist noch Zeit.|دوشنبه صبح هنوز فرصت هست.
        die Abgabe|تحویل تکلیف|Ich [musste] die Abgabe gestern vorziehen.|دیروز مجبور شدم تحویل را جلو بیندازم.|mussten|musstet|Heute habe ich keinen Zugang zum Computer.|امروز به کامپیوتر دسترسی ندارم.
        der Stundenplan|برنامهٔ کلاس‌ها|Wenn du den Stundenplan [bekommst], schick mir bitte ein Foto.|اگر برنامهٔ کلاس‌ها را گرفتی، لطفاً عکسی برایم بفرست.|bekommt|bekommen|Ich hänge ihn dann an die Wand.|بعد آن را به دیوار می‌زنم.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14112L),
    StudyResource(StudyResourceType.Reading, 12110L),
    StudyResource(StudyResourceType.Listening, 13110L),
))
