package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun transitDisruption() = workshop(
    number = 106,
    title = "حمل‌ونقل و مسیر جایگزین",
    grammar = "بعد از weil فعل صرف‌شده به پایان بند می‌رود. deshalb می‌تواند جایگاه اول جملهٔ اصلی را بگیرد. فعل صرف‌شده در جایگاه دوم و فاعل بعد از آن می‌آید.",
    goal = "اعلان تأخیر را بخوان، مسیر جایگزین را پیدا کن و دلیل انتخاب را در یک پیام کوتاه بنویس.",
    content = """
        die Verspätung|تأخیر|Wir warten, weil der Zug Verspätung [hat].|منتظر می‌مانیم چون قطار تأخیر دارد.|haben|hast|Auf der Anzeige steht jetzt zehn Minuten.|الان روی تابلو ده دقیقه نوشته شده است.
        der Anschluss|سرویس بعدی مسیر|Wir verpassen den Anschluss. Deshalb [nehmen] wir später den Bus.|به سرویس بعدی نمی‌رسیم. برای همین بعدتر با اتوبوس می‌رویم.|wir nehmen|nehmt|Der Bus fährt direkt ins Zentrum.|اتوبوس مستقیم به مرکز شهر می‌رود.
        das Gleis|خط کنار سکو|Wir gehen zu Gleis vier, weil der Zug von dort [abfährt].|به خط چهار می‌رویم چون قطار از آنجا حرکت می‌کند.|fährt ab|abfahren|Die neue Nummer steht auf der Anzeige.|شمارهٔ تازه روی تابلوست.
        die Durchsage|اعلان بلندگو|Hör bitte zu, weil die Durchsage gleich [beginnt].|لطفاً گوش کن چون اعلان بلندگو به‌زودی شروع می‌شود.|beginnen|beginnst|Vielleicht erfahren wir, wo der Zug hält.|شاید بفهمیم قطار کجا می‌ایستد.
        der Ersatzbus|اتوبوس جایگزین|Die Bahn fährt nicht. Deshalb [wartet] Ada auf den Ersatzbus.|قطار حرکت نمی‌کند. برای همین آدا منتظر اتوبوس جایگزین می‌ماند.|Ada wartet|warten|Der Bus hält vor dem Bahnhof.|اتوبوس جلوی ایستگاه قطار می‌ایستد.
        die Haltestelle|ایستگاه اتوبوس یا تراموا|Wir gehen zur nächsten Haltestelle, weil der Bus dort noch [hält].|به ایستگاه بعد می‌رویم چون اتوبوس هنوز آنجا توقف می‌کند.|halten|hältst|Sie liegt hinter dem Rathaus.|آن ایستگاه پشت شهرداری است.
        die Umleitung|مسیر انحرافی|Der Bus fährt eine Umleitung. Deshalb [kommt] er heute nicht zum Marktplatz.|اتوبوس مسیر انحرافی می‌رود. برای همین امروز به میدان بازار نمی‌آید.|er kommt|kommen|Steigen wir dann am Rathaus aus?|پس نزدیک شهرداری پیاده شویم؟
        der Fahrplan|جدول حرکت|Ich sehe im Fahrplan nach, weil ich die Abfahrtszeit nicht [kenne].|جدول حرکت را بررسی می‌کنم چون ساعت حرکت را نمی‌دانم.|kennst|kennen|Die nächste Bahn fährt um halb elf.|قطار بعدی ده و نیم حرکت می‌کند.
        die Richtung|جهت حرکت|Die Linie zwei fährt in die falsche Richtung. Deshalb [steigen] wir hier aus.|خط دو در جهت اشتباه می‌رود. برای همین همین‌جا پیاده می‌شویم.|wir steigen|steigt|Gegenüber fährt die Bahn zurück.|آن طرف، قطار در مسیر برگشت حرکت می‌کند.
        die Strecke|مسیر یا خط بین دو محل|Wir müssen laufen, weil die Strecke für Busse gesperrt [ist].|باید پیاده برویم چون مسیر برای اتوبوس‌ها بسته است.|sind|sein|Zu Fuß sind es nur zehn Minuten.|پیاده فقط ده دقیقه راه است.
        die Abfahrt|زمان حرکت|Auf dem Ticket steht neun Uhr. Deshalb [sind] wir schon um halb neun da.|روی بلیت ساعت نه نوشته شده است. برای همین از هشت و نیم آنجا هستیم.|wir sind|seid|Vor der Abfahrt kaufen wir noch Wasser.|پیش از حرکت آب هم می‌خریم.
        die Ankunft|رسیدن یا زمان رسیدن|Ich rufe dich nach der Ankunft an, weil ich im Tunnel kein Netz [habe].|بعد از رسیدن به تو زنگ می‌زنم چون در تونل آنتن ندارم.|haben|hast|Warte bitte vor dem Haupteingang.|لطفاً جلوی ورودی اصلی منتظر بمان.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14110L),
    StudyResource(StudyResourceType.Reading, 12108L),
    StudyResource(StudyResourceType.Listening, 13108L),
))
