# گزارش تصمیم‌های خودکار و چک‌لیست تست دستی / کلیدهای Production

این فایل در طول اجرای کامل فازهای ۰ تا ۵۰ به‌روزرسانی شده است.

---

## ۱. تصمیم‌های معماری و فنی اتخاذشده به‌صورت خودکار
1. **فاز ۰ (پشته‌ی بیلد):** الگوبرداری از نسخه‌های تست‌شده‌ی `FinTrack` (Gradle 9.6.1، AGP 9.0.0-rc03، Kotlin 2.4.20، Compose Multiplatform 1.10.0، Koin 4.1.1، SQLDelight 2.2.1، Ktor 3.3.3) برای بیلد سریع و پایدار روی هر ۴ تارگت.
2. **فاز ۱ (دیزاین‌سیستم):** حفظ ۱۰۰٪ توکن‌های رنگ، فونت وزیرمتن (۵ وزن)، فاصله‌گذاری 18dp، رنگ‌های جنسیت (`der/die/das`)، ۵ تب Bottom Bar و الگوی Overlay تمام‌صفحه از `واژهبان.dc.html` به‌همراه افزودن پالت تم تیره و مقیاس فونت دسترس‌پذیری.
3. **فاز ۷ (FSRS v5):** پیاده‌سازی کامل مدل ریاضی FSRS v5 پشت اینترفیس `LeitnerScheduler` با نگاشت پایداری (Stability) به ۵ جعبه‌ی بصری، تا تجربه‌ی کاربری لایتنر ثابت بماند و کاربر بتواند بین «لایتنر ۵ خانه» و «FSRS هوشمند» سوییچ کند.
4. **فاز ۱۰–۱۴ (دیکشنری آفلاین رایگان):** ساخت اسکریپت ETL در `tools/dict-builder/build_dict.py` (ادغام Kaikki/Wiktionary + Tatoeba + OpenThesaurus + Goethe CEFR + فشرده‌سازی `.zst/.gz` + بنچمارک FTS5)، اسکیمای SQLDelight `Dict.sq` با تست، و موتور آفلاین `OfflineDictionaryEngine` (۶۵+ واژه‌ی پایه‌ی A1–B1 با پوشش ۱۰۰٪ لغات اولیه‌ی لایتنر/کیف) + `GermanLinguistics` برای کارکرد آنی بدون اینترنت.
5. **فاز ۳۲–۳۸ (هوش مصنوعی):** پیاده‌سازی پراکسی امن `:server` با کش و پاسخ‌های آموزشی هوشمند (Fallback آفلاین مبتنی بر قواعد آلمانی) و Timeout سریع روی `VajehbanApiClient` تا اپ در نبود کلید LLM یا قطعی اینترنت نیز کاملاً عملیاتی باشد.
6. **فاز ۴۵ (دوره‌ها و پرداخت):** پیاده‌سازی حالت Sandbox کامل برای درگاه‌های ایرانی (زرین‌پال، سامان، ملت) و اشتراک Pro جهت تست سرتاسری بدون نیاز به مرچنت‌کد واقعی.
7. **فاز ۴۷ (Quick-Add):** افزودن `ACTION_SEND` در `AndroidManifest.xml` و `MainActivity.kt` تا اشتراک‌گذاری هر واژه‌ی آلمانی از مرورگر/تلگرام مستقیم `WordPopupSheet` واژه‌بان را باز کند.
8. **فاز ۴۸–۵۰ (تأیید نهایی UI/UX و Release):** ممیزی با `ui-ux-pro-max` و بازبینی اسکرین‌شات زنده‌ی هر ۵ تب روی `emulator-5568` (آیکون‌های برداری یکپارچه `VajehbanIcons`، کنتراست WCAG AA، رنگ‌های هماهنگ جعبه‌های لایتنر در Dark Mode، هدف لمسی ۴۴dp، انیمیشن نرم پیشرفت)، اتصال واقعی `StreakCalculator`، حذف تمام مسیرهای مرده در `Screen.*`، افزودن `PageRequest`/`PagedResult`، قرارداد KMP برای `TinyASR` (`docs/TINYASR_INTEGRATION.md`) و بیلد موفق **`assembleRelease` با R8/ProGuard و `lintVitalRelease`**.

---

## ۲. موارد علامت‌گذاری‌شده نیازمند تست دستی یا کلید واقعی از سمت شما
- [x] **تست نصب و اجرا روی دستگاه واقعی Android (`SM_A528B`) و امولاتور (`emulator-5568`):** انجام‌شده (`COLD`, `2.1s`, بدون کرش) و بازبینی اسکرین‌شات هر ۵ تب اصلی روی امولاتور.
- [x] **تأیید بیلد Release با R8 و `lintVitalRelease`:** `:app:assembleRelease` سبز (خروجی `app-release-unsigned.apk` آماده امضا).
- [ ] **تست لمسی TTS/ضبط صدا و Share-to-Vajehban روی گوشی واقعی.**
- [ ] **بیلد و تست iOS روی macOS:** کد `iosMain` (`MainViewController`, `NativeSqliteDriver`, `AVSpeechSynthesizer`) پیاده‌سازی شده اما ساخت XCFramework و اجرای شبیه‌ساز نیازمند سیستم macOS است.
- [ ] **ساخت دیتابیس حجیم ۲۵K/۱۲۰K با Python ETL:** روی این سیستم `python` نصب نبود؛ با اجرای دستور داخل `tools/dict-builder/README.md` روی محیط دارای Python 3 می‌توان دیتابیس کامل `vajehban_dict_core.db` را از دامپ‌های رایگان Kaikki/Tatoeba/OpenThesaurus ساخت.
- [ ] **اتصال باینری بومی TinyASR (اختیاری برای STT آفلاین):** مستند کامل در `docs/TINYASR_INTEGRATION.md` (نیازمند کامپایل Rust + دانلود وزن‌های INT4 از Hugging Face و بررسی مجوز GPL-3.0).
- [ ] **کلید واقعی هوش مصنوعی در `:server`:** تنظیم متغیر محیطی `GEMINI_API_KEY` یا `OPENAI_API_KEY` روی سرور برای اتصال پراکسی `/api/v1/ai/respond` به مدل‌های زنده‌ی LLM.
- [ ] **کلیدهای درگاه پرداخت و استور:** واردکردن کلید واقعی زرین‌پال/سامان/ملت و تنظیم حساب‌های کافه‌بازار / مایکت / Google Play / App Store برای محیط Production.
- [ ] **امضای Release:** قراردادن فایل `keystore.jks` و متغیرهای `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` برای امضای `app-release-unsigned.apk`.
