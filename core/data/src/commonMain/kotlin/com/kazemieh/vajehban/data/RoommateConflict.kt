package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun roommateConflict() = workshop(
    number = 204,
    title = "اختلاف با هم‌خانه",
    grammar = "با obwohl جملهٔ فرعی و فعل پایانی می‌سازیم. trotzdem می‌تواند ابتدای جملهٔ اصلی با فعل در جایگاه دوم بیاید. از würde برای پیشنهاد مؤدبانه استفاده کن.",
    goal = "دو پیشنهاد مشخص مطرح کن، به اعتراض هم‌خانه گوش بده و یک توافق آزمایشی بنویس.",
    content = """
        der Putzplan|برنامهٔ نظافت|Obwohl wir einen Putzplan [haben], bleiben Aufgaben offen.|با اینکه برنامهٔ نظافت داریم، بعضی کارها انجام نمی‌شوند.|haben wir|habt|Lass uns den Plan noch einmal gemeinsam anschauen.|بیا یک بار دیگر با هم برنامه را بررسی کنیم.
        der Kompromiss|توافق میانه|Du möchtest morgens putzen. Ich würde lieber abends [putzen].|تو می‌خواهی صبح نظافت کنی. من ترجیح می‌دهم شب نظافت کنم.|zu putzen|geputzt|Wie wäre es, wenn wir die Tage aufteilen?|چطور است روزها را بین خودمان تقسیم کنیم؟
        die Ruhezeit|ساعات سکوت|Wir haben eine Ruhezeit vereinbart. Trotzdem [war] gestern nach elf noch Musik zu hören.|بر سر ساعت سکوت توافق کرده‌ایم. بااین‌حال دیشب بعد از یازده هنوز صدای موسیقی می‌آمد.|gestern war|waren|Ich kann nach elf Kopfhörer benutzen.|می‌توانم بعد از یازده از هدفون استفاده کنم.
        das Missverständnis|سوءتفاهم|Obwohl wir dieselbe Nachricht gelesen [haben], haben wir sie verschieden verstanden.|با اینکه هر دو یک پیام را خواندیم، برداشت متفاوتی از آن داشتیم.|haben gelesen|hat|Wir sollten den Termin noch einmal aufschreiben.|بهتر است قرار را دوباره یادداشت کنیم.
        die Aufteilung|تقسیم کار|Ich [würde] die Aufgaben lieber nach Tagen aufteilen.|ترجیح می‌دهم کارها را بر اساس روز تقسیم کنم.|wird|würdest|Dann kann jeder besser planen.|آن‌وقت هرکس بهتر می‌تواند برنامه‌ریزی کند.
        das Geschirr|ظرف‌ها|Die Küche ist sauber. Trotzdem [steht] das Geschirr von gestern auf dem Tisch.|آشپزخانه تمیز است. بااین‌حال ظرف‌های دیروز روی میز مانده‌اند.|das Geschirr steht|stehen|Ich räume es heute vor dem Abendessen weg.|امروز پیش از شام جمعشان می‌کنم.
        die Abmachung|توافق|Obwohl die Abmachung klar [war], habe ich den falschen Tag im Kalender markiert.|با اینکه توافق روشن بود، روز اشتباه را در تقویم علامت زدم.|war klar|waren|Danke für die Erklärung. Dann ändern wir den Eintrag.|ممنون که توضیح دادی. پس یادداشت تقویم را عوض می‌کنیم.
        die Rücksicht|ملاحظه|Wir [würden] gern mehr Rücksicht auf deine Arbeitszeiten nehmen.|دوست داریم ساعت کاری‌ات را بیشتر رعایت کنیم.|würdet|würdest|Meine Schicht endet samstags erst um zehn.|شیفت من شنبه‌ها تازه ساعت ده تمام می‌شود.
        der Besuch|مهمان|Es ist Samstag. Trotzdem [möchte] ich vorher wissen, wann dein Besuch kommt.|شنبه است. بااین‌حال می‌خواهم از قبل بدانم مهمانت کی می‌رسد.|ich möchte|möchten|Ich sage dir morgen die genaue Uhrzeit.|فردا ساعت دقیق را به تو می‌گویم.
        die Beschwerde|اعتراض یا شکایت|Obwohl deine Beschwerde sachlich [ist], möchte ich erst beide Seiten hören.|با اینکه اعتراضت محترمانه و ناظر به موضوع است، می‌خواهم اول حرف هر دو طرف را بشنوم.|ist sachlich|sind|Das finde ich fair.|به‌نظرم منصفانه است.
        die Lösung|راه‌حل|Was [würdet] ihr als erste Lösung vorschlagen?|به‌عنوان راه‌حل اول چه پیشنهادی می‌دهید؟|würden|würdest|Wir könnten die neue Regel eine Woche ausprobieren.|می‌توانیم قانون تازه را یک هفته امتحان کنیم.
        die Probezeit|دورهٔ آزمایشی|Die Probezeit ist kurz. Trotzdem [wollen] wir am Ende darüber sprechen.|دورهٔ آزمایشی کوتاه است. بااین‌حال می‌خواهیم آخرش درباره‌اش گفت‌وگو کنیم.|wir wollen|will|Sonntag nach dem Frühstück habe ich Zeit.|یکشنبه بعد از صبحانه وقت دارم.
    """,
    level = "B1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14206L),
    StudyResource(StudyResourceType.Reading, 12206L),
    StudyResource(StudyResourceType.Listening, 13205L),
))
