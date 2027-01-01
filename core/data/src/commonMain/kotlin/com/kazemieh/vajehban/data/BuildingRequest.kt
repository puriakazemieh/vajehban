package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun buildingRequest() = workshop(
    number = 110,
    title = "همسایه و ساختمان",
    grammar = "seit زمان شروع وضعیتی را نشان می‌دهد که ادامه دارد. vor دربارهٔ رخداد پایان‌یافته در گذشته است. هر دو با داتیو می‌آیند. بعضی فعل‌ها حرف اضافهٔ ثابت دارند، مثل auf eine Antwort warten.",
    goal = "برای مدیر ساختمان یک پیام دربارهٔ مشکل بنویس. زمان شروع، محل و درخواستت را دقیق ذکر کن.",
    content = """
        die Hausverwaltung|مدیریت ساختمان|Wir haben [vor] zwei Tagen an die Hausverwaltung geschrieben.|دو روز پیش به مدیریت ساختمان نوشتیم.|seit|in|Bis jetzt haben wir keine Antwort bekommen.|تا حالا جوابی نگرفته‌ایم.
        das Treppenhaus|راه‌پلهٔ ساختمان|Das Licht im Treppenhaus ist [seit] einer Woche kaputt und geht immer noch nicht.|چراغ راه‌پله یک هفته است خراب است و هنوز روشن نمی‌شود.|vor|in|Können Sie jemanden zur Reparatur schicken?|می‌توانید کسی را برای تعمیر بفرستید؟
        die Klingel|زنگ در|Wir haben die neue Klingel [vor] drei Tagen eingebaut.|زنگ تازه را سه روز پیش نصب کردیم.|seit|in|Seitdem funktioniert sie wieder.|از آن موقع دوباره کار می‌کند.
        der Nachbar|همسایه|Ich spreche zuerst mit [meinem] Nachbarn.|اول با همسایه‌ام صحبت می‌کنم.|meinen|mein|Vielleicht hat er das gleiche Problem.|شاید او هم همین مشکل را دارد.
        das Fahrradschloss|قفل دوچرخه|Ich suche [seit] gestern nach meinem Fahrradschloss und finde es nicht.|از دیروز دنبال قفل دوچرخه‌ام می‌گردم و پیدایش نمی‌کنم.|vor|in|Hast du es im Keller gesehen?|آن را در زیرزمین دیده‌ای؟
        der Aushang|اطلاعیهٔ نصب‌شده|Der Aushang hängt [seit] Montag an der Haustür.|اطلاعیه از دوشنبه به در ورودی ساختمان نصب است.|vor|in|Dort steht, wann der Hof gesperrt ist.|آنجا نوشته حیاط چه زمانی بسته است.
        der Hinterhof|حیاط پشتی|Vor [unserem] Hinterhof steht jetzt ein Schild.|حالا جلوی حیاط پشتی‌مان یک تابلو هست.|unseren|unser|Auf dem Schild steht ein neuer Termin.|روی تابلو تاریخ تازه‌ای نوشته شده است.
        der Hausmeister|سرایدار ساختمان|Ich warte [auf] den Rückruf vom Hausmeister.|منتظر تماس سرایدار هستم.|an|über|Am Nachmittag sollte er wieder da sein.|قرار است بعدازظهر دوباره حاضر باشد.
        die Mülltonne|سطل بزرگ زباله|Die Mülltonne steht vor [unserer] Tür.|سطل زباله جلوی در خانهٔ ماست.|unsere|unseren|Bitte schiebt sie zurück in den Hof.|لطفاً آن را دوباره به حیاط ببرید.
        die Rückmeldung|پاسخ یا خبر بعدی|Danke [für] Ihre schnelle Rückmeldung.|از پاسخ سریع‌تان متشکرم.|auf|über|Am Donnerstag bin ich zwischen zwei und vier zu Hause.|پنج‌شنبه بین دو و چهار در خانه هستم.
        der Wasserhahn|شیر آب|Der Wasserhahn tropft [seit] letzter Nacht und ich höre es immer noch.|شیر آب از دیشب چکه می‌کند و هنوز صدایش را می‌شنوم.|vor|in|Wissen Sie, wer ihn reparieren kann?|می‌دانید چه کسی می‌تواند آن را تعمیر کند؟
        die Bitte|درخواست|Ich habe eine Bitte. Ich möchte um einen Termin für die Reparatur [bitten].|درخواستی دارم. می‌خواهم برای تعمیر وقت بگیرم.|warte|danke|Schreiben Sie bitte, wann jemand kommen kann.|لطفاً بنویسید چه زمانی کسی می‌تواند بیاید.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14114L),
    StudyResource(StudyResourceType.Reading, 12112L),
    StudyResource(StudyResourceType.Listening, 13112L),
))
