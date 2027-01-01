# واژه‌بان (Vajehban) — سند معماری و پلن جامع پیاده‌سازی (نسخه‌ی ۲.۰ · نقشه‌ی راه ۵۱ فازه)

> اپلیکیشن چندپلتفرمی و همه‌جانبه‌ی یادگیری زبان آلمانی برای فارسی‌زبانان — **Kotlin Multiplatform + Compose Multiplatform**
>
> این سند بر پایه‌ی سه منبع تدوین شده است:
> 1. **دیزاین کامل و hifi محصول** در [`docs/design/design_handoff_vazheban/`](design/design_handoff_vazheban/README.md) (پروتوتایپ `واژهبان.dc.html` + توکن‌ها + رفتار همه‌ی صفحات + ۳۶ ایده‌ی محصول)
> 2. **بنچمارک تخصصی ۱۱۴ اپلیکیشن و سایت آموزش زبان (ایرانی و بین‌المللی — از جمله بیاموز و دولینگو)** در [`docs/BENCHMARK_REPORT.md`](BENCHMARK_REPORT.md)
> 3. **معماری مرجع پروژه‌ی FinTrack** — Modular Clean Architecture + MVI، قراردادها و ساختار ماژولار، بازطراحی‌شده برای دامنه‌ی آموزش زبان

---

## فهرست

1. [معرفی، اهداف و چشم‌انداز محصول](#۱-معرفی-اهداف-و-چشمانداز-محصول)
2. [پشته‌ی فنی (Tech Stack)](#۲-پشتهی-فنی-tech-stack)
3. [پلتفرم‌های هدف](#۳-پلتفرمهای-هدف)
4. [نقشه‌ی ماژول‌ها](#۴-نقشهی-ماژولها)
5. [جهت وابستگی‌ها (Dependency Flow)](#۵-جهت-وابستگیها-dependency-flow)
6. [الگوی MVI — پروتکل سخت‌گیرانه](#۶-الگوی-mvi--پروتکل-سختگیرانه)
7. [مدل داده و طرح دیتابیس (SQLDelight + FTS5)](#۷-مدل-داده-و-طرح-دیتابیس-sqldelight--fts5)
8. [موتورهای هسته: لایتنر/FSRS، تمرین (Drill) و صوت](#۸-موتورهای-هسته-لایتنرfsrs-تمرین-drill-و-صوت)
9. [دیکشنری جامع رایگان آلمانی↔فارسی و خط لوله‌ی ETL](#۹-دیکشنری-جامع-رایگان-آلمانیفارسی-و-خط-لولهی-etl)
10. [معماری و امکانات هوش مصنوعی در آموزش و یادگیری (۱۴ ماژول AI)](#۱۰-معماری-و-امکانات-هوش-مصنوعی-در-آموزش-و-یادگیری-۱۴-ماژول-ai)
11. [ناوبری (Navigation) و حفظ یکپارچگی با دیزاین اولیه](#۱۱-ناوبری-navigation-و-حفظ-یکپارچگی-با-دیزاین-اولیه)
12. [تزریق وابستگی (DI)](#۱۲-تزریق-وابستگی-di)
13. [دیزاین‌سیستم و توکن‌های طراحی (مطابق `واژهبان.dc.html`)](#۱۳-دیزاینسیستم-و-توکنهای-طراحی-مطابق-واژهبانdchtml)
14. [بک‌اند، تحویل محتوا (OTA) و همگام‌سازی (Sync)](#۱۴-بکاند-تحویل-محتوا-ota-و-همگامسازی-sync)
15. [نقشه‌ی راه پیاده‌سازی — ۵۱ فاز حرفه‌ای (فاز ۰ تا فاز ۵۰)](#۱۵-نقشهی-راه-پیادهسازی--۵۱-فاز-حرفهای-فاز-۰-تا-فاز-۵۰)
16. [استراتژی تست و تضمین کیفیت](#۱۶-استراتژی-تست-و-تضمین-کیفیت)
17. [قراردادهای توسعه](#۱۷-قراردادهای-توسعه)
18. [ریسک‌ها و نکات فنی پلتفرمی](#۱۸-ریسکها-و-نکات-فنی-پلتفرمی)

---

## ۱. معرفی، اهداف و چشم‌انداز محصول

**واژه‌بان** یک سوپراپ یادگیری زبان آلمانی برای فارسی‌زبانان است (رابط **فارسی RTL**، محتوای آلمانی **LTR** داخل `BidiText`). بر اساس دیزاین اولیه و بنچمارک ۱۱۴ اپلیکیشن برتر ایران و جهان ([`BENCHMARK_REPORT.md`](BENCHMARK_REPORT.md))، واژه‌بان بهترین الگوهای صنعت را بدون شلوغ‌کردن رابط کاربری یکپارچه می‌کند:

- **حافظه‌ی بلندمدت دوگانه (Leitner + FSRS):** جعبه‌ی لایتنر ۵ خانه‌ای شفاف + امکان فعال‌سازی الگوریتم یادگیری ماشین **FSRS** (الهام از Anki)، مرور دوطرفه (`DE↔FA`)، مرور شبانه‌ی ۵ دقیقه‌ای، حالت هندزفری صوتی و بازگشت خودکار خطاها.
- **کیف لغت (Word Bag) و آزمون چهارمهارته:** انبار آزاد لغات برای مطالعه، مرور، انتقال به لایتنر، ایمپورت `.apkg`/متن و آزمون ۴ مهارته (ترجمه / املا / شنیداری / جنسیت `der/die/das`).
- **دیکشنری آفلاین جامع آلمانی↔فارسی (۱۰۰٪ رایگان و قانونی):** ساخته‌شده از منابع آزاد (Kaikki/Wiktionary، FreeDict، WikDict، Wikidata CC0، Tatoeba، OpenThesaurus/OdeNet، Goethe Wortlisten و Lingua Libre) با جستجوی آنی FTS5، جستجوی بدون اوملائوت، جستجوی معکوس فرم صرف‌شده، تجزیه‌ی کلمات مرکب، جدول کامل صرف فعل/اسم/صفت و تلفظ انسانی.
- **موتور تمرین عمومی (۳۶+ تمرین و بازی):** چندگزینه‌ای، فلش‌کارت، کلوز بسامدی (Clozemaster)، پازل ساختار جمله (`Satzbausteine`)، مربی جنسیت و حروف اضافه، تطبیق، حافظه، دیکته، سرعت ۶۰ ثانیه، تطبیق تصویر-واژه (Drops)، اعداد و تاریخ، بسته‌های موقعیتی مهاجرت، هم‌آیندها، خانواده‌ی کلمات، کلینیک خطاها و شادوئینگ.
- **مسیر آموزش ساختاریافته + کتاب‌های مرجع + آزمون‌های رسمی:** واحدها و درس‌های CEFR (`A1` تا `C1`)، الفبا و آواشناسی، واژگان و همراه کتاب‌های پرکاربرد در ایران (*Starten Wir*, *Menschen*, *Schritte Plus*, *Sicher* — الهام از بیاموز) و مسیر آمادگی آزمون‌های رسمی (**Goethe-Zertifikat, Telc, ÖSD, TestDaF, Einbürgerungstest**).
- **کتابخانه‌ی غوطه‌وری رسانه‌ای (۸ دسته‌ی اصلی دیزاین):** گرامر جامع فارسی-آلمانی (بیاموز/DeutschAkademie)، خواننده‌ی تعاملی ۴ رنگ (LingQ) + دوزبانه‌ی کارائوکه (Beelinguapp) + ایمپورت EPUB/PDF، پادکست و اخبار آهسته (DW/Slow German)، آهنگ با بازی جای‌خالی لیریک (LyricsTraining)، ویدیو با زیرنویس دوزبانه‌ی کلیک‌پذیر (LingoPie/Language Reactor)، یادداشت متصل به فلش‌کارت (RemNote)، تمرین سریع و چت AI.
- **هوش مصنوعی جامع (۱۴ ماژول AI):** مکالمه‌ی نقش‌محور صوتی/متنی، «توضیح اشتباه در لحظه» (Explain My Answer)، مربی تلفظ واج‌به‌واج، مربی نگارش گوته/تلک، قصه‌ساز هوشمند با لغات لایتنر، Mnemonic، غنی‌ساز خودکار کارت، اسکنر دوربین/OCR کتاب، تعیین سطح تطبیقی، تحلیل‌گر جمله و شبیه‌ساز آزمون Sprechen/Schreiben.
- **گیمیفیکیشن، آمار و کامیونیتی:** استریک + یخ‌شکن استریک (Streak Freeze)، سکه، XP و هدف روزانه‌ی تطبیقی، قلب اختیاری، مأموریت‌های روزانه/ماهانه، لیگ‌های هفتگی، چالش دوستانه، نشان‌ها، تقویم حرارتی (Heatmap)، نقشه‌ی ۴ مهارت و تالار رفع اشکال/تصحیح همتا.
- **دوره‌ها و تجارت بومی:** کاتالوگ دوره‌های ویدیویی و جزوه‌های PDF با دانلود آفلاین، پرداخت با درگاه‌های ایرانی و IAP و پلن Pro.

### اصول معماری (به تبعیت از FinTrack و `AGENTS.md`)

- **Modular Clean Architecture** + **MVI**
- **commonMain first** — هیچ API اندرویدی در ماژول‌های اشتراکی
- **State تغییرناپذیر (Immutable)** در UI
- منطق کسب‌وکار فقط در **domain**؛ Repositoryها در **data**
- DataSourceها: اینترفیس در **data-contract**، پیاده‌سازی در **database**
- **Offline-first**: تمام مسیرهای یادگیری، لایتنر، کیف لغت، دیکشنری، گرامر و تمرین‌ها بدون اینترنت کار می‌کنند؛ سرور (سینک، دوره‌ها، AI، OTA) همیشه لایه‌ی تکمیلی است.

---

## ۲. پشته‌ی فنی (Tech Stack)

| حوزه | انتخاب | توضیح |
|---|---|---|
| زبان | Kotlin (2.3.x) | اشتراک‌گذاری کامل منطق و UI |
| UI | Compose Multiplatform (1.10.x) + Material 3 | بازسازی پیکسل‌به‌پیکسل هندآف |
| معماری | Modular Clean Architecture + MVI | استاندارد FinTrack / `AGENTS.md` |
| DI | Koin (4.x) | تزریق وابستگی چندپلتفرمی |
| دیتابیس | SQLDelight (2.x) + SQLite FTS5 | دیتابیس کاربر + دیتابیس دیکشنری آفلاین |
| ترجیحات کاربر | multiplatform-settings | هدف روزانه، تنظیمات SRS، دسترس‌پذیری |
| شبکه | Ktor Client (3.x) + SSE Streaming | سینک، کاتالوگ، استریم پاسخ‌های AI |
| سریال‌سازی | kotlinx-serialization | ناوبری Type-Safe، API، Export/Import |
| تاریخ/زمان | kotlinx-datetime (+ تبدیل جلالی فقط در UI) | ذخیره به صورت UTC epoch millis |
| ناوبری | Navigation Compose (Type-Safe با `@Serializable`) | ۵ تب + Overlayهای تمام‌صفحه |
| ViewModel | Jetpack Lifecycle ViewModel (`commonMain`) | اشتراکی در همه پلتفرم‌ها |
| لاگ | Kermit | لاگ ساختاریافته چندپلتفرمی |
| بک‌اند | Ktor Server (`:server`) | سینک، دوره‌ها/پرداخت، CMS/OTA، پراکسی AI |
| صوت، TTS و ضبط | `:core:audio` (`expect/actual`) | TTS آلمانی، پخش صوت/موزیک/ویدیو، ضبط و موج صوتی |
| اسکن و OCR | `:core:ocr` (`expect/actual` + fallback سرور AI) | اسکن صفحه‌ی کتاب و دیکشنری دوربین |
| ساخت دیتای دیکشنری | Python ETL (`tools/dict-builder/`) | تولید بسته‌ی SQLite + FTS5 فشرده (`zstd`) |
| مدیریت وابستگی | Gradle KTS + Version Catalog (`libs.versions.toml`) | تک‌منبع نسخه برای کل ماژول‌ها |

---

## ۳. پلتفرم‌های هدف

هر ماژول KMP چهار target دارد (دیزاین موبایل‌محور ۳۹۰×۸۴۴ است؛ روی Desktop و Web همان چیدمان ستونی در قاب متمرکز یا واکنش‌گرا نمایش داده می‌شود):

- **Android** (`minSdk 24`, `compileSdk 36`) — پلتفرم اول انتشار (کافه‌بازار، مایکت، گوگل‌پلی)
- **iOS** (`iosX64`, `iosArm64`, `iosSimulatorArm64` — خروجی XCFramework)
- **Desktop / JVM** (Windows / macOS / Linux)
- **Web / JS (browser)**

درایور SQLDelight برای هر پلتفرم: `android-driver` / `native-driver` / `sqlite-driver` / `web-worker-driver`.

---

## ۴. نقشه‌ی ماژول‌ها

ساختار سه‌لایه‌ی FinTrack بدون شکستن قوانین وابستگی، توسعه‌یافته برای پوشش کامل فیچرهای بنچمارک:

```
settings.gradle.kts
├── :app                          ← Entry Point اندروید (Application, MainActivity, Widgets, Share Intent)
├── :composeApp                   ← Aggregator؛ entry point چهار پلتفرم + AppNavHost + Bottom Bar + لایه‌ی Overlay
│
├── :core
│   ├── :common                   ← مدل‌های پایه (Word, LeitnerCardSnapshot, FsrsState, DrillQuestion, SkillScore)، UiText، Result، toFa/faNum
│   ├── :domain                   ← UseCaseها (در گروه‌های [Domain]UseCaseGroup) + اینترفیس Repositoryها (Kotlin خالص)
│   ├── :data                     ← پیاده‌سازی Repositoryها، mapperها، orchestration لوکال/ریموت، کش AI
│   ├── :data-contract            ← اینترفیس DataSourceها (شکستن وابستگی حلقوی)
│   ├── :database                 ← SQLDelight (.sq/.sqm) + FTS5 دیکشنری + LocalDataSourceها + seed بانک‌های تمرین
│   ├── :designsystem             ← VajehbanTheme، توکن‌های هندآف، فونت وزیرمتن، LocalSpacing، کامپوننت‌های مشترک، تم تیره و دسترس‌پذیری
│   ├── :preferences              ← multiplatform-settings (هدف روزانه، نوع SRS، سرعت صدا، تم، دسترس‌پذیری)
│   ├── :network                  ← Ktor Client (SyncService, CatalogService, ContentOtaService, AiStreamService)
│   ├── :storage                  ← فایل‌سیستم چندپلتفرمی (بسته‌ی دیکشنری، صوت، ویدیو/جزوه‌ی آفلاین، EPUB/PDF، import/export .apkg/JSON/CSV)
│   ├── :leitner                  ← موتور خالص تکرار فاصله‌دار: 5-Box Leitner + الگوریتم FSRS پشت اینترفیس LeitnerScheduler (~100% تست)
│   ├── :drill                    ← موتور خالص ساخت تمرین/آزمون (buildExam، کلوز بسامدی، پازل جمله، جنسیت، تطبیق، امتیازدهی ~100% تست)
│   ├── :linguistics              ← موتور زبان‌شناسی آلمانی (Kotlin خالص): نرمال‌سازی اوملائوت/فارسی، Compound Splitter، قواعد جنسیت و گرامر آفلاین
│   └── :audio                    ← TTS آلمانی، پخش صوت/موزیک با کنترل سرعت و حلقه‌ی A-B، ضبط صدا و داده موج صوتی (expect/actual)
│
├── :feature-share                ← هر فیچر: ui/ + di/ (ViewModel + Screen/Overlay/Sheet)
│   ├── :leitner                  ← صفحه‌ی جعبه لایتنر (۵ جعبه + FSRS toggle + مرور امروز + تگ‌ها + آمار + FAB)
│   ├── :wordbag                  ← کیف لغت (حالت‌های مطالعه، انتقال به لایتنر، ایمپورت دسته‌ای/Anki)
│   ├── :review                   ← جلسه‌ی مرور (فلش‌کارت دوطرفه، شبانه ۵ دقیقه‌ای، حالت هندزفری صوتی، Mnemonic)
│   ├── :exam                     ← آزمون چهارمهارته‌ی کیف لغت (ترجمه/املا/شنیداری/جنسیت + Explain Answer + صفحه‌ی نتیجه)
│   ├── :practice                 ← practiceHub (گرید ۳۶+ تمرین) + drill UI عمومی + بازی‌ها + کلینیک خطاها + شادوئینگ/تلفظ
│   ├── :addword                  ← افزودن لغت (تک‌واژه/دسته‌ای/غنی‌سازی AI/اسکن OCR کتاب) به لایتنر یا کیف
│   ├── :lessons                  ← مسیر آموزش A1–C1، الفبا/آواشناسی، آزمون تعیین سطح، کتاب‌های مرجع و شبیه‌ساز آزمون رسمی (Goethe/Telc/شهروندی)
│   ├── :library                  ← گرید ۸ دسته + گرامر + خواننده‌ی تعاملی ۴ رنگ/دوزبانه/EPUB + پادکست/اخبار + آهنگ/لیریک + ویدیو/زیرنویس
│   ├── :notes                    ← یادداشت‌ها (CRUD + برچسب + تبدیل یک‌کلیکی به فلش‌کارت لایتنر)
│   ├── :courses                  ← دوره‌ها، جزئیات، checkout ایرانی/IAP، اشتراک Pro، دانلود آفلاین و «دوره‌های من»
│   ├── :dictionary               ← جستجوی دوطرفه DE↔FA + جزئیات کامل واژه + جداول صرف + کلمات مرکب + مثال‌های Tatoeba + Popup Dictionary
│   ├── :ai-chat                  ← چت و هم‌صحبت نقش‌محور صوتی/متنی، مربی نگارش، قصه‌ساز، اسکنر OCR، Explain Answer و ارزیاب تلفظ/جمله
│   ├── :gamification             ← استریک + Streak Freeze، سکه، فروشگاه، XP، قلب، مأموریت‌ها (Quests)، لیگ، چالش دوستانه و نشان‌ها
│   ├── :stats                    ← آمار پروفایل، تقویم حرارتی (Heatmap)، نمودار هفتگی، نقشه‌ی ۴ مهارت و گزارش هفتگی هوشمند
│   ├── :community                ← تالار رفع اشکال و تصحیح همتا (اختیاری/آنلاین — الهام از Busuu/زبان‌شناس/HiNative)
│   ├── :extras                   ← کلمه/جمله‌ی روز، خانواده‌ی کلمات، بسته‌های موقعیتی مهاجرت، هم‌آیندها و Graded Readers
│   ├── :notifications            ← یادآور هوشمند مبتنی بر ساعت فعالیت کاربر (per-platform scheduler)
│   ├── :backup-export            ← Export/Import (JSON / CSV / Anki `.apkg`)
│   ├── :sync                     ← همگام‌سازی افزایشی با سرور و تاریخچه‌ی سینک
│   └── :settings                 ← تنظیمات (تم روشن/تیره، دسترس‌پذیری، هدف تطبیقی، نوع SRS، دانلود آفلاین، منابع/لایسنس‌ها، حساب)
│
├── :feature-container            ← ۵ تب Bottom Bar (دقیقاً مطابق دیزاین) + onboarding
│   ├── :onboarding               ← خوش‌آمد / ورود / ثبت‌نام / هدف‌گذاری / تعیین سطح اولیه / حالت مهمان
│   ├── :home                     ← پروفایل/صفحه‌ی اصلی: هدف روزانه، ادامه یادگیری، ورودی لایتنر و کیف، آمار، مأموریت، تمرین سریع، لیگ
│   ├── :lessons                  ← تب آموزش (مسیر اصلی / الفبا / کتاب‌های مرجع / آزمون‌های رسمی)
│   ├── :library                  ← تب کتابخانه (۸ دسته‌ی رنگی دیزاین)
│   ├── :courses                  ← تب دوره‌ها
│   └── :dictionary               ← تب دیکشنری
│
├── :server                       ← Ktor Server: احراز هویت، سینک، دوره‌ها/پرداخت، CMS/OTA محتوا، پراکسی هوشمند AI (SSE + کش + سهمیه)
└── tools/dict-builder/           ← اسکریپت‌های Python ETL برای ساخت دیتابیس آفلاین دیکشنری از منابع آزاد
```

> **نکته‌ی حفظ دیزاین:** تعداد تب‌های Bottom Bar **دقیقاً ۵ تب** باقی می‌ماند (`پروفایل`، `آموزش`، `کتابخانه`، `دوره‌ها`، `دیکشنری`). «لایتنر» و «کیف لغت» همچنان از دو دکمه‌ی صفحه‌ی اصلی به‌صورت Overlay تمام‌صفحه باز می‌شوند و تمام صفحات جزئی و ابزارهای جدید نیز به‌صورت Overlay یا زیرمجموعه‌ی منظم همین ۵ تب عمل می‌کنند.

---

## ۵. جهت وابستگی‌ها (Dependency Flow)

دقیقاً مطابق FinTrack و `AGENTS.md`:

```
UI (feature-share / feature-container)  ──►  :core:domain  ──►  :core:common
UI  ──►  :core:designsystem
:core:data  ──►  :core:domain
:core:data  ──►  :core:data-contract  ◄──  :core:database
:core:data  ──►  :core:network , :core:storage , :core:preferences
:core:domain ──► :core:leitner , :core:drill , :core:linguistics
:composeApp ──► همه‌ی فیچرها (فقط aggregation و ناوبری)
```

قوانین سخت:
- ماژول‌های `feature-*` هرگز به `:core:data` یا `:core:database` وابسته نمی‌شوند — فقط `:core:domain` و `:core:designsystem`.
- `:core:leitner`، `:core:drill` و `:core:linguistics` ماژول‌های Kotlin خالص‌اند (بدون وابستگی به UI یا DB) با پوشش تست ~۱۰۰٪.
- `:core:common` هیچ وابستگی داخلی ندارد.
- هیچ API اندرویدی در `commonMain` هیچ ماژولی قرار نمی‌گیرد.

---

## ۶. الگوی MVI — پروتکل سخت‌گیرانه

هر صفحه و فیچر از پروتکل واحد MVI پیروی می‌کند:
- **State**: دیتاکلاس تغییرناپذیر (immutable) شامل `isLoading`، داده‌ها و وضعیت خطا/پاپ‌آپ.
- **Intent**: `sealed interface` تمام کنش‌های کاربر.
- **Effect**: `sealed interface` رویدادهای یک‌باره (`Navigate`, `ShowToast`, `PlayAudio`, `OpenWordPopup`).
- **ViewModel**: در `commonMain` با تک‌نقطه‌ی ورود `fun onIntent(intent: Intent)`.

### قواعد Screen
- نام فایل: `[Name]Screen.kt`؛ ViewModel: `[Name]ViewModel.kt` (Intent/State/Effect در کنار آن).
- تزریق با `koinViewModel()` و جمع‌آوری State با `collectAsStateWithLifecycle()`.
- ریشه‌ی layout همیشه `Box` برای لایه‌بندی محتوا، لودر و Overlay/BottomSheet/Toast.
- عدم استفاده از رشته‌ی hardcode؛ فقط `Res.string.*` و `UiText`.
- تمام اعداد فارسی با `toFa()` و متون آلمانی/ترکیبی درون `BidiText`.

### گروه‌بندی UseCaseها
تمام UseCaseها تک‌مسئولیتی با `operator fun invoke` هستند و در گروه‌های دامنه تجمیع می‌شوند:
- `LeitnerUseCaseGroup` (باکس‌ها، صف مرور امروز، گریدینگ 5-Box/FSRS، مرور شبانه، افزودن)
- `WordBagUseCaseGroup`، `ExamUseCaseGroup`، `DrillUseCaseGroup`
- `DictionaryUseCaseGroup` (جستجوی FTS5، معکوس صرف، تجزیه‌ی مرکب، صرف کامل، افزودن به لایتنر)
- `LessonUseCaseGroup`، `LibraryUseCaseGroup`، `ReaderUseCaseGroup` (مدیریت ۴ سطح تسلط لغت)
- `AiUseCaseGroup` (Roleplay، Explain Answer، نگارش، تلفظ، قصه‌ساز، Mnemonic، OCR، ارزیاب)
- `GamificationUseCaseGroup`، `StatsUseCaseGroup`، `CourseUseCaseGroup`، `SyncUseCaseGroup`

---

## ۷. مدل داده و طرح دیتابیس (SQLDelight + FTS5)

اسکیما با SQLDelight در `:core:database` (فایل‌های `.sq` + مایگریشن‌های شماره‌دار `.sqm`). دیتابیس به دو فایل جداگانه تفکیک می‌شود تا آپدیت دیکشنری به داده‌های کاربر آسیب نزند:

### الف) دیتابیس داده‌ی کاربر (`vajehban_user.db`)
```
Word.sq              ← id, de, fa, article (der/die/das), plural, ipa, exampleDe, exampleFa,
                        mnemonic, audioUri, tagsJson, sourceRef, createdAt, updatedAt, deletedAt
LeitnerCard.sq       ← wordId, box (1..5), dueAt, lastReviewAt, lapses, reps,
                        fsrsStability, fsrsDifficulty, fsrsState (new/learning/review/relearning)
BagWord.sq           ← wordId, addedAt, masteredInBag
ReviewLog.sq         ← id, wordId, source (leitner/bagExam/drill/lesson), direction (de2fa/fa2de/audio),
                        rating (1..4), isCorrect, elapsedMs, reviewedAt, fromBox, toBox
Mistake.sq           ← id, wordId, de, fa, errorCategory (gender/case/spelling/prep/meaning),
                        wrongAnswer, correctAnswer, contextSentence, count, resolvedAt, lastMistakeAt
Note.sq              ← id, title, body, linkedWordIdsJson, tagsJson, createdAt, updatedAt, deletedAt
Unit.sq / Lesson.sq  ← trackId (cefr/alphabet/textbook/exam), level, orderIdx, title, status, bestScore, completedAt
LessonStep.sq        ← محتوای مراحل هر درس + نکات گرامری
ReaderProgress.sq    ← itemId, lastPosition, wordsReadCount, completedAt
KnownLexeme.sq       ← lemma, status (0:new, 1:seen, 2:learning, 3:known), updatedAt   ← الگوی ۴ رنگ LingQ
LibraryItem.sq       ← id, category (grammar/reading/song/book/video/podcast/news), level, title,
                        payloadJson, audioUrl, localMediaPath, isUserImported, updatedAt
TextbookDeck.sq      ← bookId (starten_wir/menschen/schritte/sicher), level, chapter, wordEntriesJson
OfficialExam.sq      ← examType (goethe/telc/osd/testdaf/einbuergerung), level, section, attemptJson, score
AiConversation.sq    ← id, mode (chat/roleplay/writing/exam/explain), scenarioId, title, updatedAt
AiMessage.sq         ← id, conversationId, role, text, correctionJson, audioUri, createdAt
AiResponseCache.sq   ← cacheKey (hash of prompt+word+mode), responseJson, createdAt, expiresAt
Course.sq            ← دوره‌ها (کش سرور) + CoursePurchase + OfflineDownloadState
DailyStats.sq        ← date (YYYY-MM-DD), xp, reviewCount, correctCount, listeningSec, readingWords, coinsEarned
SkillProfile.sq      ← listeningScore, speakingScore, readingScore, writingScore, grammarScore, vocabScore, updatedAt
Streak.sq            ← current, longest, freezeCount, lastActiveDate
Gamification.sq      ← coins, hearts, heartsRefillAt, leagueTier, weeklyXp, questsJson, badgesJson
SyncHistory.sq       ← تاریخچه‌ی سینک و checkpoint آخرین همگام‌سازی
```

### ب) دیتابیس دیکشنری آفلاین (`vajehban_dict.db` — Read-Only + FTS5)
```
DictEntry.sq         ← id, lemma, lemmaNoUmlaut, pos, article, plural, ipa, cefrLevel, freqRank,
                        meaningsFaJson, definitionsDeJson, etymologyFa, synonymsJson, antonymsJson,
                        collocationsJson, conjugationBlob, declensionBlob, audioLinguaLibreRef
DictEntryFts.sq      ← FTS5 مجازی روی (lemma, lemmaNoUmlaut, meaningsFaText) با نرمال‌سازی فارسی
DictInflection.sq    ← inflectedForm, inflectedNoUmlaut → entryId, formTag (e.g. "Präteritum 3.Sg")
DictExample.sq       ← id, entryId, de, fa, level, audioRef (منبع: Tatoeba + OPUS پاک‌سازی‌شده)
```

نکات کلیدی دیتابیس:
- **Soft delete** با `deletedAt` در تمام جداول قابل سینک.
- تمام زمان‌ها `epoch millis (UTC)`؛ تبدیل به تاریخ جلالی فقط در لایه‌ی UI.
- جداکردن `vajehban_dict.db` از `vajehban_user.db` امکان دانلود بسته‌ی کامل‌تر دیکشنری یا آپدیت OTA آن را بدون دست‌زدن به داده‌ی کاربر فراهم می‌کند.

---

## ۸. موتورهای هسته: لایتنر/FSRS، تمرین (Drill) و صوت

### ۸.۱ `:core:leitner` — موتور دوگانه‌ی تکرار فاصله‌دار (5-Box + FSRS)
```kotlin
enum class ReviewRating { AGAIN, HARD, GOOD, EASY }
enum class SrsAlgorithm { LEITNER_5_BOX, FSRS_V5 }

interface LeitnerScheduler {
    fun onAnswer(card: LeitnerCardSnapshot, rating: ReviewRating, now: Instant): LeitnerCardSnapshot
    fun isDue(card: LeitnerCardSnapshot, now: Instant): Boolean
    fun previewIntervals(card: LeitnerCardSnapshot, now: Instant): Map<ReviewRating, Duration>
}
```
- **حالت پیش‌فرض (`LEITNER_5_BOX` — مطابق دیزاین):** درست ⇒ جعبه‌ی بالاتر (۱→۲→۳→۴→۵ با فواصل ۱، ۲، ۷، ۱۴، ۳۰ روز طبق `BOX_STYLES` دیزاین)؛ غلط ⇒ بازگشت به جعبه‌ی ۱.
- **حالت پیشرفته (`FSRS_V5` — الهام از Anki):** محاسبه‌ی پویا بر پایه‌ی Stability، Difficulty و Retrievability (کاهش ۲۰ تا ۳۰٪ مرورهای تکراری با حفظ نرخ یادآوری ۹۰٪)؛ در ظاهر همچنان کارت‌ها بر اساس Stability به ۵ جعبه‌ی بصری دیزاین نگاشت می‌شوند تا UX یکپارچه بماند.
- **حالت‌های مرور:** دوطرفه (`DE→FA`, `FA→DE`)، شبانه‌ی ۵ دقیقه‌ای (۵ کارت با بالاترین اولویت/فراموشی)، و حالت هندزفری صوتی (پخش خودکار آلمانی → مکث فکرکردن → پخش معنی فارسی).
- پوشش تست واحد **~۱۰۰٪ الزامی**.

### ۸.۲ `:core:drill` — موتور عمومی تمرین، آزمون و بازی
- `buildBagExam()`: آزمون ۴ مهارته (ترجمه MC + املا + شنیداری MC + جنسیت `der/die/das`).
- سازنده‌های مستقل برای کل ۳۶+ نوع تمرین: `mc`, `flip`, `audioflip`, `cloze` (بسامدی و موضوعی), `arrange` (`Satzbausteine`), `listenArrange`, `gender` (با نمایش قانون پایانه در صورت خطا), `prep`, `collocation`, `numbers`, `imageMatch`, `match`, `memory`, `dictation`, `speed60`, `pronun`, `shadow`, `mistakesClinic`.
- طبقه‌بندی خودکار خطاها در `Mistake` بر اساس دسته‌ی خطا (`gender`, `case`, `spelling`, `prep`, `meaning`) برای تغذیه‌ی کلینیک نقاط ضعف و AI.

### ۸.۳ `:core:linguistics` — موتور زبان‌شناسی آلمانی (آفلاین)
- نرمال‌سازی ورودی فارسی (`ي→ی`, `ك→ک`, حذف اعراب و نیم‌فاصله‌ی اضافی) و آلمانی (`ae↔ä`, `oe↔ö`, `ue↔ü`, `ss↔ß`).
- **Compound Splitter**: تجزیه‌ی خودکار کلمات مرکب آلمانی (مثل `Bahnhofstraße` ← `Bahnhof + Straße`) با استنتاج جنسیت از جزو پایانی.
- پایگاه قواعد پایانه‌های جنسیت (`-ung/-heit/-keit/-schaft → die`, `-chen/-lein/-ment → das`, `-er/-ig/-ling → der`) برای بازخورد آموزشی فوری و آفلاین.

### ۸.۴ `:core:audio` — صوت، TTS و ضبط (`expect/actual`)
- `GermanTts`: تلفظ آفلاین سیستم‌عامل + اولویت پخش فایل انسانی **Lingua Libre** در صورت وجود + پشتیبانی از سرعت‌های `0.6x / 0.75x / 1.0x / 1.25x`.
- `AudioPlayer`: پخش آهنگ، پادکست و متن با **حلقه‌ی تکرار A-B** و همگام‌سازی تایم‌کد جمله/کلمه (برای کارائوکه و لیریک).
- `VoiceRecorder`: ضبط صدا برای شادوئینگ و تلفظ، محاسبه‌ی amplitude برای نمایش موج صوتی و مقایسه‌ی A/B با صدای بومی.

---

## ۹. دیکشنری جامع رایگان آلمانی↔فارسی و خط لوله‌ی ETL

برای انتخاب منابع و بررسی محدودیت‌ها [برنامهٔ توسعهٔ محتوا](content/README.md) و [دفتر منابع](content/SOURCES.md) را ببینید. جدول زیر پیشنهاد اولیهٔ ۱۳ منبع برای `tools/dict-builder/` است و به معنی ورود واقعی داده یا تأیید حق انتشار آن‌ها نیست (توضیحات تکمیلی در [`docs/BENCHMARK_REPORT.md` (§۵)](BENCHMARK_REPORT.md#۵-منابع-رایگان-و-آزاد-دیکشنری-آلمانیفارسی-و-دادههای-زبانشناختی--خط-لولهی-etl)):

### ۹.۱ فهرست منابع رایگان و آدرس‌های دانلود

| # | منبع | آدرس مستقیم دانلود / مخزن | فرمت | لایسنس | کاربرد در دیکشنری واژه‌بان |
|---|---|---|---|---|---|
| ۱ | **Kaikki.org (`dewiktionary` + `enwiktionary`)** | https://kaikki.org/dictionary/German/ و https://kaikki.org/raw.html (`wiktextract`) | JSONL | CC BY-SA 4.0 / GFDL | هسته‌ی اصلی واژگان آلمانی: IPA، جنسیت (`der/die/das`)، جمع، **جدول کامل صرف فعل/اسم/صفت**، ریشه‌شناسی، تعاریف و ترجمه‌های فارسی |
| ۲ | **Wiktionary فارسی (`fawiktionary`) + `Vuizur/Wiktionary-Dictionaries`** | https://dumps.wikimedia.org/fawiktionary/ و https://github.com/Vuizur/Wiktionary-Dictionaries | XML / StarDict / Tabfile | CC BY-SA 4.0 | نگاشت‌های مستقیم آلمانی↔فارسی برای تکمیل جستجوی دوطرفه |
| ۳ | **WikDict / `open-dict-data/wikidict-de`** | https://github.com/open-dict-data/wikidict-de | SQLite / TEI XML | CC BY-SA 3.0 | ماتریس ترجمه‌های دوزبانه‌ی پاک‌سازی‌شده |
| ۴ | **FreeDict (`fd-dictionaries`)** | https://github.com/freedict/fd-dictionaries و https://freedict.org | TEI XML / Dictd / StarDict | GPL / CC BY-SA | ساختار استاندارد فرهنگ دوزبانه و ابزار تبدیل |
| ۵ | **Farhang DPS (`mostafa/farhang`)** | https://github.com/mostafa/farhang | MongoDB → SQLite Exporter | GPLv3 / Public Domain | چارچوب آزاد تولید دیکشنری آلمانی-فارسی با خروجی‌گیر SQLite موبایل |
| ۶ | **Wikidata Lexemes** | https://dumps.wikimedia.org/wikidatawiki/ و https://query.wikidata.org | JSONL / RDF | **CC0 (مالکیت عمومی)** | لکسم‌های ساخت‌یافته‌ی آلمانی با ویژگی‌های دستوری و پیوند معنایی به فارسی |
| ۷ | **Tatoeba (`deu`↔`fas` + Audio)** | https://tatoeba.org/en/downloads (`sentences.csv`, `links.csv`, `sentences_with_audio.csv`) | TSV / CSV | CC BY 2.0 FR | جملات موازی آلمانی↔فارسی (ترجمه‌ی انسانی + صوت) برای مثال‌های دیکشنری، کلوز و دیکته |
| ۸ | **OPUS (`de-fa` Parallel Corpora)** | https://opus.nlpl.eu (`Tatoeba`, `TED2020`, `WikiMatrix`, `GNOME/KDE`) | TMX / Moses | انتخاب صرفاً زیرپیکره‌های آزاد (CC-BY / CC0 / MIT) | مثال‌های واقعی بیشتر و استخراج بسامد کاربرد |
| ۹ | **OpenThesaurus & OdeNet** | https://github.com/danielnaber/openthesaurus | TXT / XML / SQLite | LGPL / CC BY-SA | مترادف‌ها، متضادها و شبکه‌ی خانواده‌ی کلمات آلمانی |
| ۱۰ | **لیست رسمی واژگان گوته (A1 / A2 / B1)** | https://github.com/ilkermeliksitki/goethe-institute-wordlist و https://github.com/wejn/goethe-b1-wortliste | JSON / CSV | آموزشی/آزاد (ارجاع به Goethe-Institut) | برچسب‌گذاری دقیق سطح CEFR روی مدخل‌ها و سرفصل‌های درس |
| ۱۱ | **بسامد و CEFR آلمانی** | https://github.com/Adityav20/vocabforge-cefr-german و https://github.com/natema/wordhoard و https://github.com/olastor/german-word-frequencies | CSV / JSON | MIT / CC BY-SA | رتبه‌ی بسامد کاربرد (Top 500 تا Top 20,000) برای مرتب‌سازی نتایج و کلوز بسامدی |
| ۱۲ | **Lingua Libre (Wikimedia Commons)** | https://lingualibre.org | OGG / MP3 | CC BY-SA / CC0 | فایل‌های صوتی ضبط‌شده توسط بومی‌زبانان آلمان/اتریش/سوئیس (DE/AT/CH) |
| ۱۳ | **LanguageTool German Morphology & `bitandblack/german-words`** | https://github.com/languagetool-org/languagetool | Dict / JSON | LGPL 2.1 / CC | ریشه‌یابی، تجزیه‌ی کلمات مرکب (`Compound Splitter`) و قواعد گرامر آفلاین |

### ۹.۲ خط لوله‌ی ساخت دیتابیس آفلاین (`tools/dict-builder/`) و استراتژی توزیع

```
[Kaikki DE/EN JSONL] + [fawiktionary] + [Wikidata CC0] + [FreeDict/WikDict]
   + [Tatoeba de-fa] + [OpenThesaurus/OdeNet] + [Goethe CEFR + Frequency]
                                   │
                                   ▼
   Python ETL Builder:
   1. ادغام و یکتا‌سازی روی (lemma, pos, article) + پیوند میان‌زبانی DE→EN→FA برای شکاف‌ها
   2. نرمال‌سازی فارسی (ي→ی، ك→ک، نیم‌فاصله) و کلید بدون اوملائوت (ae↔ä, oe↔ö, ue↔ü, ss↔ß)
   3. ساخت شاخص معکوس صرف (DictInflection: ging→gehen, Häuser→Haus)
   4. ساخت جدول FTS5 مجازی + سطح‌بندی مثال‌های Tatoeba (A1–C1)
   5. خروجی فشرده (.zst) + تولید خودکار ATTRIBUTION.md
```

- **بسته‌ی هسته (`vajehban_dict_core.db.zst`، حدود ۱۲–۱۸ مگابایت):** باندل داخل نصاب اپ شامل ~۲۵٬۰۰۰ واژه‌ی پرتکرار (`A1` تا `B2`) با صرف کامل، FTS5 و ۵۰٬۰۰۰ مثال Tatoeba ← **از لحظه‌ی اول نصب کاملاً آفلاین کار می‌کند.**
- **بسته‌ی جامع (`vajehban_dict_full.db.zst`، حدود ۴۵–۶۰ مگابایت):** قابل دانلود اختیاری داخل تنظیمات شامل ۱۲۰٬۰۰۰+ مدخل (`A1` تا `C2` + تخصصی) و بسته‌ی اختیاری صوت انسانی Lingua Libre.
- **انطباق حقوقی:** صفحه‌ی «منابع و مجوزهای آزاد (Attribution)» در تنظیمات اپ برای درج لینک و مجوز تمام منابع CC BY-SA / CC BY / LGPL.

---

## ۱۰. معماری و امکانات هوش مصنوعی در آموزش و یادگیری (۱۴ ماژول AI)

هوش مصنوعی در واژه‌بان از طریق پراکسی امن `:server` و استریمینگ SSE (در `:core:network`) ارائه می‌شود تا کلید API امن بماند، پاسخ‌ها کش شوند و هزینه‌ی توکن مدیریت شود:

1. **هم‌صحبت نقش‌محور صوتی/متنی (`AI Roleplay`):** سناریوهای زندگی در آلمان (اداره‌ی مهاجرت، پزشک، اجاره خانه، مصاحبه، کافه) با ۳ هدف در هر گفتگو، سطح تطبیقی A1–C1، دکمه‌ی «پیشنهاد پاسخ» و کارنامه‌ی پایان گفتگو.
2. **توضیح اشتباه در لحظه (`AI Explain-My-Answer`):** دکمه‌ی «چرا غلط شد؟ ✨» در آزمون، درس و کلینیک خطاها با توضیح روان فارسی و مقایسه‌ی گرامری.
3. **مربی تلفظ واج‌به‌واج (`AI Pronunciation Coach`):** تحلیل تلفظ صداهای دشوار برای فارسی‌زبانان (`ä/ö/ü`, `ich/ach`, `r`, `z`, تکیه) + راهنمای اصلاح.
4. **مربی نگارش و نامه‌نگاری (`AI Writing Coach`):** تصحیح ایمیل/نامه/مقاله با diff رنگی (خط‌خورده/اصلاح‌شده)، تشخیص لحن (`du`/`Sie`) و نمره‌دهی بر اساس روبریک گوته/تلک + fallback آفلاین با قواعد LanguageTool.
5. **قصه‌ساز شخصی‌سازی‌شده (`AI Story Generator`):** ساخت داستان کوتاه سطح‌بندی‌شده با استفاده از ۱۰–۱۵ لغت موعددار یا مشکل‌دار لایتنر کاربر.
6. **کدگذار ذهنی و ترفند جنسیت (`AI Mnemonic`):** تولید تصویرسازی ذهنی و داستانک فارسی برای حفظ جنسیت و معنی لغات سخت.
7. **غنی‌ساز خودکار کارت (`AI Smart Word Enricher`):** تکمیل خودکار ۳ مثال سطح‌بندی‌شده، هم‌آیند و مترادف هنگام افزودن واژه.
8. **اسکنر هوشمند محتوا (`AI OCR & Importer`):** عکس از کتاب (*Menschen/Starten Wir*)، PDF یا متن → استخراج خودکار واژگان و ساخت دک در کیف لغت یا لایتنر.
9. **تعیین سطح تطبیقی و برنامه‌ریز هوشمند (`AI Placement & Coach`):** آزمون CAT در ۴ مهارت + برنامه‌ی مطالعه‌ی پویا تا تاریخ آزمون هدف کاربر.
10. **ارزیاب جمله‌سازی و توصیف تصویر:** ارزیابی جمله‌ی کاربر با «لغت روز» و چالش توصیف تصویر ۳۰ ثانیه‌ای.
11. **شبیه‌ساز آزمون‌های رسمی (`AI Exam Simulator`):** اجرای تعاملی بخش‌های `Sprechen` و `Schreiben` آزمون‌های Goethe / Telc / ÖSD / TestDaF با نمره‌دهی روبریک.
12. **تحلیل‌گر بافتی جمله (`AI Syntax & Idiom Breakdown`):** تجزیه‌ی رنگی ساختار جمله (فاعل/فعل/مفعول/پیرو) و توضیح اصطلاحات با لمس طولانی روی جمله در متن یا ویدیو.
13. **مولد تمرین اختصاصی نقاط ضعف (`AI Weak-Spot Synthesizer`):** ساخت جلسه‌ی تمرین ۱۰ دقیقه‌ای اختصاصی بر پایه‌ی خطاهای هفته‌ی گذشته‌ی کاربر.
14. **گزارش هوشمند هفتگی (`AI Weekly Digest`):** تحلیل فارسی پیشرفت ۴ مهارت و ارائه‌ی ۳ پیشنهاد عملی برای هفته‌ی بعد.

---

## ۱۱. ناوبری (Navigation) و حفظ یکپارچگی با دیزاین اولیه

الگوی Type-Safe فین‌ترک با `@Serializable sealed class Screen` در `:composeApp`. ساختار دیزاین `واژهبان.dc.html` عیناً حفظ می‌شود: **۵ تب در Bottom Bar** و **صفحات Overlay تمام‌صفحه** (که هنگام بازشدن، Bottom Bar را پنهان می‌کنند).

```kotlin
@Serializable
sealed class Screen {
    // Onboarding & Auth
    @Serializable data object Welcome : Screen()
    @Serializable data object Login : Screen()
    @Serializable data object Register : Screen()
    @Serializable data object GoalSetup : Screen()
    @Serializable data object PlacementTest : Screen()

    // ۵ تب Bottom Bar (دقیقاً مطابق دیزاین اولیه)
    @Serializable data object Home : Screen()          // تب ۱: پروفایل/صفحه‌ی اصلی
    @Serializable data object Lessons : Screen()       // تب ۲: آموزش (مسیر A1–C1 / الفبا / کتاب‌ها / آزمون‌ها)
    @Serializable data object Library : Screen()       // تب ۳: کتابخانه (۸ دسته‌ی رنگی)
    @Serializable data object Courses : Screen()       // تب ۴: دوره‌ها
    @Serializable data object Dictionary : Screen()    // تب ۵: دیکشنری

    // صفحات تمام‌صفحه (Overlay — Bottom Bar پنهان)
    @Serializable data object LeitnerHome : Screen()
    @Serializable data object WordBag : Screen()
    @Serializable data class ReviewSession(val mode: String = "leitner", val boxNum: Int? = null) : Screen()
    @Serializable data object BagExam : Screen()
    @Serializable data object PracticeHub : Screen()
    @Serializable data class Drill(val type: String, val poolKey: String? = null) : Screen()
    @Serializable data class AddWord(val dest: String = "leitner", val initialMode: String = "manual") : Screen()
    @Serializable data class LessonExercise(val lessonId: Long) : Screen()
    @Serializable data object AlphabetFoundations : Screen()
    @Serializable data class OfficialExamSimulator(val examType: String, val level: String) : Screen()
    @Serializable data class GrammarDetail(val topicId: Long) : Screen()
    @Serializable data class ReadingDetail(val textId: Long, val bilingual: Boolean = false) : Screen()
    @Serializable data class PodcastDetail(val episodeId: Long) : Screen()
    @Serializable data class SongDetail(val songId: Long, val lyricsGame: Boolean = false) : Screen()
    @Serializable data class BookDetail(val bookId: Long) : Screen()
    @Serializable data class VideoPlayer(val videoId: Long) : Screen()
    @Serializable data class CourseDetail(val courseId: Long) : Screen()
    @Serializable data class Checkout(val courseId: Long) : Screen()
    @Serializable data class AiStudio(val mode: String = "chat", val scenarioId: String? = null) : Screen()
    @Serializable data object AiWritingCoach : Screen()
    @Serializable data object AiScanner : Screen()
    @Serializable data object Notes : Screen()
    @Serializable data object Settings : Screen()
    @Serializable data object CommunityHub : Screen()
    @Serializable data object StatsDashboard : Screen()
    @Serializable data object WeeklyDigest : Screen()
    @Serializable data object WordOfDay : Screen()
    @Serializable data object Families : Screen()
    @Serializable data object Situations : Screen()
    @Serializable data class Reader(val readerId: Long? = null) : Screen()
    @Serializable data object SkillMap : Screen()
    @Serializable data object Memory : Screen()
    @Serializable data object Match : Screen()
    @Serializable data object Dictation : Screen()
    @Serializable data object MistakesClinic : Screen()
}
```

---

## ۱۲. تزریق وابستگی (DI)

الگوی Koin فین‌ترک:
- هر فیچر یک ماژول presentation مستقل (`leitnerPresentationModule`, `dictionaryPresentationModule`, `aiPresentationModule`, ...).
- هسته‌ها: `dataModule`, `databaseModule` (درایور per-platform + دیتابیس کاربر + دیتابیس دیکشنری), `networkModule`, `storageModule`, `preferencesModule`, `leitnerModule`, `drillModule`, `linguisticsModule`, `audioModule`.
- تجمیع همه‌ی ماژول‌ها در `:composeApp` (`startKoin`).

---

## ۱۳. دیزاین‌سیستم و توکن‌های طراحی (مطابق `واژهبان.dc.html`)

ماژول `:core:designsystem` — توکن‌ها پیکسل‌به‌پیکسل از هندآف دیزاین حفظ می‌شوند تا کل اپ یکدست، مدرن و آرام باقی بماند:

### رنگ‌ها (`VajehbanColors`)

| توکن | مقدار روشن | کاربرد |
|---|---|---|
| `Brand` / `BrandTint` | `#4F46E5` / `#EEF0FC` | دکمه‌ی اصلی، تب فعال، کارت Hero |
| `TextPrimary` | `#18181B` | متن اصلی، دکمه‌ی مشکی، FAB |
| `TextSecondary` / `TextMuted` / `TextFaint` | `#8A8894` / `#ABAAB4` / `#C7C5CE` | زیرنویس، متن کم‌رنگ، تب غیرفعال |
| `Background` / `Card` / `SurfaceNeutral` | `#FAFAFA` / `#FFFFFF` / `#F2F1F5` | پس‌زمینه، کارت‌ها، فیلدها |
| `Border` | `#E7E5EA` | بوردر ظریف ۱dp کارت‌ها و فیلدها |
| `Success` / `SuccessTint` / `SuccessText` | `#16A34A` / `#E9F6F2` / `#12806A` | پاسخ درست، badge لایتنر، کیف لغت |
| `Error` / `ErrorTint` | `#DC2626` / `#FDEDED` | پاسخ غلط، حذف، خروج |
| `Amber` / `AmberTint` | `#B4790E` / `#FBF2E3` | مطالعه، آهنگ، نشان‌ها |
| `Violet` / `VioletTint` | `#7C3AED` / `#F3EAFB` | تمرین بیشتر، ویدیو، AI (`#6D28D9`/`#EDE9FE`) |
| `Orange` / `OrangeTint` | `#C2410C` / `#FEF0E6` | تمرین سریع |
| `Slate` / `SlateTint` | `#4B5768` / `#EEF1F4` | گرامر |
| `Disabled` | `#C9C8D1` | دکمه‌های غیرفعال |
| `GenderDer` / `GenderDie` / `GenderDas` | `#2563EB` / `#DC2626` / `#16A34A` | رنگ ثابت جنسیت اسم‌ها (مطابق `GENDER_COLOR`) |
| `Box1`..`Box5` | `#EEF0FC`, `#DCE0F8`, `#C3CAF3`, `#9AA5EA`, `#4F46E5` | طیف ۵ جعبه‌ی لایتنر (مطابق `BOX_STYLES`) |
| `LexemeNew/Seen/Learning/Known` | `#EEF0FC` / `#FBF2E3` / `#E9F6F2` / شفاف | ۴ سطح تسلط واژه در خواننده‌ی تعاملی (الگوی LingQ هماهنگ با پالت واژه‌بان) |

### تایپوگرافی، ابعاد و کامپوننت‌های اشتراکی
- **فونت:** `Vazirmatn` (وزن‌های 400–800) باندل‌شده در `compose-resources`.
- **مقیاس:** عنوان بزرگ ۲۶–۲۸sp/800، عنوان صفحه ۲۰sp، عنوان کارت ۱۵–۱۹sp/800، بدنه ۱۳–۱۵sp، زیرنویس ۱۱–۱۲sp.
- **`LocalSpacing`:** padding صفحه **18dp**، gap گرید **10–12dp**، gap ستون **18–22dp**.
- **شعاع:** کارت/دکمه بزرگ 16–20dp، کارت متوسط 14dp، چیپ/آیکن 10–13dp.
- **ابعاد کلیدی:** فیلد 48dp، CTA 52dp، نوار جستجو 46dp، FAB دایره‌ای 56dp مشکی پایین-**چپ** (RTL).
- **کامپوننت‌های مشترک:** `VajehbanCard`, `HeroGoalCard`, `EntryButton`, `StatCard`, `SkillTabs`, `AnswerOption`, `ExamProgressBar`, `FlashCard`, `LeitnerBoxRow`, `GenderBadge`, `WordPopupSheet`, `Toast`, `EmptyStateDashed`, `BidiText`, `VajehbanFab`, `WeeklyBarChart`, `ActivityHeatmap`, `SkillRadarChart`, `WaveformView`.
- **تم تیره (فاز ۴۸):** پالت تیره‌ی اختصاصی با پس‌زمینه‌ی `#0F1014`، کارت `#181920` و حفظ کنتراست استاندارد WCAG AA برای برند `#6366F1` و رنگ‌های جنسیت.

---

## ۱۴. بک‌اند، تحویل محتوا (OTA) و همگام‌سازی (Sync)

ماژول `:server` (Ktor Server + PostgreSQL/SQLite + Redis Cache):
1. **احراز هویت و حساب کاربری:** ایمیل، موبایل/OTP، گوگل و اپل (JWT + Refresh Token).
2. **همگام‌سازی افزایشی (`SyncRoutes`):** ارسال و دریافت deltaهای `Word`, `LeitnerCard`, `BagWord`, `ReviewLog`, `Note`, `KnownLexeme`, `LessonProgress` با soft-delete و رفع تعارض (Last-Write-Wins + ادغام لاگ‌ها).
3. **تحویل محتوای پویا (CMS/OTA):** آپدیت دوره‌ای بسته‌ی دیکشنری، درس‌ها، داستان‌ها، اخبار آهسته، آهنگ‌ها، کتاب‌های مرجع و بانک‌های تمرین بدون نیاز به انتشار نسخه‌ی جدید اپ.
4. **کاتالوگ دوره‌ها و پرداخت:** درگاه‌های ایرانی (زرین‌پال، سامان، ملت) + تایید رسید IAP استورها + مدیریت اشتراک Pro و لیگ هفتگی.
5. **پراکسی هوشمند AI:** مدیریت امن کلیدها، استریم SSE، کش مشترک پاسخ‌های پرتکرار، محدودیت نرخ (Rate Limit) و انتخاب خودکار مدل بر اساس نوع درخواست.

---

## ۱۵. نقشه‌ی راه پیاده‌سازی — ۵۱ فاز حرفه‌ای (فاز ۰ تا فاز ۵۰)

> **قانون طلایی انتشار در همه‌ی ۵۱ فاز:** پس از اتمام هر فاز: بیلد موفق روی تارگت‌ها (`./gradlew assembleDebug` + تست‌های واحد + اجرای Desktop) ← تست دستی سناریوهای فاز ← کامیت تمیز در برنچ `feature/phase-XX-<name>`. **هیچ فازی اپ را در حالت شکسته رها نمی‌کند.**
>
> مرجع ظاهری تمام صفحات: [`واژهبان.dc.html`](design/design_handoff_vazheban/واژهبان.dc.html) و [`BENCHMARK_REPORT.md`](BENCHMARK_REPORT.md).

---

### گام کلان A — زیرساخت، دیزاین‌سیستم و اسکلت اپلیکیشن (فاز ۰ تا ۳)

#### فاز ۰ — اسکلت پروژه KMP و ابزارهای بیلد (Foundation)
- **ماژول‌ها:** ریشه‌ی پروژه، `gradle/libs.versions.toml`، `:app`، `:composeApp`، اسکلت ماژول‌های `:core:*`
- **تحویلی‌ها:** پیکربندی Gradle KTS با Version Catalog، تنظیم ۴ تارگت KMP (Android/iOS/Desktop/Web)، تنظیم Kermit و Koin پایه، راه‌اندازی CI (بیلد اندروید + `commonTest`).
- **معیار پذیرش:** بیلد سبز Hello-Vajehban روی Android و Desktop و عبور تست پایه‌ی `commonTest`.

#### فاز ۱ — دیزاین‌سیستم کامل و پایه‌ی RTL/Bidi
- **ماژول‌ها:** `:core:designsystem`، `:core:common`
- **تحویلی‌ها:** پیاده‌سازی دقیق `VajehbanTheme` و `VajehbanColors` (پالت روشن، `GENDER_COLOR`، `BOX_STYLES`)، باندل فونت `Vazirmatn` (400–800)، `LocalSpacing` (18dp)، `toFa()`/`faNum`، کامپوننت `BidiText` برای متون ترکیبی فارسی/آلمانی، و کامپوننت‌های پایه (`VajehbanCard`, `VajehbanFab`, `Toast`, `EmptyStateDashed`, `ExamProgressBar`, `GenderBadge`).
- **معیار پذیرش:** صفحه‌ی گالری دیزاین‌سیستم با نمایش صحیح RTL، اعداد فارسی، متن آلمانی و تطابق پیکسل‌به‌پیکسل با هندآف.

#### فاز ۲ — لایه‌ی دیتابیس کاربر، ترجیحات و قراردادهای داده
- **ماژول‌ها:** `:core:data-contract`، `:core:database`، `:core:data`، `:core:preferences`، `:core:storage`
- **تحویلی‌ها:** تنظیم درایورهای SQLDelight برای ۴ پلتفرم، اسکیمای اولیه‌ی `Word`, `LeitnerCard`, `BagWord`, `ReviewLog`, `Mistake`, `DailyStats`, `Streak`، پیاده‌سازی `LocalDataSource`ها و `RepositoryImpl`ها + تست کوئری با درایور in-memory JVM.
- **معیار پذیرش:** CRUD کامل واژگان و لاگ مرور با soft-delete و تست واحد سبز روی لایه‌ی داده.

#### فاز ۳ — Shell ناوبری Type-Safe و اسکلت صفحه‌ی اصلی
- **ماژول‌ها:** `:composeApp`، `:feature-container:home` (و placeholder چهار تب دیگر)
- **تحویلی‌ها:** پیاده‌سازی `Screen` Type-Safe با `@Serializable`، `VajehbanNavigationBar` ۵ تبه (نقطه‌ی ۸×۸ + برچسب)، مکانیزم Overlay تمام‌صفحه با پنهان‌شدن خودکار Bottom Bar، نوار گیمیفیکیشن بالای صفحه و اسکلت اولیه‌ی `HomeScreen` (هویت، Hero هدف روزانه، ادامه‌ی یادگیری، دو دکمه‌ی لایتنر و کیف لغت، گرید آمار ۲×۲).
- **معیار پذیرش:** جابه‌جایی روان بین ۵ تب، باز/بسته‌شدن Overlayها با انیمیشن و نمایش Toast سراسری.

---

### گام کلان B — هسته‌ی لایتنر، FSRS، کیف لغت و آزمون چهارمهارته (فاز ۴ تا ۹)

#### فاز ۴ — موتور خالص لایتنر ۵ جعبه‌ای و UseCaseهای دامنه
- **ماژول‌ها:** `:core:leitner`، `:core:domain`
- **تحویلی‌ها:** طراحی `LeitnerScheduler`، پیاده‌سازی `FiveBoxLeitnerScheduler` (فواصل ۱/۲/۷/۱۴/۳۰ روز؛ درست←جعبه بالا، غلط←جعبه ۱)، `LeitnerUseCaseGroup` (شمارش ۵ جعبه، ساخت صف مرور امروز، گریدینگ، بازگشت خودکار خطاها).
- **معیار پذیرش:** پوشش تست واحد **~۱۰۰٪** در `:core:leitner` و تست `UseCase`ها با Fake Repository.

#### فاز ۵ — رابط کاربری جعبه لایتنر، مدیریت کارت‌ها و افزودن لغت
- **ماژول‌ها:** `:feature-share:leitner`، `:feature-share:addword`
- **تحویلی‌ها:** صفحه‌ی `LeitnerScreen` مطابق دیزاین (ردیف ۵ جعبه با طیف رنگی و badge سبز، کارت «مرور امروز»، دو کارت آمار، کارت راهنما، FAB مشکی پایین-چپ) + صفحه‌ی `AddWordScreen` (تب تک‌واژه با فیلد جنسیت/مثال/تگ موضوعی + تب افزودن دسته‌ای از لیست‌های آماده + انتخاب مقصد لایتنر یا کیف لغت + Toast).
- **معیار پذیرش:** افزودن لغت تک و دسته‌ای، فیلتر تگ و بروزرسانی لحظه‌ای شمارنده‌ی ۵ جعبه و صفحه‌ی خانه.

#### فاز ۶ — جلسه‌ی مرور لایتنر (دوطرفه و شبانه)
- **ماژول‌ها:** `:feature-share:review`
- **تحویلی‌ها:** `ReviewScreen` با `FlashCard` چرخشی (Flip)، پشتیبانی از **یادآوری دوطرفه** (`DE→FA` و `FA→DE` — ایده #۱)، **حالت مرور شبانه‌ی ۵ دقیقه‌ای** (۵ کارت کلیدی — ایده #۵)، دکمه‌های گریدینگ، ثبت در `ReviewLog` و صفحه‌ی خلاصه‌ی پایان جلسه.
- **معیار پذیرش:** تکمیل چرخه‌ی MVP لایتنر (افزودن → مرور → ارتقا/بازگشت جعبه → ثبت آمار).

#### فاز ۷ — ارتقای موتور SRS به الگوریتم FSRS و حالت مرور هندزفری صوتی
- **ماژول‌ها:** `:core:leitner`، `:core:audio`، `:feature-share:review`
- **الهام از بنچمارک:** Anki (FSRS v5) + Pimsleur / MosaLingua (Hands-Free)
- **تحویلی‌ها:** پیاده‌سازی `FsrsScheduler` در `:core:leitner` با ذخیره‌ی Stability/Difficulty، سوئیچ انتخاب «لایتنر کلاسیک ۵ خانه / هوشمند FSRS» در تنظیمات جعبه، پیش‌نمایش فاصله‌ی بعدی روی دکمه‌های Again/Hard/Good/Easy + **حالت مرور صوتی هندزفری** (پخش خودکار کارت با مکث قابل‌تنظیم برای پیاده‌روی/رانندگی).
- **معیار پذیرش:** تست‌های ریاضی و شبیه‌سازی پایداری FSRS (~۱۰۰٪ پوشش) + اجرای روان مرور صوتی در پس‌زمینه.

#### فاز ۸ — کیف لغت (Word Bag) و حالت‌های مطالعه‌ی آزاد
- **ماژول‌ها:** `:feature-share:wordbag`
- **الهام از بنچمارک:** دیزاین واژه‌بان + Quizlet + زبان‌شناس
- **تحویلی‌ها:** `WordBagScreen` مطابق دیزاین (کارت شمارش بنفش، گرید ۲×۲ حالت‌های مطالعه: آزمون / مرور / مطالعه / تمرین بیشتر، دکمه‌ی «انتقال همه لغت‌ها به جعبه لایتنر»، کارت خالی dashed با fallback به `PRACTICE_POOL`) + حالت مطالعه‌ی کارت دوطرفه‌ی آزاد بدون تغییر جعبه‌ی لایتنر.
- **معیار پذیرش:** افزودن به کیف، مطالعه‌ی آزاد و انتقال بدون تکرار به لایتنر همراه با Toast.

#### فاز ۹ — موتور Drill، آزمون چهارمهارته‌ی کیف لغت و TTS پایه‌ی آلمانی
- **ماژول‌ها:** `:core:drill`، `:core:audio`، `:feature-share:exam`
- **تحویلی‌ها:** پیاده‌سازی `buildExam()` در `:core:drill` (۲ ترجمه MC + ۲ املا + ۲ شنیداری + ۲ جنسیت)، پیاده‌سازی `GermanTts` پایه‌ی `expect/actual` در `:core:audio`، صفحه‌ی `BagExamScreen` با ۴ تب مهارت، نوار پیشرفت ۶dp، بازخورد درست/غلط، ثبت خودکار خطا در `Mistake` و صفحه‌ی نتیجه‌ی conic (با تست دقیق گیت رندر `isDone`).
- **معیار پذیرش:** تست واحد ~۱۰۰٪ در `:core:drill` + تست Turbine روی `BagExamViewModel` + اجرای کامل آزمون با پخش صوت.

---

### گام کلان C — دیکشنری جامع رایگان آلمانی↔فارسی و موتور زبان‌شناسی (فاز ۱۰ تا ۱۴)

#### فاز ۱۰ — خط لوله‌ی ETL دیکشنری رایگان و ساخت دیتابیس آفلاین FTS5
- **ماژول‌ها:** `tools/dict-builder/`، `:core:database`، `:core:linguistics`
- **الهام از بنچمارک:** Kaikki/Wiktionary + FreeDict + WikDict + Wikidata CC0 + Tatoeba + OpenThesaurus/OdeNet + Goethe Wortlisten
- **تحویلی‌ها:** اسکریپت Python ETL برای دانلود، پاک‌سازی، نرمال‌سازی فارسی/آلمانی، ادغام داده‌های صرف و CEFR، تولید شاخص معکوس صرف و خروجی‌گیری `vajehban_dict_core.db.zst` (۲۵K+ واژه باندل) و `vajehban_dict_full.db.zst` (۱۲۰K+ واژه قابل دانلود) + تولید فایل `ATTRIBUTION.md`.
- **معیار پذیرش:** دیتابیس آفلاین ساخته‌شده با جستجوی FTS5 زیر ۲۰ms و پوشش کامل واژگان A1 تا B2 گوته.

#### فاز ۱۱ — تب دیکشنری و جستجوی هوشمند دوطرفه (`DE↔FA`)
- **ماژول‌ها:** `:feature-container:dictionary`، `:feature-share:dictionary`، `:core:linguistics`
- **الهام از بنچمارک:** بیاموز + FastDic + dict.cc
- **تحویلی‌ها:** صفحه‌ی `DictionaryScreen` با نوار جستجوی ۴۶dp، جستجوی زنده دوطرفه (آلمانی↔فارسی)، جستجوی بدون نیاز به اوملائوت (`ue→ü`, `ss→ß`)، **جستجوی معکوس فرم صرف‌شده** (`ging → gehen` با نمایش برچسب)، فیلتر سطح CEFR (A1–C2)، تاریخچه و نشان‌شده‌ها.
- **معیار پذیرش:** یافتن دقیق واژه در کمتر از ۵۰ms برای ورودی‌های فارسی، آلمانی، بدون اوملائوت و صرف‌شده.

#### فاز ۱۲ — صفحه‌ی جزئیات واژه و تلفظ انسانی Lingua Libre
- **ماژول‌ها:** `:feature-share:dictionary`، `:core:audio`
- **الهام از بنچمارک:** دیزاین واژه‌بان + بیاموز + Forvo + Duden
- **تحویلی‌ها:** صفحه‌ی جزئیات کامل لغت: عنوان ۲۶dp، آرتیکل رنگی (`der/die/das`)، جمع، تقسیم هجایی، IPA، پخش تلفظ انسانی **Lingua Libre** (با fallback به TTS و برچسب لهجه‌ی DE/AT/CH)، رتبه‌ی بسامد، معانی شماره‌دار فارسی، ریشه‌شناسی، مثال‌های سطح‌بندی‌شده با فیلتر سطح و دکمه‌های یک‌کلیکی «افزودن به لایتنر» و «افزودن به کیف».
- **معیار پذیرش:** تطابق کامل بصری با دیزاین دیکشنری + افزودن مستقیم واژه با تمام متادیتا به لایتنر.

#### فاز ۱۳ — جداول صرف کامل، مترادف/متضاد، هم‌آیندها و تجزیه‌ی کلمات مرکب
- **ماژول‌ها:** `:core:linguistics`، `:feature-share:dictionary`
- **الهام از بنچمارک:** Verbformen + OpenThesaurus/OdeNet + DWDS
- **تحویلی‌ها:** تب جداول صرف کامل فعل (Präsens, Präteritum, Perfekt, Plusquamperfekt, Futur, Konjunktiv I/II, Imperativ)، جدول صرف اسم و صفت در ۴ حالت دستوری، چیپ‌های کلیک‌پذیر مترادف/متضاد (`#EEF0FC`/`#FDEDED`)، بخش هم‌آیندهای پرتکرار (`Collocations`) و **تجزیه‌گر کلمات مرکب آلمانی (Compound Splitter)** برای واژگان ترکیبی طولانی.
- **معیار پذیرش:** تست واحد Compound Splitter روی ۲۰۰ کلمه‌ی مرکب + ناوبری بین واژگان از طریق چیپ مترادف/متضاد.

#### فاز ۱۴ — دیکشنری بافتی (جملات موازی) و پاپ‌آپ دیکشنری سراسری
- **ماژول‌ها:** `:feature-share:dictionary`، `:core:designsystem`
- **الهام از بنچمارک:** Reverso Context + Linguee + Tatoeba + YouGlish
- **تحویلی‌ها:** تب «در جملات واقعی» با جستجوی عبارتی روی بانک Tatoeba (با هایلایت کلمه در جمله و صوت)، قابلیت لمس روی هر واژه‌ی آلمانی در سراسر اپ برای بازشدن `WordPopupSheet` سریع (معنی، آرتیکل، تلفظ، افزودن یک‌کلیکی به لایتنر/کیف) + مدیریت دانلود بسته‌ی کامل دیکشنری آفلاین در تنظیمات.
- **معیار پذیرش:** عملکرد یکسان `WordPopupSheet` از داخل متون، دروس، تمرین‌ها و یادداشت‌ها.

---

### گام کلان D — موتور تمرین (۳۶+ تمرین)، گرامر تعاملی و بازی‌ها (فاز ۱۵ تا ۲۰)

#### فاز ۱۵ — هاب تمرین سریع (`practiceHub`) و موتور UI عمومی Drill
- **ماژول‌ها:** `:feature-share:practice`، `:core:drill`
- **تحویلی‌ها:** پیاده‌سازی `PracticeHubScreen` با گروه‌های رنگی `FEATURE_GROUPS`، و موتور عمومی `DrillScreen` برای انواع پایه‌ی `mc`، `flip`، `audioflip`، `cloze`، `arrange` و `speed` به‌همراه seed بانک‌های تمرین در `:core:database`.
- **معیار پذیرش:** اجرای روان همه‌ی انواع پایه‌ی درِیل از طریق هاب تمرین و ردیف «تمرین سریع» صفحه‌ی اصلی.

#### فاز ۱۶ — تمرین‌های تخصصی گرامر آلمانی (جنسیت، حروف اضافه، Kasus و پازل جمله)
- **ماژول‌ها:** `:feature-share:practice`، `:core:drill`، `:core:linguistics`
- **الهام از بنچمارک:** Seedlang + Der Die Das + Grammatisch + DeutschAkademie
- **تحویلی‌ها:** مربی اختصاصی جنسیت (`der/die/das` با رنگ ثابت و نمایش **قانون پایانه** هنگام خطا)، تمرین حروف اضافه و `Wechselpräpositionen` در بافت جمله، تمرین حالت‌های چهارگانه (`Nom/Akk/Dat/Gen`)، تمرین صرف فعل و پازل ساختار جمله (`Satzbausteine` با جایگاه فعل در جمله‌ی پایه و پیرو).
- **معیار پذیرش:** پوشش تمرین‌های تخصصی آلمانی با بازخورد قانونی (Cheat-Sheet کوتاه) برای هر خطا.

#### فاز ۱۷ — بازی‌های واژگان، سرعت، تصویر-واژه و اعداد/تاریخ
- **ماژول‌ها:** `:feature-share:practice`
- **الهام از بنچمارک:** Drops + Goethe Stadt der Wörter + Quizlet Match
- **تحویلی‌ها:** بازی تطبیق ستونی (`Match`)، بازی حافظه (`Memory`)، دیکته (`Dictation`)، حالت سرعتی ۶۰ ثانیه‌ای با ثبت رکورد (`Speed Run`)، **تطبیق تصویر-واژه بدون ترجمه** (ایده #۳۶) و تمرین تخصصی **اعداد، ساعت، قیمت و تاریخ آلمانی** (ایده #۳۳).
- **معیار پذیرش:** ثبت رکورد و امتیاز XP در تمام بازی‌ها و نبود افت فریم در انیمیشن‌ها.

#### فاز ۱۸ — کلینیک نقاط ضعف، کلوز بسامدی، خانواده‌ی کلمات و کدگذاری ذهنی
- **ماژول‌ها:** `:feature-share:practice`، `:feature-share:extras`
- **الهام از بنچمارک:** Clozemaster + SmarterGerman + Duolingo Mistakes Review
- **تحویلی‌ها:** صفحه‌ی `MistakesClinicScreen` (دسته‌بندی اشتباهات کاربر بر اساس جنسیت/املا/گرامر و تمرین هدفمند تا رفع خطا)، **تمرین کلوز بسامدی** (Top 500 تا Top 5000 بر پایه‌ی Tatoeba)، صفحه‌ی `WordFamiliesScreen` (کارت‌های هم‌ریشه مانند `arbeiten / Arbeit / Arbeiter`) و پشتیبانی از یادداشت تصویری/داستانی (`Mnemonic`) روی کارت‌ها.
- **معیار پذیرش:** حذف خودکار خطا از کلینیک پس از ۲ پاسخ درست پی‌درپی و ثبت بهبود در آمار.

#### فاز ۱۹ — بسته‌های موقعیتی مهاجرت و واژه/جمله‌ی روز
- **ماژول‌ها:** `:feature-share:extras`
- **الهام از بنچمارک:** Falou + deutsch.info + آلمانی با ما
- **تحویلی‌ها:** صفحه‌ی `SituationsScreen` شامل بسته‌های کاربردی مهاجرت و زندگی در آلمان/اتریش (خرید، پزشک و داروخانه، اداره‌ی مهاجرت `Ausländerbehörde`، ثبت‌نام محل سکونت `Anmeldung`، اجاره خانه، بانک، مصاحبه کاری و رستوران) با امکان افزودن کل بسته به کیف/لایتنر + صفحه‌ی `WordOfDayScreen` (لغت و جمله‌ی روز با صوت و تمرین).
- **معیار پذیرش:** حداقل ۱۲ بسته‌ی موقعیتی کامل و چرخش خودکار روزانه‌ی لغت/جمله‌ی روز.

#### فاز ۲۰ — موتور صوتی پیشرفته: ضبط صدا، شادوئینگ و تمرین فقط‌شنیداری
- **ماژول‌ها:** `:core:audio`، `:feature-share:practice`
- **الهام از بنچمارک:** Speechling + Glossika + Pimsleur + ایده #۸ و #۳۰
- **تحویلی‌ها:** ضبط صدا (`VoiceRecorder`) با نمایش موج صوتی زنده، حالت **شادوئینگ (`Shadowing`)** با پخش جمله‌ی بومی + ضبط هم‌زمان/پشت‌سرهم + مقایسه‌ی A/B، حالت **گوش کن و بچین (`listenArrange`)** و **کارت صوتی فقط‌شنیداری** (تغییر feature-flag خودکار برای Web/Desktop).
- **معیار پذیرش:** عملکرد بی‌نقص ضبط و پخش A/B روی Android و iOS بدون نشت منابع صوتی.

---

### گام کلان E — مسیر آموزش ساختاریافته، کتاب‌های مرجع و آزمون‌های رسمی (فاز ۲۱ تا ۲۵)

#### فاز ۲۱ — تب آموزش (`lessons`)، الفبا/آواشناسی و آزمون تعیین سطح اولیه
- **ماژول‌ها:** `:feature-container:lessons`، `:feature-share:lessons`
- **الهام از بنچمارک:** بیاموز + همیارزبان + دولینگو + BoldVoice
- **تحویلی‌ها:** صفحه‌ی `LessonsScreen` با نوار انتخاب مسیر (مسیر اصلی / الفبا / کتاب‌های مرجع / آزمون‌های رسمی)، نمایش واحدها و درس‌ها (✓ / ▶ / 🔒)، ماژول **الفبا و آواشناسی آلمانی** (اوملائوت‌ها، ترکیب‌های `ei/ie/eu/ch/sch/sp/st` با صوت و مثال) و آزمون تعیین سطح کلاسیک (بازکردن خودکار واحدهای متناسب با سطح کاربر).
- **معیار پذیرش:** تکمیل تعیین سطح و بازشدن صحیح قفل واحدها در دیتابیس.

#### فاز ۲۲ — موتور اجرای درس چندمرحله‌ای و کارت نکات گرامری
- **ماژول‌ها:** `:feature-share:lessons`
- **الهام از بنچمارک:** Babbel + LingoDeer + Mango Languages + Mondly
- **تحویلی‌ها:** صفحه‌ی `LessonExerciseScreen` با پشتیبانی از مراحل متنوع (معرفی واژه، کارت نکات گرامری پیش از درس، رنگ‌بندی اجزای جمله، کلیک روی فعل برای دیدن صرف سریع، دیالوگ تعاملی، شنیداری، جمله‌سازی و مکالمه)، خلاصه‌ی پایان درس، اهدای XP/سکه و پیشنهاد افزودن واژگان جدید درس به لایتنر.
- **معیار پذیرش:** اجرای کامل یک واحد نمونه از ابتدا تا بازشدن درس بعدی و ثبت پیشرفت.

#### فاز ۲۳ — سیلابس کامل سطوح A1 تا B2 و مسیرهای هدف‌محور
- **ماژول‌ها:** `:core:database` (seed/OTA)، `:feature-share:lessons`
- **الهام از بنچمارک:** DW Nicos Weg + VHS-Lernportal + کانون زبان
- **تحویلی‌ها:** طراحی ساختار محتوای استاندارد **CEFR** برای `A1.1, A1.2, A2.1, A2.2, B1.1, B1.2, B2` (منطبق بر واژگان گوته) + مسیرهای تخصصی کوتاه (آلمانی محیط کار `Beruf`، آلمانی دانشگاه و سفر).
- **معیار پذیرش:** بارگذاری سریع و ساختاریافته‌ی همه‌ی سطوح با امکان دانلود آفلاین هر سطح.

#### فاز ۲۴ — واژگان و همراه کتاب‌های مرجع آلمانی در ایران
- **ماژول‌ها:** `:feature-share:lessons`، `:feature-share:library`
- **الهام از بنچمارک:** بیاموز + DeutschAkademie
- **تحویلی‌ها:** بخش اختصاصی واژگان و تمرین‌های درس‌به‌درسِ کتاب‌های مرجع بازار ایران (*Starten Wir A1–B1*، *Menschen A1–B1*، *Schritte Plus Neu*، *Sicher! B1+–C1*) — شامل فلش‌کارت، مطالعه‌ی فصل، کوییز پایان فصل و انتقال یک‌کلیکی فصل به کیف لغت یا لایتنر.
- **معیار پذیرش:** ساختار کامل کتاب ← فصل ← مطالعه/کوییز/افزودن به لایتنر مطابق دیزاین `bookDetail/bookStudy/bookQuiz`.

#### فاز ۲۵ — شبیه‌ساز آزمون‌های رسمی آلمان (Goethe / Telc / ÖSD / TestDaF / شهروندی)
- **ماژول‌ها:** `:feature-share:lessons`، `:feature-share:exam`
- **الهام از بنچمارک:** Goethe-Institut + Telc Deutsch-Box + Einbürgerungstest
- **تحویلی‌ها:** ماژول آزمون‌های استاندارد با زمان‌سنج واقعی برای بخش‌های `Lesen` و `Hören` (A1–B2)، کارنامه‌ی درصد قبولی (حداقل ۶۰٪) و بانک کامل **۳۱۰ سؤال رسمی آزمون شهروندی آلمان (`Leben in Deutschland / Einbürgerungstest`)** با ترجمه و توضیح فارسی.
- **معیار پذیرش:** اجرای آزمون زمان‌دار کامل با ذخیره و نمایش تاریخچه‌ی نمرات هر آزمون.

---

### گام کلان F — کتابخانه‌ی غوطه‌وری رسانه‌ای و یادداشت هوشمند (فاز ۲۶ تا ۳۱)

#### فاز ۲۶ — تب کتابخانه (`library`) و کتابخانه‌ی جامع گرامر فارسی-آلمانی
- **ماژول‌ها:** `:feature-container:library`، `:feature-share:library`
- **الهام از بنچمارک:** بیاموز + DeutschAkademie + Grammatisch
- **تحویلی‌ها:** صفحه‌ی `LibraryScreen` دقیقاً با **گرید ۲ ستونه‌ی ۸ دسته‌ی رنگی دیزاین** + بخش جامع **گرامر آلمانی به فارسی** (سطح‌بندی A1–C1، جستجو در مباحث، جداول خلاصه، مثال‌های رنگی و دکمه‌ی «تمرین این مبحث» متصل به Drill Engine).
- **معیار پذیرش:** تطابق ۱۰۰٪ گرید ۸ دسته با هندآف + حداقل ۶۰ درس‌نامه‌ی ساختاریافته‌ی گرامر.

#### فاز ۲۷ — خواننده‌ی تعاملی متون تدریجی (`Graded Readers`) با سیستم ۴ رنگ تسلط
- **ماژول‌ها:** `:feature-share:library`، `:feature-share:extras`
- **الهام از بنچمارک:** LingQ + Readlang + EWA
- **تحویلی‌ها:** `ReadingDetailScreen` با توکنایز دقیق متن آلمانی، کلیک روی تک‌واژه یا **انتخاب عبارت چندکلمه‌ای** برای `WordPopupSheet`، رنگ‌بندی ۴ وضعیت تسلط (`جدید / آشنا / در حال یادگیری / مسلط` ذخیره در `KnownLexeme`)، آمار تعداد کلمات خوانده‌شده، حالت کلوز درون متن و فیلتر سطح A1–C1.
- **معیار پذیرش:** به‌روزرسانی آنی رنگ تمام تکرارهای یک کلمه در متن پس از تغییر وضعیت تسلط آن.

#### فاز ۲۸ — مطالعه‌ی دوزبانه با کارائوکه صوتی و ایمپورت کتاب/متن کاربر
- **ماژول‌ها:** `:feature-share:library`، `:core:storage`
- **الهام از بنچمارک:** Beelinguapp + زبان‌شناس + Readlang
- **تحویلی‌ها:** سوییچ حالت **متن دوزبانه‌ی موازی/خط‌به‌خط (آلمانی + فارسی)** همراه با پخش صوت و هایلایت همگام جمله (کارائوکه) + قابلیت **ایمپورت فایل متنی / EPUB / متن کپی‌شده‌ی دلخواه کاربر** به کتابخانه‌ی شخصی با همان امکانات کلیک دیکشنری و ۴ رنگ تسلط.
- **معیار پذیرش:** ایمپورت موفق فایل `.txt`/`.epub` و مطالعه‌ی تعاملی آفلاین آن.

#### فاز ۲۹ — پادکست‌های آموزشی و اخبار آهسته‌ی آلمانی
- **ماژول‌ها:** `:feature-share:library`، `:core:audio`
- **الهام از بنچمارک:** DW Top-Thema + Slow German + Nachrichtenleicht + Coffee Break German
- **تحویلی‌ها:** بخش پادکست و اخبار ساده درون دسته‌ی «شنیداری و آهنگ» با پخش‌کننده‌ی حرفه‌ای (سرعت `0.5x–1.5x`، عقب/جلو ۵ ثانیه، تکرار حلقه‌ای A-B روی هر جمله)، متن همگام کلیک‌پذیر، واژه‌نامه‌ی کلیدی اپیزود، دیکته‌ی کلیپ و دانلود آفلاین.
- **معیار پذیرش:** همگام‌سازی روان متن و صدا با اسکرول خودکار و حلقه‌ی تکرار بدون لگ.

#### فاز ۳۰ — موسیقی آموزشی (بازی لیریک) و ویدیو با زیرنویس دوزبانه‌ی کلیک‌پذیر
- **ماژول‌ها:** `:feature-share:library`
- **الهام از بنچمارک:** LyricsTraining + LingoPie + Language Reactor + بیاموز + Migaku
- **تحویلی‌ها:** صفحه‌ی `SongDetailScreen` با متن دوزبانه خط‌به‌خط و **حالت بازی جای‌خالی لیریک** هم‌زمان با پخش آهنگ + صفحه‌ی `VideoPlayerScreen` با **زیرنویس دوزبانه‌ی کلیک‌پذیر**، فیلتر هایلایت لغات سطح کاربر، توقف خودکار هنگام کلیک روی واژه، استخراج کارت همراه با جمله‌ی ویدیو و کوییز پایان ویدیو.
- **معیار پذیرش:** استخراج مستقیم کارت از زیرنویس ویدیو و متن آهنگ با حفظ جمله‌ی بافتی.

#### فاز ۳۱ — یادداشت‌برداری هوشمند متصل به فلش‌کارت
- **ماژول‌ها:** `:feature-share:notes`
- **الهام از بنچمارک:** دیزاین واژه‌بان + RemNote
- **تحویلی‌ها:** صفحه‌ی `NotesScreen` مطابق دیزاین (فرم ساخت/ویرایش، لیست کارت‌های یادداشت، حذف و حالت خالی dashed) + اتصال یادداشت به لغات/دروس، برچسب‌گذاری، جستجو و دکمه‌ی **«تبدیل به فلش‌کارت لایتنر»** برای بخش‌های انتخاب‌شده از یادداشت.
- **معیار پذیرش:** CRUD کامل یادداشت و تبدیل مستقیم جفت `آلمانی :: فارسی` در یادداشت به کارت لایتنر.

---

### گام کلان G — هوش مصنوعی جامع برای آموزش و یادگیری (فاز ۳۲ تا ۳۸)

#### فاز ۳۲ — زیرساخت هوش مصنوعی (پراکسی سرور، SSE Streaming، کش و سهمیه)
- **ماژول‌ها:** `:server`، `:core:network`، `:core:data`، `:feature-share:ai-chat`
- **تحویلی‌ها:** پیاده‌سازی `AiProxyRoutes` در `:server` (مسیریابی چندمدلی، مدیریت امن کلیدها، سهمیه‌ی رایگان/Pro، کش سمت سرور)، پیاده‌سازی `AiStreamService` با SSE Streaming در `:core:network`، کش آفلاین `AiResponseCache` در SQLDelight و اسکلت UI چت AI.
- **معیار پذیرش:** دریافت پاسخ استریم کلمه‌به‌کلمه، نمایش وضعیت سهمیه و مدیریت محترمانه‌ی حالت آفلاین.

#### فاز ۳۳ — هم‌صحبت نقش‌محور صوتی و متنی (`AI Roleplay`)
- **ماژول‌ها:** `:feature-share:ai-chat`، `:core:audio`
- **الهام از بنچمارک:** Speak + Praktika + Univerbal + Gliglish + Duolingo Roleplay
- **تحویلی‌ها:** کتابخانه‌ی ۳۰+ سناریوی نقش‌آفرینی (اداره، پزشک، مصاحبه، رستوران، سفر، مناظره B2)، چک‌لیست ۳ هدف در هر سناریو، ورودی متنی و صوتی (STT آلمانی)، پاسخ صوتی TTS با سرعت قابل‌تنظیم، دکمه‌ی **«پیشنهاد پاسخ (Hint)»** و ترجمه‌ی فوری برای مبتدی‌ها و گزارش خطاها و نمره در پایان مکالمه.
- **معیار پذیرش:** اجرای کامل یک گفتگوی صوتی/متنی تا تکمیل هر ۳ هدف سناریو و ذخیره‌ی تاریخچه‌ی گفتگو.

#### فاز ۳۴ — مربی «توضیح اشتباه در لحظه» و تحلیل‌گر بافتی جمله
- **ماژول‌ها:** `:feature-share:ai-chat`، `:feature-share:exam`، `:feature-share:lessons`، `:feature-share:library`
- **الهام از بنچمارک:** Duolingo Max (Explain My Answer) + Mango + HiNative
- **تحویلی‌ها:** دکمه‌ی «چرا غلط شد؟ ✨» روی تمام پاسخ‌های نادرست در آزمون، تمرین‌ها و کلینیک خطاها با توضیح دقیق فارسی و لینک به درس‌نامه‌ی گرامر مرتبط + ابزار **«تحلیل ساختار جمله و اصطلاحات»** با لمس طولانی روی هر جمله در متون و ویدیوها (نمایش رنگی فاعل/فعل/مفعول/جمله‌ی پیرو و تفاوت با مترادف‌ها).
- **معیار پذیرش:** دریافت توضیح ساختاریافته و کش‌شدن پاسخ برای خطاهای پرتکرار.

#### فاز ۳۵ — مربی هوشمند تلفظ واج‌به‌واج و ارزیاب چالش گفتاری
- **ماژول‌ها:** `:feature-share:ai-chat`، `:feature-share:practice`، `:core:audio`
- **الهام از بنچمارک:** ELSA Speak + BoldVoice + ایده #۷ و #۹
- **تحویلی‌ها:** ارسال صوت ضبط‌شده‌ی کاربر به سرویس تحلیل تلفظ آلمانی، نمایش امتیاز کل + **رنگ‌بندی کلمه‌به‌کلمه/واج‌به‌واج** با تمرکز بر نقاط ضعف فارسی‌زبانان (`ä/ö/ü/ch/r`) و نکته‌ی اصلاحی به فارسی + اجرای **چالش توصیف تصویر ۳۰ ثانیه‌ای** با نمره‌ی روانی، واژگان و گرامر.
- **معیار پذیرش:** دریافت امتیاز و نکات اصلاحی در زیر ۳ ثانیه و ثبت در پروفایل مهارت `Speaking`.

#### فاز ۳۶ — مربی نگارش و تصحیح متون آلمانی (`AI Writing Coach`)
- **ماژول‌ها:** `:feature-share:ai-chat`، `:core:linguistics`
- **الهام از بنچمارک:** LanguageTool + DeepL Write + Grammarly + Tandem
- **تحویلی‌ها:** صفحه‌ی `AiWritingCoachScreen` برای تمرین نوشتن ایمیل، نامه (`Brief`)، انشا و جمله‌سازی روزانه (ایده #۶)؛ نمایش اصلاح خط‌به‌خط (قرمز خط‌خورده → سبز اصلاح‌شده)، توضیح فارسی هر خطا، نشانگر لحن رسمی/دوستانه (`Sie` vs `du`)، پیشنهاد نسخه‌ی بومی‌تر + fallback بررسی قواعد پایه در حالت آفلاین.
- **معیار پذیرش:** تصحیح ساختاریافته‌ی متن و امکان ذخیره‌ی اشتباهات پرتکرار نگارشی در `Mistake`.

#### فاز ۳۷ — تولیدکننده‌ی محتوای شخصی‌سازی‌شده با AI (قصه‌ساز، Mnemonic، غنی‌ساز و تمرین خطا)
- **ماژول‌ها:** `:feature-share:ai-chat`، `:feature-share:addword`، `:feature-share:library`، `:feature-share:practice`
- **الهام از بنچمارک:** Langotalk + ایده‌های #۴، #۲۵ و #۲۶
- **تحویلی‌ها:** ۱) **قصه‌ساز هوشمند**: ساخت داستان در سطح کاربر با ۱۰–۱۵ لغت موعددار لایتنر و بازکردن مستقیم آن در خواننده‌ی تعاملی؛ ۲) دکمه‌ی **تکمیل خودکار با AI** در صفحه‌ی افزودن لغت (مثال، هم‌آیند، مترادف، Mnemonic فارسی)؛ ۳) **مولد تمرین اختصاصی نقاط ضعف** بر اساس تحلیل خطاهای هفته.
- **معیار پذیرش:** ساخت و اجرای داستان شخصی‌سازی‌شده با هایلایت دقیق واژگان لایتنر کاربر.

#### فاز ۳۸ — اسکنر هوشمند OCR کتاب/متن، تعیین سطح تطبیقی AI و شبیه‌ساز آزمون گوته/تلک
- **ماژول‌ها:** `:feature-share:ai-chat`، `:feature-share:addword`، `:feature-share:lessons`
- **الهام از بنچمارک:** FastDic (دوربین) + Migaku + Goethe/Telc Sprechen/Schreiben
- **تحویلی‌ها:** صفحه‌ی `AiScannerScreen` (عکسبرداری از صفحه‌ی کتاب یا آپلود PDF/متن → استخراج فهرست لغات آلمانی با آرتیکل و ترجمه‌ی فارسی و تیک‌زدن برای افزودن یک‌جا به کیف/لایتنر)، آزمون تعیین سطح تطبیقی AI و شبیه‌ساز کامل **Sprechen** و **Schreiben** آزمون‌های گوته/تلک با نمره‌دهی بر اساس روبریک رسمی.
- **معیار پذیرش:** استخراج دقیق واژگان از عکس یک صفحه‌ی کتاب *Menschen/Starten Wir* و افزودن به کیف لغت در زیر ۵ ثانیه.

---

### گام کلان H — گیمیفیکیشن، آمار پیشرفته و ابعاد اجتماعی (فاز ۳۹ تا ۴۲)

#### فاز ۳۹ — موتور گیمیفیکیشن کامل (استریک، یخ‌شکن، مأموریت‌ها و فروشگاه سکه)
- **ماژول‌ها:** `:feature-share:gamification`
- **الهام از بنچمارک:** دولینگو
- **تحویلی‌ها:** منطق کامل استریک روزانه + **یخ‌شکن استریک (Streak Freeze)**، سیستم سکه و فروشگاه درون‌اپ (خرید Freeze، تمدید قلب، بازکردن بسته‌های ویژه)، سیستم **قلب/جان (اختیاری در تنظیمات)**، و **مأموریت‌های روزانه و ماهانه (Daily/Monthly Quests)** با نوار پیشرفت.
- **معیار پذیرش:** تست واحد منطق استریک در عبور از نیمه‌شب (Timezone-safe) و مصرف صحیح Streak Freeze.

#### فاز ۴۰ — داشبورد آمار پیشرفته، تقویم حرارتی، نقشه‌ی ۴ مهارت و گزارش هفتگی
- **ماژول‌ها:** `:feature-share:stats`
- **الهام از بنچمارک:** دولینگو + WordUp + Transparent Language + ایده‌های #۲۳، #۲۹ و #۳۵
- **تحویلی‌ها:** نمودار میله‌ای ۷ روزه مطابق دیزاین، **تقویم حرارتی سالانه (Activity Heatmap)** با تاریخ جلالی/میلادی، **نقشه‌ی مهارت‌ها (`SkillMapScreen`)** با نمودار راداری ۴ مهارت + گرامر + واژگان، نقشه‌ی حرارتی تسلط موضوعی، تخمین دایره‌ی واژگان شناخته‌شده و **گزارش هوشمند هفتگی** (خلاصه و پیشنهاد تمرین هفته‌ی بعد).
- **معیار پذیرش:** محاسبه‌ی دقیق تمام شاخص‌ها از `ReviewLog` و `DailyStats` بدون افت عملکرد.

#### فاز ۴۱ — لیگ‌های هفتگی، چالش دوستانه و تالار رفع اشکال / تصحیح همتا
- **ماژول‌ها:** `:feature-share:gamification`، `:feature-share:community`، `:server`
- **الهام از بنچمارک:** دولینگو (Leagues & Friend Quests) + Busuu + زبان‌شناس + HiNative
- **تحویلی‌ها:** سیستم لیگ‌های هفتگی با منطقه‌ی صعود و سقوط (نسخه‌ی لوکال + همگام با سرور)، افزودن دوست و **چالش دونفره‌ی هفتگی** + ماژول اختیاری **تالار رفع اشکال و تصحیح جمله** با سیستم گزارش محتوای نامناسب و امتیاز کمک به دیگران.
- **معیار پذیرش:** به‌روزرسانی صحیح رتبه‌بندی لیگ و ارسال/دریافت تصحیح جمله با فرمت خط‌خورده/سبز.

#### فاز ۴۲ — تکمیل نهایی صفحه‌ی پروفایل/خانه، هدف تطبیقی، نشان‌ها و تنظیمات جامع
- **ماژول‌ها:** `:feature-container:home`، `:feature-share:settings`
- **تحویلی‌ها:** تکمیل پیکسل‌به‌پیکسل `HomeScreen` با همه‌ی ویجت‌های واقعی (بدون هیچ placeholder)، **هدف روزانه‌ی تطبیقی** (پیشنهاد هوشمند افزایش/کاهش هدف بر اساس روند هفته — ایده #۲۰)، سیستم کامل نشان‌ها (`Achievements`) و صفحه‌ی `SettingsScreen` (مدیریت SRS، هدف روزانه، قلب، صدا، دانلودهای آفلاین، منابع/لایسنس‌ها و مدیریت حساب).
- **معیار پذیرش:** بررسی تطابق کامل `HomeScreen` و `SettingsScreen` با هندآف روی سایزهای مختلف نمایشگر.

---

### گام کلان I — بک‌اند، احراز هویت، دوره‌ها، سینک و پشتیبان‌گیری (فاز ۴۳ تا ۴۶)

#### فاز ۴۳ — Onboarding، احراز هویت کامل و حالت مهمان آفلاین
- **ماژول‌ها:** `:feature-container:onboarding`، `:server`
- **تحویلی‌ها:** صفحات `Welcome`، `Login` و `Register` دقیقاً مطابق دیزاین (اعتبارسنجی فیلدها، دکمه‌ی غیرفعال `#C9C8D1`، ورود با ایمیل، شماره موبایل/OTP، گوگل و اپل)، جریان انتخاب هدف و سطح (Goal Setup) + **حالت شروع فوری بدون ثبت‌نام (Guest Mode)** با امکان تبدیل به حساب دائمی بدون ازدست‌رفتن پیشرفت.
- **معیار پذیرش:** تست جریان کامل Guest ← Sign Up ← Merge داده‌های لوکال بدون تکرار یا ازدست‌رفتن لغات.

#### فاز ۴۴ — همگام‌سازی آفلاین-محور (`sync`) و پشتیبان‌گیری / ایمپورت-اکسپورت (`.apkg`/JSON/CSV)
- **ماژول‌ها:** `:feature-share:sync`، `:feature-share:backup-export`، `:server`
- **الهام از بنچمارک:** Anki (`.apkg`) + FinTrack Sync + جی‌فایو
- **تحویلی‌ها:** همگام‌سازی افزایشی دوطرفه در `:server` و `:feature-share:sync` با رفع تعارض و تاریخچه‌ی سینک (`SyncHistory`) + خروجی و ورودی کامل فایل‌های **JSON، CSV و دک‌های Anki (`.apkg`)** برای لغات، یادداشت‌ها و پیشرفت لایتنر.
- **معیار پذیرش:** ایمپورت موفق یک دک واقعی `.apkg` آلمانی به کیف لغت/لایتنر و سینک بدون تداخل بین دو دستگاه.

#### فاز ۴۵ — تب دوره‌ها (`courses`)، پرداخت ایرانی/IAP، اشتراک Pro و دانلود آفلاین
- **ماژول‌ها:** `:feature-container:courses`، `:feature-share:courses`، `:server`
- **الهام از بنچمارک:** دیزاین واژه‌بان + مکتب‌خونه + فرادرس
- **تحویلی‌ها:** صفحه‌ی `CoursesScreen` («دوره‌های من» + «همه دوره‌ها» با کاور گرادیان)، `CourseDetailScreen` (سرفصل‌ها، پیش‌نمایش رایگان، آزمون پایان دوره و گواهی)، `CheckoutScreen` (درگاه‌های زرین‌پال/سامان/ملت + IAP گوگل/اپل/کافه‌بازار/مایکت)، مدیریت **اشتراک Pro** و دانلود امن آفلاین ویدیوها و جزوه‌های PDF.
- **معیار پذیرش:** چرخه‌ی کامل خرید آزمایشی (Sandbox)، بازشدن سرفصل‌ها و پخش آفلاین ویدیو/PDF دوره.

#### فاز ۴۶ — تحویل محتوای پویا (OTA CMS) و ماژول اختیاری کلاس زنده/معلم
- **ماژول‌ها:** `:server`، `:core:network`، `:feature-share:courses`
- **الهام از بنچمارک:** تیکا + اتِیچر + Chatterbug
- **تحویلی‌ها:** سیستم نسخه‌گذاری محتوای OTA در `:server` برای انتشار بی‌دردسر داستان‌های جدید، اخبار هفتگی، بسته‌های لغت، آپدیت دیکشنری و دوره‌ها با کش محلی + ماژول اختیاری «کلاس زنده / رزرو مشاوره و معلم آلمانی» (قابل فعال‌سازی با Feature Flag).
- **معیار پذیرش:** دریافت محتوای جدید از سرور و نمایش در کتابخانه بدون نیاز به آپدیت اپلیکیشن.

---

### گام کلان J — تجربه‌ی بومی پلتفرم‌ها، پرداخت فنی و انتشار ۱.۰ (فاز ۴۷ تا ۵۰)

#### فاز ۴۷ — یادآور هوشمند، ویجت‌های صفحه‌ی اصلی و Quick-Add سیستم‌عامل
- **ماژول‌ها:** `:feature-share:notifications`، `:app` (و iOS WidgetKit)
- **الهام از بنچمارک:** دولینگو + ایده #۲۱
- **تحویلی‌ها:** زمان‌بندی هوشمند نوتیفیکیشن مرور لایتنر و حفظ استریک بر اساس **ساعت فعالیت معمول کاربر** (الگوی `NotificationScheduler`؛ no-op روی Web/Desktop)، ویجت‌های صفحه‌ی اصلی (کلمه‌ی روز، شمارنده‌ی مرورهای لایتنر، استریک) و قابلیت **Share-to-Vajehban** (انتخاب هر کلمه‌ی آلمانی در مرورگر/تلگرام ← جستجوی آنی یا افزودن به کیف لغت).
- **معیار پذیرش:** نمایش صحیح ویجت‌ها و عملکرد نوتیفیکیشن محلی روی Android و iOS.

#### فاز ۴۸ — تم تیره، انیمیشن‌ها، تصاویر واقعی و دسترس‌پذیری
- **ماژول‌ها:** `:core:designsystem` و همه‌ی فیچرها
- **الهام از بنچمارک:** Promova (Accessibility) + هندآف دیزاین
- **تحویلی‌ها:** پالت **تم تیره (Dark Theme)** هماهنگ با `#4F46E5`، جایگزینی همه‌ی placeholderهای راه‌راه با تصویرسازی‌های برداری/بهینه و آیکون‌ست یکپارچه، میکروانیمیشن‌های جشن پایان درس/ارتقای جعبه/استریک و **تنظیمات دسترس‌پذیری** (مقیاس فونت، کنتراست بالا، کاهش حرکت، حالت خوانش آسان).
- **معیار پذیرش:** ممیزی بصری کل صفحات در هر دو تم روشن و تیره با کنتراست استاندارد WCAG AA.

#### فاز ۴۹ — بهینه‌سازی عملکرد، تست سرتاسری و ممیزی امنیتی
- **ماژول‌ها:** کل پروژه
- **تحویلی‌ها:** پیاده‌سازی Paging روی لیست‌های بزرگ (دیکشنری، لغات، تاریخچه — الگوی `PageRequest`)، بهینه‌سازی زمان راه‌اندازی (Cold Start)، کاهش حجم نهایی اپ (R8/ProGuard + فشرده‌سازی `zstd` دیکشنری)، تکمیل Compose UI Smoke Tests (جریان‌های حیاتی لایتنر، آزمون، دیکشنری، درس و خرید) و ممیزی امنیتی (ذخیره‌ی امن توکن، Certificate Pinning اختیاری، جلوگیری از افشای کلید AI).
- **معیار پذیرش:** صفر کرش در تست‌های اسموک، Cold Start زیر ۱.۵ ثانیه روی دستگاه میان‌رده، پوشش تست بالا در لایه‌های هسته.

#### فاز ۵۰ — پرداخت نهایی ۴ پلتفرم، پایش و انتشار نسخه‌ی ۱.۰
- **ماژول‌ها:** `:app`، `:composeApp`، `:server`، مستندات انتشار
- **تحویلی‌ها:** تست و تنظیم نهایی ریسپانسیو روی **Android، iOS (XCFramework)، Desktop (JVM) و Web (JS/IndexedDB)**، اتصال گزارش خطای حریم‌محور (Crash Reporting)، آماده‌سازی اسکرین‌شات‌ها، متن معرفی و انطباق قوانین استورها (**کافه‌بازار، مایکت، Google Play، App Store**) و انتشار رسمی **Vajehban v1.0** + تگ Git و چک‌لیست پشتیبانی پس از انتشار.
- **معیار پذیرش:** بیلد Release امضاشده روی پلتفرم‌های هدف و انتشار نسخه‌ی پایدار ۱.۰.

---

## ۱۶. استراتژی تست و تضمین کیفیت

| لایه | نوع تست | پوشش هدف |
|---|---|---|
| `:core:leitner` (5-Box + FSRS) | Unit (`commonTest`) | **~۱۰۰٪** — بحرانی‌ترین منطق حافظه |
| `:core:drill` (آزمون + ۳۶ تمرین) | Unit (`commonTest`) | **~۱۰۰٪** |
| `:core:linguistics` (نرمال‌سازی + Compound Splitter + قواعد) | Unit (`commonTest`) | **~۹۵٪+** |
| `:core:domain` UseCases | Unit با Fake Repository | بالا (>۸۵٪) |
| `:core:data` mappers & AI Cache | Unit | بالا (>۸۵٪) |
| `:core:database` (کاربر + FTS5 دیکشنری) | Integration با درایور in-memory JVM | کل کوئری‌ها و مایگریشن‌ها |
| ViewModelها | Unit با Turbine (State/Effect + گیت `isDone` آزمون) | تمام جریان‌های اصلی |
| `:server` (Sync, Auth, AI Proxy) | Ktor `testApplication` | کل endpointهای کلیدی |
| UI | Compose UI Test (Smoke: لایتنر، آزمون، دیکشنری، درس، خواننده) | مسیرهای حیاتی |

---

## ۱۷. قراردادهای توسعه

(مطابق [`AGENTS.md`](../AGENTS.md) و الگوی FinTrack)

- نام صفحه: `[Name]Screen.kt`؛ ViewModel: `[Name]ViewModel.kt`؛ Intent/State/Effect در همان فایل ViewModel.
- پکیج‌ها: `com.kazemieh.vajehban.<module>`.
- هر فیچر: `ui/<subfeature>/` + `di/`.
- Repository: اینترفیس در `:core:domain`، پیاده‌سازی `[Name]RepositoryImpl` در `:core:data`.
- UseCase: تک‌مسئولیتی با `operator fun invoke`؛ تجمیع در `[Domain]UseCaseGroup`.
- رشته‌ها: فقط `compose-resources` + `UiText`؛ اعداد فارسی با `toFa()`؛ متون آلمانی با `BidiText`.
- کامیت‌ها: کوچک، فازمحور، پیام توصیفی؛ برنچ‌ها: `feature/phase-<N>-<name>` ← merge به `develop`.

---

## ۱۸. ریسک‌ها و نکات فنی پلتفرمی

| ریسک | راهکار مهندسی |
|---|---|
| تفاوت کیفیت TTS آلمانی بین Android / iOS / Desktop / Web | اولویت پخش تلفظ انسانی **Lingua Libre** + اینترفیس `GermanTts` + کش فایل‌های TTS سرور برای جملات پرتکرار |
| محدودیت ضبط صدا و OCR دوربین روی Web/Desktop | Feature-Flag پلتفرمی؛ روی Android/iOS کامل فعال و روی Web/Desktop ورودی متن/آپلود فایل جایگزین می‌شود |
| حجم دیتابیس دیکشنری آفلاین در فایل نصبی | تفکیک به `core.db.zst` (~۱۵MB باندل) و `full.db.zst` (~۵۰MB دانلود اختیاری درون اپ) + FTS5 فشرده |
| ریسک حقوقی دیتای دیکشنری | استفاده‌ی مطلق از منابع آزاد (CC BY-SA / CC BY / CC0 / LGPL) و درج صفحه‌ی `Attribution`؛ پرهیز کامل از اسکرپ منابع اختصاصی |
| هزینه‌ی توکن AI و قطعی/محدودیت اینترنت در ایران | پراکسی `:server` با مدل‌مسیریابی چندلایه، کش مشترک پاسخ‌ها در سرور و SQLDelight، سهمیه‌بندی Free/Pro و fallback آفلاین (قواعد LanguageTool + داده‌های محلی) |
| درایور SQLDelight روی Web (JS) | الگوی فین‌ترک: `web-worker-driver` + IndexedDB با کش سبک‌تر دیکشنری در نسخه وب |
| پیچیدگی متن دوجهته (فارسی RTL + آلمانی LTR) | کامپوننت `BidiText` از فاز ۱ و تست بصری زودهنگام روی جملات ترکیبی و نسبت‌ها |
| پرداخت درون‌برنامه‌ای در بازار ایران و بین‌المللی | لایه‌ی انتزاعی `BillingGateway`: زرین‌پال/سامان/ملت + کافه‌بازار/مایکت برای ایران و Google Play/App Store برای انتشار بین‌المللی |
| هم‌زمانی سینک و ویرایش آفلاین روی چند دستگاه | `deletedAt` + `updatedAt` + استراتژی Last-Write-Wins برای موجودیت‌ها و Append-Only برای `ReviewLog` |

---

## پیوست — چک‌لیست شروع (فاز ۰)

- [ ] تنظیم `gradle/libs.versions.toml` با نسخه‌های هماهنگ KMP 2.3.x / Compose 1.10.x / Koin 4.x / SQLDelight 2.x / Ktor 3.x
- [ ] ساخت ساختار ماژول‌ها طبق بخش ۴ و اطمینان از بیلد سبز روی ۴ تارگت
- [ ] پیاده‌سازی توکن‌های بخش ۱۳ در `:core:designsystem` + باندل فونت `Vazirmatn` + `BidiText` + `toFa()`
- [ ] راه‌اندازی CI (بیلد اندروید + اجرای تست‌های `commonTest`)
- [ ] باز کردن [`واژهبان.dc.html`](design/design_handoff_vazheban/واژهبان.dc.html) در مرورگر به‌عنوان مرجع زنده در کنار [`BENCHMARK_REPORT.md`](BENCHMARK_REPORT.md) هنگام پیاده‌سازی هر فاز
