package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun registration() = workshop(
    number = 103,
    title = "اداره و ثبت‌نام",
    grammar = "در «jemandem etwas geben» گیرنده داتیو و چیز داده‌شده آکوزاتیو است. وقتی هر دو مفعول ضمیر بی‌تکیه‌اند، معمولاً آکوزاتیو پیش از داتیو می‌آید، مثل Ich gebe es Ihnen.",
    goal = "از متن یک اطلاعیه مدارک لازم را پیدا کن و هنگام مراجعه درخواست روشن بگو.",
    content = """
        das Anmeldeformular|فرم ثبت‌نام|Die Mitarbeiterin gibt [dem] Besucher das Anmeldeformular.|کارمند فرم ثبت‌نام را به مراجعه‌کننده می‌دهد.|den|des|Er füllt es am Tisch aus.|او فرم را پشت میز پر می‌کند.
        die Bescheinigung|گواهی|Brauchen Sie die Bescheinigung? Ich gebe [sie] Ihnen gleich.|گواهی را لازم دارید؟ همین حالا آن را به شما می‌دهم.|ihn|es|Soll ich hier darauf warten?|باید همین‌جا منتظرش بمانم؟
        der Ausweis|کارت شناسایی|Ich zeige [der] Mitarbeiterin meinen Ausweis.|کارت شناسایی‌ام را به کارمند نشان می‌دهم.|die|den|Sie prüft den Namen auf dem Formular.|او نام درج‌شده در فرم را بررسی می‌کند.
        die Meldeadresse|نشانی محل سکونت ثبت‌شده|Können Sie [mir] Ihre aktuelle Meldeadresse nennen?|می‌توانید نشانی ثبت‌شدهٔ فعلی خود را به من بگویید؟|mich|ich|Ich wohne jetzt in der Bachstraße.|حالا در خیابان باخ زندگی می‌کنم.
        die Kopie|رونوشت|Meine Nachbarin hat [mir] eine Kopie gemacht.|همسایه‌ام برایم یک کپی گرفت.|mich|meiner|Das Original habe ich in der Mappe.|اصل مدرک را در پوشه دارم.
        der Schalter|باجه|Die Frau am Schalter erklärt [uns] den nächsten Schritt.|خانم پشت باجه مرحلهٔ بعد را برایمان توضیح می‌دهد.|wir|unser|Zuerst sollen wir eine Nummer ziehen.|اول باید شماره بگیریم.
        die Wartemarke|شمارهٔ نوبت|Die Wartemarke liegt hier. Ich bringe [sie] dir.|برگهٔ نوبت اینجاست. برایت می‌آورمش.|es|ihn|Meine Nummer kommt gleich dran.|به‌زودی نوبت شماره‌ام می‌رسد.
        der Nachweis|مدرک اثبات|Der Vermieter schickt [mir] den Nachweis per E-Mail.|صاحب‌خانه مدرک را با ایمیل برایم می‌فرستد.|mich|mein|Dann kann ich ihn ausdrucken.|بعد می‌توانم آن را چاپ کنم.
        die Unterschrift|امضا|Die Angestellte zeigt [dem] Mann das Feld für seine Unterschrift.|کارمند جای امضا را به مرد نشان می‌دهد.|den|der|Er unterschreibt unten rechts.|او پایین سمت راست امضا می‌کند.
        die Rückseite|پشت برگه|Lesen Sie bitte auch [die] Rückseite des Formulars.|لطفاً پشت فرم را هم بخوانید.|der|dem|Dort stehen die Öffnungszeiten.|ساعت‌های کاری آنجا نوشته شده‌اند.
        die Bestätigung|تأییدیه|Wir schicken [Ihnen] die Bestätigung morgen zu.|فردا تأییدیه را برایتان می‌فرستیم.|Sie|Ihr|Bekomme ich sie per E-Mail?|آیا تأییدیه را با ایمیل دریافت می‌کنم؟
        die Unterlagen|مدارک|Die Unterlagen sind vollständig. Ich gebe [sie] Ihnen zurück.|مدارک کامل‌اند. آن‌ها را به شما برمی‌گردانم.|es|ihn|Danke, ich packe sie wieder ein.|ممنون، دوباره آن‌ها را جمع می‌کنم.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14107L),
    StudyResource(StudyResourceType.Reading, 12104L),
    StudyResource(StudyResourceType.Listening, 13105L),
))
