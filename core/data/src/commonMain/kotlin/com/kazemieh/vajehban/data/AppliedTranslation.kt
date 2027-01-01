package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun appliedTranslation() = workshop(
    number = 502,
    title = "ترجمهٔ کاربردی",
    grammar = "ترجمهٔ اصطلاح را با هدف، مخاطب و لحن متن بسنج. اگر تصویر یا ارجاع فرهنگی در زبان مقصد کار نمی‌کند، معادلِ همان کارکرد را انتخاب کن. جبران در بخش دیگر متن فقط وقتی مناسب است که میزان قطعیت، رابطهٔ گویندگان و جهت استدلال محفوظ بماند.",
    goal = "سه انتخاب ترجمه از یک یادداشت فرضی را با توجه به مخاطب و بافت توضیح بده.",
    content = """
        die Zuspitzung|صریح‌تر و تندتر کردن بیان|Der Kommentar bringt die Kritik auf den [Punkt], ohne die Person anzugreifen.|نظر، انتقاد را بی‌پرده و دقیق مطرح می‌کند بی‌آنکه به شخص حمله کند.|Strich|Fleck|Die Übersetzung sollte dieselbe Präzision behalten.|ترجمه باید همین دقت را حفظ کند.
        der Spielraum|جای انعطاف در تفسیر|Die Formulierung lässt bewusst Spielraum für mehrere [Lesarten].|صورت‌بندی عمداً برای چند برداشت جا می‌گذارد.|Abschriften|Auflagen|Im Zieltext sollten wir die Mehrdeutigkeit stehen lassen.|در متن مقصد باید چندمعنایی را حفظ کنیم.
        die Anspielung|اشارهٔ غیرمستقیم|Wer die Vorgeschichte nicht kennt, wird die Anspielung kaum [verstehen].|کسی که پیشینه را نداند بعید است اشاره را بفهمد.|vereinbaren|übernehmen|Eine knappe Umschreibung kann hier verständlicher sein.|اینجا توضیح کوتاه می‌تواند فهمیدنی‌تر باشد.
        der Zungenschlag|رنگ‌وبوی زبانی|Der regionale Zungenschlag lässt sich nicht eins zu eins [übertragen].|رنگ‌وبوی زبانی منطقه را نمی‌توان عیناً منتقل کرد.|ausleihen|wegstellen|Wir markieren die Nähe zwischen den Figuren mit einem anderen sprachlichen Mittel.|صمیمیت بین شخصیت‌ها را با ابزار زبانی دیگری نشان می‌دهیم.
        das Register|سطح رسمی یا صمیمی زبان|Eine sachliche Bitte sollte im Zieltext nicht wie ein Befehl [klingen].|یک درخواست خنثی نباید در متن مقصد شبیه دستور به گوش برسد.|nennen|wägen|Die Beziehung zwischen den Beteiligten ist hier entscheidend.|رابطهٔ افراد با یکدیگر اینجا تعیین‌کننده است.
        der Dämpfer|عامل فروکش‌کردن شور|Die Nachricht versetzte der Begeisterung einen [Dämpfer].|خبر از شور و اشتیاق کم کرد.|Antrieb|Aufschwung|In der Übersetzung muss keine technische Metapher stehen.|در ترجمه لازم نیست استعاره‌ای فنی به کار ببریم.
        der Beiklang|بار معنایی جانبی|Die neutrale Bezeichnung hat im Deutschen keinen abwertenden [Beiklang].|این تعبیر خنثی در آلمانی بار تحقیرآمیز ندارد.|Klangkörper|Vorlauf|Die spontane persische Entsprechung klingt dagegen herablassend.|در مقابل معادل فارسی‌ای که ابتدا به ذهن می‌رسد از بالا به پایین به گوش می‌رسد.
        die Übertreibung|اغراق|Die Übertreibung darf nicht als wörtliche Mengenangabe verstanden [werden].|اغراق نباید به‌عنوان بیان لفظی مقدار فهمیده شود.|geworden|wird|Sie dient hier dazu, die lange Wartezeit hervorzuheben.|اینجا از آن برای برجسته‌کردن انتظار طولانی استفاده می‌شود.
        das Schlagwort|عبارت کلیدی رایج|Den fachlichen Begriff einfach durch ein Schlagwort zu ersetzen, wäre zu kurz [gegriffen].|اینکه اصطلاح تخصصی را صرفاً با یک عبارت رایج عوض کنیم، مسئله را بیش از حد ساده می‌کند.|genommen|gezogen|Der Text braucht eine verständliche Erklärung der Folgen.|متن به توضیحی روشن دربارهٔ پیامدها نیاز دارد.
        die Bildsprache|زبان تصویری|Die Redaktion möchte den Warnhinweis nicht bildlich, sondern ausdrücklich [formulieren].|تحریریه می‌خواهد هشدار را صریح بیان کند و از تصویرسازی بپرهیزد.|formulierte|formuliert|An dieser Stelle darf kein Zweifel an der Aufforderung bleiben.|در این بخش نباید دربارهٔ دستور تردیدی بماند.
        die Abschwächung|ملایم‌کردن بیان|Mit „wohl“ wird der Befund bewusst [abgeschwächt].|با واژهٔ «wohl» شدت و قطعیت نتیجه آگاهانه کمتر بیان می‌شود.|abgeschwächte|abschwächen|Eine kategorische Aussage wäre im Zieltext sachlich falsch.|بیان قطعی در متن مقصد از نظر محتوایی اشتباه خواهد بود.
        die Entsprechung|معادل|Wir wählen eine Entsprechung, die denselben Kontrast [erzeugt].|معادلی انتخاب می‌کنیم که همان تضاد را ایجاد کند.|innehat|stattfindet|Ob die Satzform gleich bleibt, ist dabei zweitrangig.|در این انتخاب، یکسان ماندن ساختار جمله در درجهٔ دوم اهمیت است.
    """,
    level = "C2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14502L),
    StudyResource(StudyResourceType.Reading, 12502L),
    StudyResource(StudyResourceType.Listening, 13503L),
))
