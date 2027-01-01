package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun policyBrief() = workshop(
    number = 402,
    title = "سیاست‌گذاری",
    grammar = "در یادداشت رسمی، فعل سبک و اسم با هم معنا می‌سازند، مثل Maßnahmen ergreifen. برای روشن شدن نقش‌ها فعل دقیق‌تر و فاعل صریح انتخاب کن. زنجیرهٔ Genitiv و وابستهٔ وصفیِ طولانی را می‌توان به دو جمله تقسیم کرد.",
    goal = "یک یادداشت سیاستی را با حفظ گوینده، قطعیت و شرط، برای مخاطب عمومی ساده کن.",
    content = """
        die Maßnahme|اقدام اجرایی|Die Stadt will Maßnahmen [ergreifen], um den Zugang zu verbessern.|شهرداری می‌خواهد برای بهبود دسترسی اقدام کند.|erbringen|vorlegen|Zuerst soll sie prüfen, welche Wege besonders steil sind.|اول باید بررسی کند کدام مسیرها به‌ویژه پرشیب‌اند.
        die Prüfung|بررسی|Zur Prüfung [des] überarbeiteten Vorschlags fehlen noch die Anlagen.|پیوست‌های لازم برای بررسی پیشنهاد اصلاح‌شده هنوز در دست نیستند.|dem|den|Die Projektgruppe reicht sie am Montag nach.|گروه پروژه دوشنبه آن‌ها را ارائه می‌کند.
        die Auflage|شرط الزام‌آور|Die Genehmigung wurde unter der Auflage [erteilt], den Zugang offen zu halten.|مجوز با این شرط صادر شد که مسیر دسترسی باز بماند.|getroffen|vorgenommen|Ohne diese Bedingung hätte der Rat nicht zugestimmt.|شورا بدون این شرط موافقت نمی‌کرد.
        die Gefährdung|به خطر افتادن|Eine Gefährdung der Versorgung muss bei der Planung in Betracht [gezogen] werden.|احتمال به خطر افتادن تأمین باید در برنامه‌ریزی در نظر گرفته شود.|gestellt|genommen|Der Bericht nennt einen Plan für den Fall einer Unterbrechung.|گزارش برای حالت ایجاد وقفه برنامه‌ای دارد.
        die Zuständigkeit|مسئولیت اجرایی|Die Frage der Zuständigkeit [des] Trägers wurde im Protokoll geklärt.|موضوع مسئولیت نهاد متولی در صورت‌جلسه روشن شد.|dem|den|Im öffentlichen Schreiben genügt der Name der zuständigen Stelle.|در نامهٔ عمومی ذکر نام بخش مسئول کافی است.
        der Schwellenwert|مقدار آستانه|Der in der Richtlinie [festgelegte] Schwellenwert gilt nur für Neuanträge.|آستانهٔ تعیین‌شده در دستورالعمل فقط برای درخواست‌های تازه معتبر است.|festgelegten|festgelegtes|Für laufende Verfahren ändert sich zunächst nichts.|ابتدا برای پرونده‌های در جریان تغییری ایجاد نمی‌شود.
        die Vorabinformation|اطلاع‌رسانی پیشاپیش|Eine frühzeitige Mitteilung kann einen Beitrag zur Akzeptanz [leisten].|اطلاع‌رسانی زودهنگام می‌تواند به پذیرش کمک کند.|ziehen|stellen|Dafür muss die Mitteilung auch erklären, wer betroffen ist.|برای این کار اطلاعیه باید مشخص کند تصمیم بر چه کسانی اثر می‌گذارد.
        der Ermessensspielraum|دامنهٔ اختیار در تصمیم|Die Behörde macht von ihrem Ermessensspielraum nur begrenzt [Gebrauch].|اداره فقط به‌طور محدود از اختیار تصمیم‌گیری‌اش استفاده می‌کند.|Geltung|Verfügung|Sie prüft Ausnahmen nach einem dokumentierten Verfahren.|موارد استثنا را طبق روشی ثبت‌شده بررسی می‌کند.
        die Übergangsfrist|مهلت گذار|Die Länge der für bestehende Anträge [vorgesehenen] Übergangsfrist wird noch beraten.|طول مهلت گذارِ درنظرگرفته‌شده برای درخواست‌های موجود هنوز در دست بررسی است.|vorgesehene|vorgesehenem|Nenne in der Kurzfassung daher keine feste Zahl.|پس در خلاصه عدد ثابتی ذکر نکن.
        die Stellungnahme|نظر کتبی یا رسمی|Die Initiative nimmt zum Entwurf noch in dieser Woche [Stellung].|گروه شهروندان همین هفته دربارهٔ پیش‌نویس نظر می‌دهد.|Kenntnis|Rücksicht|Erst danach wird der geänderte Text vorgestellt.|بعد از آن متن اصلاح‌شده ارائه می‌شود.
        die Umsetzung|اجرای تصمیم|Bei der Umsetzung [des] neuen Verfahrens sollen die Fristen gleich bleiben.|در اجرای روش تازه، مهلت‌ها باید ثابت بمانند.|dem|den|Vorerst ändert sich nur der Weg der Anmeldung.|در حال حاضر فقط مسیر ثبت‌نام تغییر می‌کند.
        der Entlastungseffekt|اثر کاهش فشار|Der erwartete Effekt darf ohne Messung nicht als gesichert [dargestellt] werden.|اثر مورد انتظار را بدون اندازه‌گیری نباید قطعی جلوه داد.|darstellen|darstellte|Im öffentlichen Text ist deshalb von einem Ziel die Rede.|به همین دلیل متن عمومی از یک هدف صحبت می‌کند.
    """,
    level = "C1",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14402L),
    StudyResource(StudyResourceType.Reading, 12402L),
    StudyResource(StudyResourceType.Listening, 13403L),
))
