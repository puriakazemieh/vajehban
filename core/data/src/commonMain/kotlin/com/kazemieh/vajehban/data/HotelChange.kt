package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun hotelChange() = workshop(
    number = 109,
    title = "هتل و تغییر رزرو",
    grammar = "برای درخواست مؤدبانه از könnte استفاده کن. صفت بعد از حرف تعریف در حالت‌های گوناگون پسوند می‌گیرد، مثل ein ruhiges Zimmer و mit einem kleinen Balkon. پس از am، عدد ترتیبی تاریخ با en می‌آید.",
    goal = "برای تغییر اتاق یا تاریخ، درخواست مؤدبانه بنویس و مبلغ و جزئیات تازه را تأیید کن.",
    content = """
        die Buchung|رزرو|[Könnte] ich die Buchung um einen Tag verschieben?|می‌توانم رزرو را یک روز جابه‌جا کنم؟|Könntet|Könntest|Ich komme erst am Freitag an.|تازه جمعه می‌رسم.
        das Doppelzimmer|اتاق دونفره|Wir möchten ein [ruhiges] Doppelzimmer.|یک اتاق دونفرهٔ آرام می‌خواهیم.|ruhige|ruhiger|Ein Zimmer zum Hof wäre gut.|اتاق رو به حیاط مناسب است.
        das Frühstück|صبحانه|[Könnten] Sie das Frühstück zur Buchung hinzufügen?|ممکن است صبحانه را به رزرو اضافه کنید؟|Könntest|Könntet|Bitte nennen Sie mir den neuen Preis.|لطفاً مبلغ تازه را به من بگویید.
        die Rezeption|پذیرش هتل|Ich komme am [dritten] April zur Rezeption.|سوم آوریل به پذیرش می‌آیم.|dritte|drittes|Ist die Rezeption abends noch offen?|پذیرش عصر هنوز باز است؟
        der Balkon|بالکن|Haben Sie ein Zimmer mit einem [kleinen] Balkon?|اتاقی با یک بالکن کوچک دارید؟|kleiner|kleines|Dann könnten wir draußen frühstücken.|آن‌وقت می‌توانیم بیرون صبحانه بخوریم.
        die Zimmerkarte|کارت ورود اتاق|[Könnte] ich eine zweite Zimmerkarte bekommen?|می‌توانم یک کارت دیگر برای اتاق بگیرم؟|Könntest|Könntet|Wir kommen zu verschiedenen Zeiten zurück.|ما در ساعت‌های متفاوت برمی‌گردیم.
        die Änderung|تغییر|Ist die Änderung für den [zwölften] Mai bestätigt?|تغییر برای دوازدهم مه تأیید شده است؟|zwölfte|zwölftes|Bitte schicken Sie mir eine E-Mail.|لطفاً برایم ایمیل بفرستید.
        die Stornierung|لغو رزرو|Eine [kostenlose] Stornierung ist bis Montag möglich.|لغو رایگان تا دوشنبه امکان‌پذیر است.|kostenloses|kostenloser|Wie hoch ist die Gebühr ab Dienstag?|از سه‌شنبه هزینهٔ لغو چقدر است؟
        das Gepäck|بار سفر|[Könnten] wir unser Gepäck bis zum Abend hier lassen?|می‌شود بارمان را تا عصر اینجا بگذاریم؟|Könntest|Könntet|Unser Zug fährt erst um acht.|قطارمان تازه ساعت هشت حرکت می‌کند.
        die Buchungsnummer|شمارهٔ رزرو|[Könnten] Sie die Buchungsnummer wiederholen?|ممکن است شمارهٔ رزرو را تکرار کنید؟|Könnte|Könntest|Ich möchte sie richtig notieren.|می‌خواهم آن را درست یادداشت کنم.
        der Aufpreis|هزینهٔ اضافی|Für ein Zimmer mit [größerem] Bad gibt es einen Aufpreis.|اتاق با حمام بزرگ‌تر هزینهٔ اضافی دارد.|größeres|größerer|Könnten Sie mir sagen, wie viel das kostet?|ممکن است بگویید چقدر هزینه دارد؟
        der Aufenthalt|مدت اقامت|Unser Aufenthalt endet am [siebten] August.|اقامت ما هفتم اوت تمام می‌شود.|siebte|siebtes|Wir brauchen für diese Nacht kein weiteres Zimmer.|برای آن شب اتاق دیگری لازم نداریم.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14113L),
    StudyResource(StudyResourceType.Reading, 12111L),
    StudyResource(StudyResourceType.Listening, 13111L),
))
