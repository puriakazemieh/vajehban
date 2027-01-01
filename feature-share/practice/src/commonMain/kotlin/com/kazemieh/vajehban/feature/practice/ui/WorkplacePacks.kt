package com.kazemieh.vajehban.feature.practice.ui

internal val workplacePacks = listOf(
    SituationPack("work_it", "پشتیبانی فناوری", "", listOf(
        Triple("Fehlerbericht", "گزارش خطا", "der"),
        Triple("Benutzerkonto", "حساب کاربری", "das"),
        Triple("Störungsmeldung", "اعلام اختلال", "die"),
        Triple("Wartungstermin", "زمان نگهداری", "der"),
        Triple("Rückfrage", "پرسش تکمیلی", "die"),
    ), summary = "گزارش خطا و پیگیری درخواست"),
    SituationPack("work_logistics", "انبار و لجستیک", "", listOf(
        Triple("Lieferschein", "برگهٔ تحویل کالا", "der"),
        Triple("Bestandsaufnahme", "شمارش موجودی", "die"),
        Triple("Lieferadresse", "نشانی تحویل", "die"),
        Triple("Wareneingangskontrolle", "کنترل کالای ورودی", "die"),
        Triple("Versandetikett", "برچسب ارسال", "das"),
    ), summary = "تحویل محموله و کنترل موجودی"),
    SituationPack("work_building", "کارگاه ساختمانی", "", listOf(
        Triple("Bauplan", "نقشهٔ ساختمان", "der"),
        Triple("Gerüst", "داربست", "das"),
        Triple("Werkzeugausgabe", "محل تحویل ابزار", "die"),
        Triple("Schutzkleidung", "پوشاک محافظ", "die"),
        Triple("Baustellenbesprechung", "جلسهٔ کارگاه ساختمانی", "die"),
    ), summary = "گفت‌وگو دربارهٔ نقشه و نوبت کار"),
    SituationPack("work_hospitality", "پذیرش هتل", "", listOf(
        Triple("Buchungsbestätigung", "تأییدیهٔ رزرو", "die"),
        Triple("Zimmerreinigung", "نظافت اتاق", "die"),
        Triple("Gepäckraum", "اتاق نگهداری بار", "der"),
        Triple("Gästekarte", "کارت مهمان", "die"),
        Triple("Weckruf", "تماس بیدارباش", "der"),
    ), summary = "ثبت درخواست‌ها و هماهنگی خدمات اتاق"),
    SituationPack("work_office", "کار اداری", "", listOf(
        Triple("Terminabstimmung", "هماهنگی زمان قرار", "die"),
        Triple("Besprechungsprotokoll", "صورت‌جلسه", "das"),
        Triple("Wiedervorlage", "ارجاع دوباره برای پیگیری", "die"),
        Triple("Ablage", "بایگانی", "die"),
        Triple("Zuständigkeit", "حوزهٔ مسئولیت", "die"),
    ), summary = "تنظیم جلسه و پیگیری کار"),
    SituationPack("work_sales", "فروش و خدمات مشتری", "", listOf(
        Triple("Kaufbeleg", "رسید خرید", "der"),
        Triple("Rückerstattung", "بازپرداخت", "die"),
        Triple("Auftragsnummer", "شمارهٔ سفارش", "die"),
        Triple("Reklamation", "اعتراض به کالا یا خدمات", "die"),
        Triple("Ersatzlieferung", "ارسال کالای جایگزین", "die"),
    ), summary = "مرجوعی، سفارش و رسیدگی به درخواست"),
    SituationPack("work_kitchen", "آشپزخانهٔ حرفه‌ای", "", listOf(
        Triple("Zutatenliste", "فهرست مواد اولیه", "die"),
        Triple("Portionsgröße", "اندازهٔ هر وعده", "die"),
        Triple("Kühlraum", "اتاق سردخانه", "der"),
        Triple("Bestellzettel", "برگهٔ سفارش", "der"),
        Triple("Schichtübergabe", "تحویل شیفت", "die"),
    ), summary = "آماده‌سازی مواد و هماهنگی سفارش‌ها"),
    SituationPack("work_training", "آموزش حرفه‌ای", "", listOf(
        Triple("Ausbildungsbetrieb", "محل آموزش حرفه‌ای", "der"),
        Triple("Berichtsheft", "دفتر گزارش کارآموزی", "das"),
        Triple("Probezeit", "دورهٔ آزمایشی", "die"),
        Triple("Zwischenprüfung", "آزمون میان‌دوره", "die"),
        Triple("Ausbildungsnachweis", "گواهی یا گزارش آموزش حرفه‌ای", "der"),
    ), summary = "ثبت کارآموزی و گفت‌وگو با مربی"),
).map { pack -> pack.copy(phrases = workplacePhrases.getValue(pack.id)) }
