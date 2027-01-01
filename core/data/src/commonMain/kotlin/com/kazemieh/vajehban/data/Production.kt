package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun production() = workshop(
    number = 302,
    title = "فرایند تولید",
    grammar = "werden + Partizip II روند را نشان می‌دهد و sein + Partizip II وضع حاصل را. مجهول فرایندی با فعل وجهی این‌طور می‌آید: Das Gerät muss geprüft werden. در توضیح فرایند، زمان و معیار کنترل را جدا مشخص کن.",
    goal = "فرایند بسته‌بندی یک محصول فرضی را از دریافت قطعه تا کنترل نهایی شرح بده.",
    content = """
        die Eingangskontrolle|بازرسی قطعهٔ ورودی|Die angelieferten Teile [werden] zuerst gewogen.|قطعات تحویل‌شده ابتدا وزن می‌شوند.|wird|werdet|Beschädigte Teile dürfen nicht weiterverarbeitet werden.|قطعات آسیب‌دیده نباید وارد مراحل بعدی شوند.
        die Baugruppe|مجموعهٔ مونتاژی|Die Baugruppe ist fertig [montiert], kann aber noch nicht freigegeben werden.|مجموعه مونتاژ شده ولی هنوز نمی‌توان آن را تأیید کرد.|montierende|montieren|Die Prüfdaten fehlen noch.|داده‌های آزمون هنوز در دست نیستند.
        die Prüfvorrichtung|تجهیزات آزمون|Vor jeder Serie muss die Prüfvorrichtung neu eingestellt [werden].|قبل از هر سری، تجهیزات آزمون باید دوباره تنظیم شود.|wird|geworden|Der Sollwert steht auf dem Datenblatt.|مقدار هدف روی برگهٔ مشخصات آمده است.
        die Abweichung|انحراف از مقدار مجاز|Wird eine Abweichung [festgestellt], bleibt das Bauteil getrennt.|اگر انحرافی تشخیص داده شود، قطعه را جدا نگه می‌دارند.|feststellen|feststellte|Der Messwert wird im Protokoll festgehalten.|مقدار اندازه‌گیری‌شده در گزارش ثبت می‌شود.
        die Nacharbeit|اصلاح قطعه پس از تولید|Die Nacharbeit darf nur von geschultem Personal vorgenommen [werden].|اصلاح قطعه را فقط کارکنان آموزش‌دیده مجازند انجام دهند.|worden|wird|Danach wird das Teil erneut geprüft.|پس از آن قطعه دوباره آزموده می‌شود.
        die Kennzeichnung|علامت شناسایی|Die geprüften Teile sind bereits eindeutig [gekennzeichnet].|قطعات آزموده‌شده پیش‌تر به‌روشنی علامت‌گذاری شده‌اند.|kennzeichnen|gekennzeichnete|Die Nummern sind auch im Register erfasst.|شماره‌ها در دفتر ثبت هم ثبت شده‌اند.
        der Ausschuss|قطعات مردود تولید|Unbrauchbare Teile [werden] als Ausschuss erfasst.|قطعات غیرقابل استفاده به‌عنوان قطعات مردود ثبت می‌شوند.|werdet|wird|Die Menge wird getrennt ausgewiesen.|مقدار آن جداگانه گزارش می‌شود.
        das Prüfprotokoll|گزارش آزمون|Das Prüfprotokoll muss bis zum Schichtende unterschrieben [werden].|گزارش آزمون باید تا پایان شیفت امضا شود.|wurde|gewesen|Die Schichtleitung übernimmt die Freigabe.|سرپرست شیفت تأیید نهایی را انجام می‌دهد.
        die Schutzfolie|روکش محافظ|Nach der Prüfung wird die Oberfläche mit einer Schutzfolie [abgedeckt].|پس از آزمون، سطح با روکش محافظ پوشانده می‌شود.|abdecken|abgedeckte|So wird die Oberfläche beim Transport geschützt.|به این ترتیب سطح هنگام حمل محافظت می‌شود.
        der Lieferschaden|آسیب حین تحویل|Die beschädigte Verpackung ist bereits [fotografiert].|از بسته‌بندی آسیب‌دیده پیش‌تر عکس گرفته شده است.|fotografieren|fotografierte|Die Fotos werden der Meldung beigefügt.|عکس‌ها به گزارش پیوست می‌شوند.
        die Rückverfolgung|ردیابی منشأ|Für die Rückverfolgung muss jede Seriennummer erfasst [werden].|برای ردیابی منشأ، شمارهٔ سریال تک‌تک قطعات باید ثبت شود.|wird|geworden|So lässt sich die betroffene Serie bestimmen.|به این ترتیب می‌توان سری ساخت مربوط را شناسایی کرد.
        die Endfreigabe|تأیید نهایی|Die Endfreigabe wird erst [erteilt], wenn alle Prüfdaten vorliegen.|تأیید نهایی تنها وقتی صادر می‌شود که همهٔ داده‌های آزمون در دست باشد.|erteilen|erteilte|Vorher bleibt die Palette im Prüfbereich.|پیش از آن پالت در بخش آزمون می‌ماند.
    """,
    level = "B2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14304L),
    StudyResource(StudyResourceType.Reading, 12303L),
    StudyResource(StudyResourceType.Listening, 13303L),
))
