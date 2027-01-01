package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun teamMeeting() = workshop(
    number = 301,
    title = "جلسهٔ کاری",
    grammar = "برای تأکید می‌توان موضوع، زمان یا مفعول را به جایگاه اول جمله برد. فعل صرف‌شده همچنان جایگاه دوم را می‌گیرد. در فعل جداشدنی بخش جداشده در پایان می‌آید.",
    goal = "سه تصمیم جلسه را همراه با مسئول اجرا و مهلت هر مورد در صورت‌جلسه بنویس.",
    content = """
        die Tagesordnung|دستور جلسه|Zuerst [prüfen] wir die Tagesordnung und ergänzen offene Punkte.|ابتدا دستور جلسه را بررسی و موارد باز را اضافه می‌کنیم.|wir prüfen|prüft|Der Vorschlag zur Schulung steht bereits auf der Liste.|پیشنهاد مربوط به آموزش از قبل در فهرست است.
        die Unterlage|مدرک یا سند جلسه|Alle Unterlagen [liegen] seit gestern im gemeinsamen Ordner.|همهٔ اسناد از دیروز در پوشهٔ مشترک‌اند.|liegt|liegen sie|Bitte lest insbesondere den Abschnitt über die Kosten.|لطفاً به‌ویژه بخش هزینه‌ها را بخوانید.
        der Einwand|اعتراض یا ایراد|Zu diesem Vorschlag [hat] die Verwaltung einen Einwand erhoben.|اداره به این پیشنهاد ایراد گرفته است.|haben|die Verwaltung hat|Ihr fehlt eine Schätzung des Personalaufwands.|برآوردی از میزان کار کارکنان در اختیارش نیست.
        der Beschluss|مصوبه|Den Beschluss [halten] wir mit Datum im Protokoll fest.|مصوبه را همراه تاریخ در صورت‌جلسه ثبت می‌کنیم.|wir halten|hält|Die zuständige Person wird ebenfalls genannt.|نام مسئول هم ذکر می‌شود.
        die Abstimmung|رأی‌گیری|Über den zweiten Punkt [stimmen] wir erst nach der Diskussion ab.|دربارهٔ مورد دوم پس از بحث رأی می‌دهیم.|wir stimmen|stimmt|Anschließend teilen wir das Ergebnis dem ganzen Team mit.|سپس نتیجه را به همهٔ اعضای گروه اطلاع می‌دهیم.
        die Zuständigkeit|حوزهٔ مسئولیت|Für die Umsetzung [liegt] die Zuständigkeit bei der Projektleitung.|مسئولیت اجرا با مدیریت پروژه است.|liegen|die Zuständigkeit liegt|Rückfragen zum Zeitplan gehen direkt an diese Stelle.|پرسش‌های مربوط به زمان‌بندی مستقیماً به همان بخش ارجاع می‌شوند.
        die Frist|مهلت|Bis Freitag [müssen] wir die Frist mit dem Auftraggeber klären.|تا جمعه باید مهلت را با سفارش‌دهنده روشن کنیم.|wir müssen|muss|Erst dann lässt sich der Plan verbindlich festlegen.|تنها در آن صورت می‌توان برنامه را قطعی کرد.
        der Gegenentwurf|طرح جایگزین|Einen Gegenentwurf [hat] das Team bereits vorbereitet.|گروه طرح جایگزینی را از قبل آماده کرده است.|haben|das Team hat|Er sieht zwei kürzere Sitzungen statt einer langen vor.|در آن دو جلسهٔ کوتاه به جای یک جلسهٔ طولانی پیش‌بینی شده است.
        die Vertagung|موکول کردن به جلسهٔ بعد|Wegen fehlender Zahlen [beantragt] die Vorsitzende eine Vertagung.|رئیس به دلیل کمبود ارقام درخواست موکول کردن بحث را مطرح می‌کند.|beantragen|die Vorsitzende beantragt|Der Punkt soll am Dienstag erneut besprochen werden.|قرار است مورد دوباره سه‌شنبه بررسی شود.
        das Protokoll|صورت‌جلسه|Nach der Sitzung [verschickt] die Assistentin das Protokoll.|پس از جلسه دستیار صورت‌جلسه را ارسال می‌کند.|verschicken|die Assistentin verschickt|Änderungswünsche können bis morgen eingereicht werden.|درخواست تغییر را می‌توان تا فردا فرستاد.
        die Rückmeldung|بازخورد|Eine schriftliche Rückmeldung [erwarten] wir von allen Beteiligten.|از همهٔ افراد درگیر بازخورد کتبی انتظار داریم.|erwartet|wir erwarten|Kurze Hinweise genügen, wenn sie konkret sind.|اگر نکته‌ها مشخص باشند، توضیح کوتاه کافی‌ است.
        der Handlungsspielraum|دامنهٔ اختیار|Bei der Terminwahl [bleibt] dem Team ein gewisser Handlungsspielraum.|در انتخاب زمان، دست گروه تا حدی باز است.|bleiben|dem Team bleibt|Die vereinbarte Frist darf jedoch nicht überschritten werden.|البته مهلت توافق‌شده نباید رد شود.
    """,
    level = "B2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14301L),
    StudyResource(StudyResourceType.Reading, 12301L),
    StudyResource(StudyResourceType.Listening, 13301L),
))
