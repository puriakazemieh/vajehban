package com.kazemieh.vajehban.data
import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun weekend() = workshop(
    number = 101,
    title = "تجربهٔ آخر هفته",
    grammar = "در Perfekt فعل کمکی در جایگاه دوم و Partizip II در پایان است. برای fahren و laufen در مثال‌های جابه‌جایی از sein استفاده کن. فعل‌هایی مثل machen و vergessen در این جمله‌ها با haben می‌آیند.",
    goal = "رویدادهای آخر هفته را با ترتیب زمانی تعریف کن و برای مسیر برگشت یک جمله بساز.",
    content = """
        der Ausflug|گردش کوتاه|Wir [haben] am Samstag einen Ausflug gemacht.|شنبه به گردش رفتیم.|sind|ist|Wohin seid ihr gefahren?|کجا رفتید؟
        das Ufer|ساحل رود یا دریاچه|Am Morgen [sind] wir bis ans Ufer gelaufen.|صبح تا ساحل پیاده رفتیم.|haben|hat|Dort war es noch ruhig.|آنجا هنوز آرام بود.
        die Aussicht|چشم‌انداز|Wir haben die Aussicht lange [genossen].|مدت زیادی از چشم‌انداز لذت بردیم.|genießt|genießen|Man konnte sogar die Berge sehen.|حتی کوه‌ها هم پیدا بودند.
        die Führung|بازدید با راهنما|Im Museum [haben] wir an einer Führung teilgenommen.|در موزه در یک بازدید با راهنما شرکت کردیم.|sind|ist|Das hat fast eine Stunde gedauert.|این کار تقریباً یک ساعت طول کشید.
        der Regen|باران|Am Nachmittag [hat] der Regen plötzlich angefangen.|بعدازظهر ناگهان باران شروع شد.|ist|sind|Wir sind schnell unter ein Dach gegangen.|زود زیر یک سقف رفتیم.
        der Schirm|چتر|Ich habe meinen Schirm zu Hause [vergessen].|چترم را در خانه جا گذاشتم.|vergisst|vergesse|Zum Glück hatte Lea einen dabei.|خوشبختانه لئا یک چتر همراه داشت.
        die Ausstellung|نمایشگاه|Wir haben uns eine Ausstellung [angesehen].|از یک نمایشگاه دیدن کردیم.|ansehen|ansieht|Die Fotos waren aus den siebziger Jahren.|عکس‌ها مربوط به دههٔ هفتاد بودند.
        der Eintritt|هزینهٔ ورود|Der Eintritt [hat] nur fünf Euro gekostet.|هزینهٔ ورود فقط پنج یورو بود.|ist|sein|Für Kinder war der Besuch kostenlos.|بازدید برای کودکان رایگان بود.
        das Picknick|پیک‌نیک|Wir haben das Picknick auf Sonntag [verschoben].|پیک‌نیک را به یکشنبه موکول کردیم.|verschieben|verschiebt|Dann schien endlich die Sonne.|آن وقت بالاخره آفتاب تابید.
        die Rückfahrt|مسیر برگشت|Auf der Rückfahrt [bin] ich im Zug eingeschlafen.|در راه برگشت در قطار خوابم برد.|habe|war|Zum Glück hat mich meine Freundin geweckt.|خوشبختانه دوستم مرا بیدار کرد.
        der Umweg|مسیر غیرمستقیم|Wir [haben] wegen der Baustelle einen Umweg genommen.|به خاطر کارگاه ساختمانی از مسیری طولانی‌تر رفتیم.|sind|hat|Deshalb sind wir später angekommen.|برای همین دیرتر رسیدیم.
        das Souvenir|یادگاری|Ich habe meiner Schwester ein Souvenir [mitgebracht].|برای خواهرم یک یادگاری آوردم.|mitbringen|mitbringt|Sie hat sich darüber gefreut.|از گرفتنش خوشحال شد.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14102L),
    StudyResource(StudyResourceType.Reading, 12101L),
    StudyResource(StudyResourceType.Listening, 13101L),
))
