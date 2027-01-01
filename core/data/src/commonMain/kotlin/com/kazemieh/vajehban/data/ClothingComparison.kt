package com.kazemieh.vajehban.data

import com.kazemieh.vajehban.common.model.StudyResource
import com.kazemieh.vajehban.common.model.StudyResourceType

internal fun clothingComparison() = workshop(
    number = 105,
    title = "لباس و مقایسه",
    grammar = "برای تفضیل معمولاً به صفت er اضافه می‌کنیم و از als استفاده می‌کنیم. برای برابری ساخت so … wie می‌آید. عالی در جملهٔ اسنادی معمولاً am … sten است.",
    goal = "سه کالا را از نظر قیمت، اندازه و کاربرد مقایسه کن و برای انتخابت دو دلیل بگو.",
    content = """
        die Größe|اندازه یا سایز|Diese Größe passt mir [besser] als die andere.|این سایز بهتر از آن یکی اندازه‌ام است.|gut|am besten|Dann probiere ich diese Hose noch einmal an.|پس همین شلوار را یک بار دیگر پرو می‌کنم.
        die Umkleidekabine|اتاق پرو|Die zweite Umkleidekabine ist [größer] als die erste.|اتاق پرو دوم از اولی بزرگ‌تر است.|groß|am größten|Dort ist auch ein großer Spiegel.|آنجا یک آینهٔ بزرگ هم هست.
        der Preis|قیمت|Diese Jacke ist so teuer [wie] der Mantel.|قیمت این کاپشن با پالتو برابر است.|als|am|Dann nehme ich die Jacke. Sie ist leichter.|پس کاپشن را برمی‌دارم. سبک‌تر است.
        der Stoff|پارچه|Der Stoff hier ist [weicher] als der andere.|این پارچه از آن یکی نرم‌تر است.|weich|am weichsten|Für ein T-Shirt finde ich den Stoff gut.|به نظرم این پارچه برای تی‌شرت مناسب است.
        der Ärmel|آستین|Die Ärmel von der roten Jacke sind [länger] als die von der blauen Jacke.|آستین‌های کاپشن قرمز از آستین‌های کاپشن آبی بلندترند.|lang|am längsten|Für mich sind sie zu lang.|برای من بیش از حد بلندند.
        die Hose|شلوار|Diese Hose ist so bequem [wie] meine alte Hose.|این شلوار به راحتی شلوار قبلی‌ام است.|als|am|Ich kann damit gut Fahrrad fahren.|با آن به‌راحتی دوچرخه‌سواری می‌کنم.
        der Gürtel|کمربند|Von den drei Gürteln ist dieser [am kürzesten].|از میان سه کمربند، این از همه کوتاه‌تر است.|kürzer als|kürzer wie|Ich brauche einen längeren Gürtel.|یک کمربند بلندتر لازم دارم.
        die Mütze|کلاه بافتنی|Die graue Mütze ist wärmer [als] die grüne.|کلاه خاکستری از کلاه سبز گرم‌تر است.|wie|am|Für den Winter nehme ich die graue Mütze.|برای زمستان کلاه خاکستری را برمی‌دارم.
        die Bluse|بلوز|Von den drei Blusen gefällt mir die weiße [am besten].|از میان سه بلوز، سفید را از همه بیشتر می‌پسندم.|besser als|so gut wie|Sie passt zu meiner schwarzen Hose.|با شلوار مشکی‌ام جور است.
        das Paar|جفت|Dieses Paar Schuhe ist [leichter] als das schwarze Paar.|این جفت کفش از جفت مشکی سبک‌تر است.|leicht|am leichtesten|Für die Reise ist das praktisch.|برای سفر کاربردی است.
        der Rabatt|تخفیف|Mit Rabatt ist die Mütze [billiger] als der Schal.|با تخفیف، کلاه از شال ارزان‌تر است.|billig|am billigsten|Ohne Rabatt kosten beide gleich viel.|بدون تخفیف هر دو هم‌قیمت‌اند.
        der Kassenbon|رسید خرید|Der neue Kassenbon ist so lang [wie] der alte.|رسید خرید تازه به بلندی رسید قبلی است.|als|am|Auf dem neuen Bon stehen aber mehr Artikel.|ولی روی رسید تازه اقلام بیشتری نوشته شده است.
    """,
    level = "A2",
).copy(resources = listOf(
    StudyResource(StudyResourceType.Grammar, 14109L),
    StudyResource(StudyResourceType.Reading, 12107L),
    StudyResource(StudyResourceType.Listening, 13107L),
))
