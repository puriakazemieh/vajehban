package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun clinicAppointment() = workshop(
    number = 104,
    title = "قرار درمانگاه",
    grammar = "ضمیر فعل انعکاسی را با فاعل هماهنگ کن. پس از sollen مصدر در پایان بند خبری می‌آید. در پرسش غیرمستقیم با ob، فعل صرف‌شده در پایان بند است.",
    goal = "برای یک شخصیت خیالی وقت بگیر، زمان و علت مراجعه را منتقل کن و دربارهٔ مدارک لازم بپرس.",
    content = """
        die Sprechstunde|ساعت پذیرش پزشک|Wissen Sie, ob die Sprechstunde heute [stattfindet]?|می‌دانید امروز پزشک در ساعت پذیرش حضور دارد؟|stattfinden|findet statt|Die Sprechstunde beginnt um neun.|پذیرش پزشک ساعت نه شروع می‌شود.
        einen Termin ausmachen|وقت گرفتن|Guten Tag, ich möchte einen Termin [ausmachen].|سلام، می‌خواهم وقت بگیرم.|mache aus|ausgemacht|Passt Ihnen Dienstag um zehn Uhr?|سه‌شنبه ساعت ده برایتان مناسب است؟
        sich wohlfühlen|حال خوبی داشتن|Ich fühle [mich] heute nicht wohl.|امروز حالم خوب نیست.|mir|sich|Ich rufe deshalb in der Praxis an.|به همین دلیل به مطب زنگ می‌زنم.
        sich anmelden|اعلام حضور کردن|Sie sollen [sich] zuerst an der Anmeldung melden.|باید اول حضورتان را به پذیرش اطلاع دهید.|sie|Ihnen|Die Anmeldung ist im Erdgeschoss.|پذیرش در طبقهٔ همکف است.
        die Versichertenkarte|کارت بیمه|Soll ich meine Versichertenkarte [mitbringen]?|باید کارت بیمه‌ام را همراه بیاورم؟|bringe mit|mitgebracht|Ja, zeigen Sie die Karte bitte am Empfang.|بله، لطفاً کارت را در پذیرش نشان دهید.
        das Wartezimmer|اتاق انتظار|Der Mitarbeiter sagt, wir sollen im Wartezimmer [warten].|کارمند می‌گوید باید در اتاق انتظار منتظر بمانیم.|wartet|gewartet|Die Tür ist neben der Treppe.|درِ اتاق کنار پله‌هاست.
        die Beschwerden|علائم یا ناراحتی‌ها|Können Sie sagen, seit wann Sie diese Beschwerden [haben]?|می‌توانید بگویید از چه زمانی این علائم را دارید؟|hat|habt|Seit Montag fühle ich mich nicht gut.|از دوشنبه حالم خوب نیست.
        der Grund|دلیل|Ich schreibe kurz auf, warum ich einen Termin [brauche].|کوتاه می‌نویسم چرا به وقت مراجعه نیاز دارم.|brauchen|gebraucht|Dann vergesse ich den Grund am Telefon nicht.|این‌طوری دلیل مراجعه را پشت تلفن فراموش نمی‌کنم.
        die Überweisung|معرفی‌نامهٔ پزشک|Können Sie mir sagen, ob ich eine Überweisung [brauche]?|می‌توانید بگویید آیا معرفی‌نامهٔ پزشک لازم دارم؟|brauchen|gebraucht|Die Mitarbeiterin prüft das für diesen Termin.|کارمند بررسی می‌کند که برای همین وقت لازم است یا نه.
        einen Termin verschieben|وقت را جابه‌جا کردن|Ich frage, ob ich meinen Termin [verschieben kann].|می‌پرسم می‌توانم وقتم را جابه‌جا کنم یا نه.|kann verschieben|verschiebe kann|Am Freitag gibt es noch einen Termin.|جمعه هنوز یک وقت خالی هست.
        die Uhrzeit|ساعت مشخص|Ich möchte prüfen, ob die Uhrzeit auf der Nachricht [stimmt].|می‌خواهم بررسی کنم ساعتی که در پیام آمده درست است یا نه.|stimmen|gestimmt|Ja, der Termin ist um elf Uhr.|بله، وقت مراجعه ساعت یازده است.
        die Begleitperson|همراه|Mina fragt, ob ihre Begleitperson mit ins Zimmer [kommen darf].|مینا می‌پرسد آیا همراهش اجازه دارد با او وارد اتاق شود؟|darf kommen|kommt darf|Sie fragt direkt am Empfang nach.|او این موضوع را مستقیم از پذیرش می‌پرسد.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14108L),
    StudyResource(StudyResourceType.Reading, 12106L),
    StudyResource(StudyResourceType.Listening, 13106L),
))
