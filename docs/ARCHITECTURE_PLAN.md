# واژه‌بان (Vajehban) — سند معماری و پلن جامع پیاده‌سازی

> اپلیکیشن یادگیری زبان آلمانی با سیستم لایتنر — **Kotlin Multiplatform + Compose Multiplatform**
>
> این سند بر اساس دو منبع نوشته شده است:
> 1. **دیزاین کامل محصول** در [`docs/design/design_handoff_vazheban/`](design/design_handoff_vazheban/README.md) (پروتوتایپ hifi + توکن‌ها + رفتار همه‌ی صفحات)
> 2. **تحلیل معماری پروژه‌ی FinTrack** — همان الگوها، قراردادها و ساختار ماژولار، بازطراحی‌شده برای دامنه‌ی «آموزش زبان»

---

## فهرست

1. [معرفی و اهداف](#۱-معرفی-و-اهداف)
2. [پشته‌ی فنی (Tech Stack)](#۲-پشتهی-فنی-tech-stack)
3. [پلتفرم‌های هدف](#۳-پلتفرمهای-هدف)
4. [نقشه‌ی ماژول‌ها](#۴-نقشهی-ماژولها)
5. [جهت وابستگی‌ها (Dependency Flow)](#۵-جهت-وابستگیها-dependency-flow)
6. [الگوی MVI — پروتکل سخت‌گیرانه](#۶-الگوی-mvi--پروتکل-سختگیرانه)
7. [مدل داده و طرح دیتابیس](#۷-مدل-داده-و-طرح-دیتابیس)
8. [موتور لایتنر و تمرین (Drill Engine)](#۸-موتور-لایتنر-و-تمرین-drill-engine)
9. [ناوبری (Navigation)](#۹-ناوبری-navigation)
10. [تزریق وابستگی (DI)](#۱۰-تزریق-وابستگی-di)
11. [دیزاین‌سیستم و توکن‌های طراحی](#۱۱-دیزاینسیستم-و-توکنهای-طراحی)
12. [بک‌اند و همگام‌سازی (Sync)](#۱۲-بکاند-و-همگامسازی-sync)
13. [نقشه‌ی راه پیاده‌سازی — فاز به فاز](#۱۳-نقشهی-راه-پیادهسازی--فاز-به-فاز)
14. [استراتژی تست](#۱۴-استراتژی-تست)
15. [قراردادهای توسعه](#۱۵-قراردادهای-توسعه)
16. [ریسک‌ها و نکات فنی پلتفرمی](#۱۶-ریسکها-و-نکات-فنی-پلتفرمی)

---

## ۱. معرفی و اهداف

**واژه‌بان** یک اپ یادگیری زبان آلمانی است (رابط فارسی/RTL، محتوای آلمانی LTR داخل `bdi`). طبق دیزاین، هسته‌ی محصول:

- **جعبه‌ی لایتنر ۵ خانه‌ای**: تکرار فاصله‌دار؛ پاسخ درست → جعبه‌ی بالاتر، غلط → بازگشت به جعبه‌ی ۱
- **کیف لغت (Word Bag)**: لغات جمع‌آوری‌شده برای آزمون/مرور/مطالعه‌ی آزاد، جدا از لایتنر + «انتقال همه به لایتنر»
- **آزمون کیف لغت چهارمهارته**: ترجمه / املا / شنیداری / جنسیت (der/die/das)
- **موتور تمرین عمومی (Drill Engine)**: ۳۶ نوع تمرین — چندگزینه‌ای `mc`، فلش‌کارت `flip`، `audioflip`، چیدن جمله `arrange`، تلفظ `pronun`، شادوئینگ `shadow`، سرعتی `speed` و…
- **مسیر آموزش گام‌به‌گام**: واحدها → درس‌ها (تمام‌شده ✓ / جاری ▶ / قفل 🔒)
- **کتابخانه‌ی منابع (۸ دسته)**: گرامر، متن‌های خواندن، شنیداری و آهنگ، لغت کتاب‌ها، ویدیوهای آموزشی، یادداشت‌ها، تمرین سریع، چت با هوش مصنوعی
- **دوره‌های آموزشی**: فهرست دوره‌ها، جزئیات، خرید (checkout)، «دوره‌های من»
- **دیکشنری کامل آلمانی**: جستجو، IPA، تلفظ، معانی، ریشه‌شناسی، مترادف/متضاد، جمله‌های نمونه‌ی سطح‌بندی‌شده، جدول صرف فعل، «افزودن به لایتنر»
- **گیمیفیکیشن**: استریک روزانه، سکه، XP و هدف روزانه، قلب، لیگ، نشان‌ها، دقت
- **بازی‌ها و ابزارهای مکمل**: تطبیق، حافظه، دیکته، تمرین نقاط ضعف (mistakes)، کلمه‌ی روز، خانواده‌ی کلمات، موقعیت‌ها، Graded Readers، نقشه‌ی مهارت
- **Onboarding/Auth**: خوش‌آمد، ورود، ثبت‌نام

### اصول معماری (به تبعیت از FinTrack)

- **Modular Clean Architecture** + **MVI**
- **commonMain first** — هیچ API اندرویدی در ماژول‌های اشتراکی
- **State تغییرناپذیر (Immutable)** در UI
- منطق کسب‌وکار فقط در **domain**؛ Repositoryها در **data**
- DataSourceها: اینترفیس در **data-contract**، پیاده‌سازی در **database**
- **Offline-first**: سرور (دوره‌ها، AI، سینک) همیشه اختیاری، اپ بدون اینترنت کامل کار می‌کند

---

## ۲. پشته‌ی فنی (Tech Stack)

| حوزه | انتخاب | همان انتخاب FinTrack؟ |
|---|---|---|
| زبان | Kotlin (2.3.x) | ✅ |
| UI | Compose Multiplatform (1.10.x) + Material 3 | ✅ |
| معماری | Modular Clean Architecture + MVI | ✅ |
| DI | Koin (4.x) | ✅ |
| دیتابیس | SQLDelight (2.x) | ✅ |
| ترجیحات کاربر | multiplatform-settings | ✅ |
| شبکه | Ktor Client (3.x) | ✅ |
| سریال‌سازی | kotlinx-serialization | ✅ |
| تاریخ/زمان | kotlinx-datetime (+ جلالی برای نمایش آمار) | ✅ |
| ناوبری | Navigation Compose (Type-Safe با `@Serializable`) | ✅ |
| ViewModel | Jetpack Lifecycle ViewModel (اشتراکی در commonMain) | ✅ |
| لاگ | Kermit | ✅ |
| بک‌اند | Ktor Server (ماژول `:server`) | ✅ |
| مدیریت وابستگی | Gradle KTS + Version Catalog (`libs.versions.toml`) | ✅ |
| صدا/تلفظ (TTS آلمانی) و ضبط صدا | expect/actual per-platform | 🆕 مخصوص واژه‌بان |

---

## ۳. پلتفرم‌های هدف

مانند FinTrack، هر ماژول KMP این targetها را دارد (دیزاین موبایل‌محور ۳۹۰×۸۴۴ است؛ Desktop/Web همان layout ستونی را در قاب محدود نمایش می‌دهند):

- **Android** (`minSdk 24`, `compileSdk 36`) — پلتفرم اول انتشار
- **iOS** (`iosX64`, `iosArm64`, `iosSimulatorArm64` — خروجی XCFramework)
- **Desktop / JVM**
- **Web / JS (browser)**

درایور دیتابیس per-platform (الگوی FinTrack): `android-driver` / `native-driver` / `sqlite-driver` / `web-worker-driver`.

---

## ۴. نقشه‌ی ماژول‌ها

ساختار سه‌لایه‌ی FinTrack: `:core:*` (زیرساخت)، `:feature-share:*` (فیچرهای قابل‌استفاده‌ی مجدد)، `:feature-container:*` (تب‌های اصلی).

```
settings.gradle.kts
├── :app                          ← Entry Point اندروید (Application, MainActivity)
├── :composeApp                   ← Aggregator؛ entry point پلتفرم‌ها + AppNavHost + Bottom Bar + لایه‌ی Overlay
│
├── :core
│   ├── :common                   ← مدل‌های پایه (Word, LeitnerBox, DrillType, ...)، UiText، Result، toFa/faNum
│   ├── :domain                   ← UseCaseها + اینترفیس Repositoryها (Kotlin خالص)
│   ├── :data                     ← پیاده‌سازی Repositoryها، mapperها، orchestration
│   ├── :data-contract            ← اینترفیس DataSourceها (شکستن وابستگی حلقوی)
│   ├── :database                 ← SQLDelight + پیاده‌سازی LocalDataSourceها + داده‌ی seed
│   ├── :designsystem             ← VajehbanTheme، توکن‌های دیزاین، کامپوننت‌ها، فونت وزیرمتن، ریسورس‌ها
│   ├── :preferences              ← multiplatform-settings (هدف روزانه، تنظیمات، سطح کاربر)
│   ├── :network                  ← Ktor Client (سینک، دوره‌ها، AI، محتوای کتابخانه)
│   ├── :storage                  ← فایل‌سیستم چندپلتفرمی (صوت آهنگ‌ها/کتاب‌ها، کاور دوره‌ها، import/export)
│   ├── :leitner                  ← 🆕 موتور لایتنر ۵ جعبه‌ای — Kotlin خالص، پشت اینترفیس Scheduler
│   ├── :drill                    ← 🆕 موتور ساخت تمرین/آزمون (بانک سؤال، shuffle، امتیازدهی) — Kotlin خالص
│   └── :audio                    ← 🆕 TTS آلمانی، پخش صوت، ضبط برای تلفظ/شادوئینگ (expect/actual)
│
├── :feature-share                ← هر فیچر: ui/ + di/ (ViewModel + Screen/Overlay/Sheet)
│   ├── :leitner                  ← صفحه‌ی جعبه لایتنر (۵ جعبه + مرور امروز + آمار + FAB)
│   ├── :wordbag                  ← کیف لغت (حالت‌های مطالعه، انتقال به لایتنر)
│   ├── :review                   ← جلسه‌ی مرور لایتنر (فلش‌کارت + گریدینگ)
│   ├── :exam                     ← آزمون چهارمهارته‌ی کیف لغت (ترجمه/املا/شنیداری/جنسیت + صفحه‌ی نتیجه)
│   ├── :practice                 ← practiceHub (گرید ۳۶ تمرین) + drill UI عمومی + بازی‌ها (تطبیق/حافظه/دیکته/mistakes)
│   ├── :addword                  ← افزودن لغت (تک‌واژه/دسته‌ای) به لایتنر یا کیف
│   ├── :lessons                  ← مسیر آموزش (واحدها/درس‌ها/exercise)
│   ├── :library                  ← گرید ۸ دسته + جزئیات دسته (گرامر/متن/آهنگ/کتاب/ویدیو + صفحات مطالعه)
│   ├── :notes                    ← یادداشت‌ها (CRUD)
│   ├── :courses                  ← دوره‌ها، جزئیات، checkout، «دوره‌های من»
│   ├── :dictionary               ← جستجو + جزئیات لغت (صرف فعل، مترادف/متضاد، افزودن به لایتنر)
│   ├── :ai-chat                  ← چت با هوش مصنوعی (الگوی ai-insights فین‌ترک)
│   ├── :gamification             ← استریک، سکه، XP، قلب، لیگ، نشان‌ها
│   ├── :stats                    ← آمار پروفایل (گرید ۲×۲، نمودار هفتگی، دقت)
│   ├── :extras                   ← کلمه‌ی روز، خانواده‌ی کلمات، موقعیت‌ها، Graded Readers، نقشه‌ی مهارت
│   ├── :notifications            ← یادآور مرور روزانه (per-platform scheduler)
│   ├── :backup-export            ← Export/Import (JSON/CSV)
│   ├── :sync                     ← همگام‌سازی با سرور
│   └── :settings                 ← تنظیمات (تم، هدف روزانه، حساب، خروج)
│
├── :feature-container            ← ۵ تب Bottom Bar + onboarding (طبق دیزاین)
│   ├── :onboarding               ← خوش‌آمد / ورود / ثبت‌نام
│   ├── :home                     ← پروفایل/صفحه‌ی اصلی: هدف روزانه، ادامه یادگیری، ورودی لایتنر و کیف، آمار، تمرین سریع
│   ├── :lessons                  ← تب آموزش
│   ├── :library                  ← تب کتابخانه
│   ├── :courses                  ← تب دوره‌ها
│   └── :dictionary               ← تب دیکشنری
│
└── :server                       ← Ktor Server: سینک، دوره‌ها/پرداخت، محتوای کتابخانه، پراکسی AI
```

> **نکته‌ی دیزاین:** «لایتنر» و «کیف لغت» تب نیستند — از دکمه‌های صفحه‌ی اصلی به‌صورت صفحه‌ی تمام‌صفحه (overlay) باز می‌شوند. بقیه‌ی صفحات جزئی هم overlay هستند (drill, bagExam, course, add, …) و هنگام باز بودن‌شان Bottom Bar پنهان می‌شود.

---

## ۵. جهت وابستگی‌ها (Dependency Flow)

دقیقاً مطابق FinTrack:

```
UI (feature-share / feature-container)  ──►  :core:domain  ──►  :core:common
UI  ──►  :core:designsystem
:core:data  ──►  :core:domain
:core:data  ──►  :core:data-contract  ◄──  :core:database
:core:data  ──►  :core:network , :core:storage , :core:preferences
:core:domain ──► :core:leitner , :core:drill     (سرویس‌های دامنه)
:composeApp ──► همه‌ی فیچرها (فقط aggregation و ناوبری)
```

قوانین سخت:

- ماژول‌های `feature-*` هرگز به `:core:data` یا `:core:database` وابسته نمی‌شوند — فقط `domain`.
- `:core:leitner` و `:core:drill` هیچ وابستگی‌ای جز `kotlinx-datetime` ندارند (تست‌پذیری کامل).
- `:core:common` به هیچ ماژولی وابسته نیست.
- هیچ API اندرویدی در `commonMain` هیچ ماژولی.

---

## ۶. الگوی MVI — پروتکل سخت‌گیرانه

همان پروتکل FinTrack، بدون تغییر:

- **State**: دیتاکلاس immutable (شامل `isLoading`، فیلدها، خطاها)
- **Intent**: sealed interface تمام اکشن‌های کاربر
- **Effect**: sealed interface برای رویدادهای یک‌باره (`Navigate`, `ShowToast`, `PlayAudio`)
- **ViewModel**: در `commonMain`، تک‌نقطه‌ی ورود `fun onIntent(intent: Intent)`

نمونه — آزمون کیف لغت (مستقیم از رفتار دیزاین):

```kotlin
// feature-share/exam/ui/BagExamViewModel.kt
sealed interface BagExamIntent {
    data object Init : BagExamIntent
    data class SelectOption(val index: Int) : BagExamIntent      // examSelect(i)
    data class InputChanged(val value: String) : BagExamIntent
    data object CheckInput : BagExamIntent                       // examCheckInput()
    data object Next : BagExamIntent                             // examNext()
    data object PlayAudio : BagExamIntent
    data object Retry : BagExamIntent
    data object Close : BagExamIntent
}

sealed interface BagExamEffect {
    data class PlayTts(val text: String) : BagExamEffect
    data object NavigateBack : BagExamEffect
}

data class BagExamState(
    val isLoading: Boolean = true,
    val questions: List<ExamQuestionUi> = emptyList(),
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null,
    val input: String = "",
    val isAnswered: Boolean = false,
    val score: Int = 0,
    val isDone: Boolean = false,          // گیت رندر: بدنه وقتی !isDone، نتیجه وقتی isDone
)
```

### قواعد Screen (از AGENTS.md فین‌ترک)

- نام فایل: `[Name]Screen.kt`
- `koinViewModel()` + `collectAsStateWithLifecycle()`
- ریشه‌ی layout همیشه `Box` برای لایه‌بندی محتوا، لودر و Overlayها
- هیچ رشته‌ی hardcode؛ فقط `Res.string.*` و `UiText`
- اعداد با helper مشترک `toFa()` فارسی می‌شوند؛ واژه‌های آلمانی داخل کامپوننت `BidiText`

### گروه‌بندی UseCaseها

مانند `TransactionUseCaseGroup` فین‌ترک:

```kotlin
class LeitnerUseCaseGroup(
    val observeBoxes: ObserveLeitnerBoxesUseCase,        // شمارش هر ۵ جعبه + badge
    val buildTodayQueue: BuildTodayReviewQueueUseCase,
    val gradeCard: GradeLeitnerCardUseCase,              // درست → جعبه بالا، غلط → جعبه ۱
    val addWord: AddWordToLeitnerUseCase,
    val observeDueCount: ObserveDueCountUseCase,
)
```

---

## ۷. مدل داده و طرح دیتابیس

اسکیما با SQLDelight در `:core:database` (فایل‌های `.sq` + مایگریشن `.sqm` شماره‌دار، مثل FinTrack). مدل state دیزاین (`words[]`, `bagWords[]`, `mistakes[]`, `notes[]`, دوره‌ها، درس‌ها و…) این‌طور persist می‌شود:

```
Word.sq            ← لغت کاربر: id, de, fa, example, gender (der/die/das|null),
                      audioUri, createdAt, updatedAt, deletedAt
LeitnerCard.sq     ← وضعیت لایتنر: wordId, box (1..5), due, lastReviewAt, lapses, reps
BagWord.sq         ← عضویت لغت در کیف لغت: wordId, addedAt
ReviewLog.sq       ← لاگ هر پاسخ (مرور/آزمون/درِیل): id, wordId, source, isCorrect,
                      elapsedMs, reviewedAt, fromBox, toBox     ← منبع آمار و دقت
Mistake.sq         ← نقاط ضعف (پاسخ‌های غلط آزمون‌ها) برای «تمرین نقاط ضعف»
Note.sq            ← یادداشت‌ها: id, title, body, createdAt, updatedAt, deletedAt
Unit.sq / Lesson.sq← مسیر آموزش + LessonProgress (locked/current/done)
Course.sq          ← دوره‌ها (کش سرور) + Purchase (خریدهای کاربر)
LibraryItem.sq     ← محتوای کتابخانه (گرامر/متن/آهنگ/کتاب/ویدیو) — seed لوکال + کش سرور
DictionaryEntry.sq ← دیکشنری bundle‌شده: term, ipa, level, pos, meanings, etymology,
                      synonyms, antonyms, examples(json), conjugation(json)
DailyStats.sq      ← تجمیع روزانه: date, xp, reviewCount, correctRate, coinsEarned
Streak.sq          ← استریک: current, longest, lastActiveDate
Gamification.sq    ← سکه، قلب، لیگ، نشان‌ها (unlockedAt)
SyncHistory.sq     ← تاریخچه‌ی سینک (الگوی FinTrack)
```

نکات:

- **Soft delete** با `deletedAt` برای سازگاری با سینک (الگوی FinTrack).
- همه‌ی زمان‌ها epoch millis (UTC)؛ نمایش فارسی/جلالی فقط در UI.
- `ReviewLog` منبع حقیقت آمار (دقت ۹۲٪، نمودار هفتگی)؛ `DailyStats` فقط cache تجمیعی.
- بانک‌های ثابت دیزاین (`PRACTICE_POOL`, `GENDER_POOL`, `CLOZE_POOL`, `SENTENCE_POOL`, `WORD_FAMILIES`, `SITUATION_PACKS`, `GRADED_READERS`, `WORD_OF_DAY` و…) به‌صورت **seed** در `:core:database` قرار می‌گیرند و بعداً از سرور به‌روزرسانی می‌شوند.
- مدل‌های دامنه (`Word`, `LeitnerCardSnapshot`, `DrillQuestion`, ...) در `:core:common` مانند `Transaction` فین‌ترک.

---

## ۸. موتور لایتنر و تمرین (Drill Engine)

### `:core:leitner` — قلب تکرار فاصله‌دار

معادل نقش `:core:money` فین‌ترک — منطق دامنه‌ی خالص و مستقل:

```kotlin
interface LeitnerScheduler {
    fun onAnswer(card: LeitnerCardSnapshot, isCorrect: Boolean, now: Instant): LeitnerCardSnapshot
    fun isDue(card: LeitnerCardSnapshot, now: Instant): Boolean
}
```

- **قاعده‌ی دیزاین:** درست ⇒ یک جعبه بالاتر و فاصله‌ی مرور بیشتر؛ غلط ⇒ بازگشت به جعبه‌ی ۱.
- فرکانس پیش‌فرض جعبه‌ها (قابل‌تنظیم): ۱ → هر روز، ۲ → هر ۲ روز، ۳ → هر ۴ روز، ۴ → هر هفته، ۵ → تثبیت‌شده (هر ۲ هفته).
- اینترفیس `LeitnerScheduler` امکان جایگزینی با SM-2/FSRS در آینده را بدون تغییر لایه‌های دیگر می‌دهد.
- پوشش تست واحد ~۱۰۰٪ الزامی.

### `:core:drill` — موتور عمومی تمرین و آزمون

- ساخت سؤال از بانک‌ها و لغات کاربر: `buildExam()` دیزاین (۲ ترجمه‌ی MC + ۲ املا + ۲ شنیداری MC + ۲ جنسیت)، سازنده‌های drill برای انواع `mc / flip / audioflip / arrange / pronun / shadow / speed`
- امتیازدهی، ثبت پاسخ غلط در `Mistake`، helperهای `shuffle`
- UI مربوطه در `:feature-share:practice` و `:feature-share:exam` است؛ این ماژول فقط منطق است.

---

## ۹. ناوبری (Navigation)

الگوی Type-Safe فین‌ترک با `@Serializable sealed class Screen` در `:composeApp`. مدل دیزاین (`state.tab` + `state.overlay`) به این شکل نگاشت می‌شود: تب‌ها با `AppNavHost` سطح اول، صفحات overlay با destinationهای full-screen که Bottom Bar را پنهان می‌کنند.

```kotlin
@Serializable
sealed class Screen {
    // Onboarding
    @Serializable data object Welcome : Screen()
    @Serializable data object Login : Screen()
    @Serializable data object Register : Screen()

    // ۵ تب Bottom Bar (طبق دیزاین)
    @Serializable data object Home : Screen()          // پروفایل/صفحه‌ی اصلی
    @Serializable data object Lessons : Screen()       // آموزش
    @Serializable data object Library : Screen()       // کتابخانه
    @Serializable data object Courses : Screen()       // دوره‌ها
    @Serializable data object Dictionary : Screen()    // دیکشنری

    // صفحات تمام‌صفحه (overlayهای دیزاین — Bottom Bar پنهان)
    @Serializable data object LeitnerHome : Screen()
    @Serializable data object WordBag : Screen()
    @Serializable data class ReviewSession(val fromBag: Boolean = false) : Screen()
    @Serializable data object BagExam : Screen()
    @Serializable data object PracticeHub : Screen()
    @Serializable data class Drill(val type: DrillType, val poolKey: String? = null) : Screen()
    @Serializable data object AddWord : Screen()
    @Serializable data class LessonExercise(val lessonId: Long) : Screen()
    @Serializable data class GrammarDetail(val topicId: Long) : Screen()
    @Serializable data class ReadingDetail(val textId: Long) : Screen()
    @Serializable data class SongDetail(val songId: Long) : Screen()
    @Serializable data class BookDetail(val bookId: Long) : Screen()   // + BookStudy/BookQuiz
    @Serializable data class Video(val videoId: Long) : Screen()
    @Serializable data class CourseDetail(val courseId: Long) : Screen()
    @Serializable data class Checkout(val courseId: Long) : Screen()
    @Serializable data object AiChat : Screen()
    @Serializable data object Notes : Screen()
    @Serializable data object Settings : Screen()
    @Serializable data object WordOfDay : Screen()
    @Serializable data object Families : Screen()
    @Serializable data object Situations : Screen()
    @Serializable data class Reader(val readerId: Long? = null) : Screen()
    @Serializable data object SkillMap : Screen()
    @Serializable data object Memory : Screen()
    @Serializable data object Match : Screen()
    @Serializable data object Dictation : Screen()
    @Serializable data object Mistakes : Screen()
}
```

- `AppNavigation.kt` + `VajehbanNavigationBar` (معادل `FintrackNavigationBar`): ۵ تب با نقطه‌ی ۸×۸ و برچسب؛ رنگ فعال `Brand`، غیرفعال `TextFaint`.
- فرم‌های کوتاه به‌صورت **BottomSheet** (الگوی `AddTransactionBottomSheet` فین‌ترک) در جاهایی که دیزاین sheet دارد؛ صفحات overlay دیزاین به‌صورت destination تمام‌صفحه.
- **Toast** پس از اقدام‌ها (افزودن لغت، ذخیره‌ی یادداشت…) — کامپوننت مشترک در designsystem + Effect در MVI.

---

## ۱۰. تزریق وابستگی (DI)

الگوی Koin فین‌ترک:

- هر feature یک یا چند ماژول presentation: `leitnerPresentationModule`, `examPresentationModule`, `drillPresentationModule`, ...
- `:core:data` → `dataModule`، `:core:database` → `databaseModule` (Driver per-platform + DataSourceها)، `:core:network` → `networkModule`، `:core:audio` → `audioModule` (expect/actual).
- تجمیع همه در `:composeApp` (`App.kt` → `startKoin`).
- ViewModelها با `org.koin.core.module.dsl.viewModel` ثبت و با `koinViewModel()` در Screen تزریق می‌شوند.

---

## ۱۱. دیزاین‌سیستم و توکن‌های طراحی

ماژول `:core:designsystem` — توکن‌ها مستقیم از هندآف دیزاین (hifi — پیکسل‌به‌پیکسل):

### رنگ‌ها (`VajehbanColors`)

| توکن | مقدار | کاربرد |
|---|---|---|
| `Brand` / `BrandTint` | `#4F46E5` / `#EEF0FC` | دکمه‌ی اصلی، تب فعال، کارت Hero |
| `TextPrimary` | `#18181B` | متن اصلی، دکمه‌ی مشکی، FAB |
| `TextSecondary` / `TextMuted` / `TextFaint` | `#8A8894` / `#ABAAB4` / `#C7C5CE` | |
| `Background` / `Card` / `SurfaceNeutral` | `#FAFAFA` / `#FFFFFF` / `#F2F1F5` | |
| `Border` | `#E7E5EA` | بوردر کارت‌ها و فیلدها |
| `Success` / `SuccessTint` / `SuccessText` | `#16A34A` / `#E9F6F2` / `#12806A` | پاسخ درست، badge لایتنر |
| `Error` / `ErrorTint` | `#DC2626` / `#FDEDED` | پاسخ غلط، حذف، خروج |
| `Amber` / `AmberTint` | `#B4790E` / `#FBF2E3` | مطالعه، آهنگ |
| `Violet` / `VioletTint` | `#7C3AED` / `#F3EAFB` | تمرین بیشتر، ویدیو |
| `Orange` / `OrangeTint` | `#C2410C` / `#FEF0E6` | تمرین سریع |
| `Slate` / `SlateTint` | `#4B5768` / `#EEF1F4` | گرامر |
| `Disabled` | `#C9C8D1` | دکمه‌های غیرفعال |
| `GenderDer/Die/Das` | طبق `GENDER_COLOR` دیزاین | رنگ جنسیت اسم‌ها |

### تایپوگرافی و ابعاد

- فونت **Vazirmatn** (وزن‌های 400–800) به‌صورت bundle در compose-resources
- مقیاس: عنوان بزرگ ۲۶–۲۸/800، عنوان صفحه ۲۰، عنوان کارت ۱۵–۱۹/800، بدنه ۱۳–۱۵، زیرنویس ۱۱–۱۲
- `LocalSpacing` (الگوی فین‌ترک): padding صفحه **18dp**، gap گرید 10–12dp، gap ستون 18–22dp
- شعاع: کارت/دکمه‌ی بزرگ 16–20dp، کارت متوسط 14dp، چیپ/آیکن 10–13dp
- ارتفاع‌ها: فیلد 48dp، CTA 52dp، جستجوی دیکشنری 46dp؛ FAB دایره‌ی 56dp مشکی با سایه‌ی `0 8px 20px rgba(0,0,0,.25)` — پایین-**چپ** (RTL)

### کامپوننت‌های اشتراکی

`VajehbanCard`، `HeroGoalCard` (حلقه‌ی conic پیشرفت)، `EntryButton` (دکمه‌های لایتنر/کیف)، `StatCard`، `SkillTabs` (تب‌های آزمون)، `AnswerOption` (حالت‌های درست/غلط)، `ExamProgressBar` (۶dp)، `FlashCard` (flip)، `LeitnerBoxRow` (۵ جعبه + badge)، `Toast`، `EmptyStateDashed`، `StripedPlaceholder`، `BidiText`، `VajehbanFab`، `WeeklyBarChart`

### RTL

- کل اپ `LayoutDirection.Rtl`؛ واژه‌ها/جمله‌های آلمانی داخل `BidiText` (معادل `<bdi>`)
- اعداد فارسی با `toFa()` از `:core:common`
- تم تیره: دیزاین فعلی فقط روشن است — palette تیره در فاز ۹ (polish) اضافه می‌شود

---

## ۱۲. بک‌اند و همگام‌سازی (Sync)

ماژول `:server` (Ktor Server) مانند فین‌ترک، به‌علاوه‌ی نیازهای واژه‌بان:

- **فاز اول:** سینک snapshot پیشرفت کاربر (لغات، جعبه‌ها، آمار) + `SyncHistory` — الگوی `SyncRoutes` فین‌ترک
- **فاز دوم:** تحویل محتوا — دوره‌ها، آیتم‌های کتابخانه (گرامر/متن/آهنگ/کتاب/ویدیو)، به‌روزرسانی بانک‌های تمرین و دیکشنری
- **فاز سوم:** حساب کاربری (ورود/ثبت‌نام دیزاین)، خرید دوره (checkout)، لیگ (رتبه‌بندی)، **پراکسی چت AI** (کلید API سمت سرور)
- کلاینت: `:core:network` → `SyncService`, `CatalogService`, `AiService` و `:feature-share:sync`

اپ **Offline-first** است؛ همه‌ی مسیرهای یادگیری بدون سرور کار می‌کنند. AI و خرید دوره تنها فیچرهای آنلاین‌اند.

---

## ۱۳. نقشه‌ی راه پیاده‌سازی — فاز به فاز

> قاعده‌ی فین‌ترک: بعد از هر فاز `./gradlew assembleDebug` (و اجرای دسکتاپ) → تست دستی → commit. **هر فاز اپ را در حالت پایدار و قابل‌انتشار نگه می‌دارد.** مرجع UI هر صفحه: `docs/design/design_handoff_vazheban/واژهبان.dc.html`.

### فاز ۰ — اسکلت پروژه (Foundation)
- `settings.gradle.kts` با همه‌ی ماژول‌ها + Version Catalog (الگوبرداری از فین‌ترک)
- کانفیگ KMP targetها (الگوی `core/domain/build.gradle.kts` فین‌ترک)؛ بیلد سبز روی ۴ پلتفرم
- `VajehbanTheme` + توکن‌های بخش ۱۱ + فونت وزیرمتن + Koin خالی
- ✅ خروجی: اپ Hello-Vajehban با تم نهایی

### فاز ۱ — هسته‌ی داده + لایتنر
- اسکیمای `Word`, `LeitnerCard`, `BagWord`, `ReviewLog` + DataSource/Repository/UseCase + تست
- `:core:leitner` کامل با تست ~۱۰۰٪
- ✅ خروجی: لایه‌ی داده و موتور لایتنر تست‌شده، بدون UI

### فاز ۲ — Shell ناوبری + صفحه‌ی اصلی + لایتنر UI
- Bottom Bar ۵ تبه + لایه‌ی overlay (پنهان‌شدن نوار)
- `:feature-container:home` (نسخه‌ی اولیه: هدف روزانه، دو دکمه‌ی ورودی، آمار placeholder)
- `:feature-share:leitner` (۵ جعبه + مرور امروز + FAB) و `:feature-share:addword` (تک/دسته‌ای + Toast)
- `:feature-share:review` (فلش‌کارت flip + درست/غلط → جابه‌جایی جعبه)
- ✅ خروجی: **MVP حلقه‌ی لایتنر کامل**

### فاز ۳ — کیف لغت + آزمون چهارمهارته
- `:feature-share:wordbag` (حالت‌های مطالعه، انتقال به لایتنر، حالت خالی dashed)
- `:core:drill` (buildExam + امتیازدهی) و `:feature-share:exam` (۴ تب مهارت، MC/املا/شنیداری/جنسیت، صفحه‌ی نتیجه‌ی conic، ثبت mistakes)
- TTS اولیه‌ی آلمانی در `:core:audio` (برای سؤال شنیداری)
- ✅ خروجی: کیف لغت و آزمون مطابق دیزاین

### فاز ۴ — موتور تمرین (Drill) و بازی‌ها
- `:feature-share:practice`: practiceHub (گرید تمرین‌ها از `FEATURE_GROUPS`) + drill UI عمومی (`mc/flip/audioflip/arrange/pronun/shadow/speed`)
- بازی‌ها: تطبیق، حافظه، دیکته، «تمرین نقاط ضعف» از `Mistake`
- seed بانک‌ها (`PRACTICE_POOL`, `GENDER_POOL`, `CLOZE_POOL`, …) در `:core:database`
- ✅ خروجی: ۳۶ تمرین در دسترس

### فاز ۵ — گیمیفیکیشن و آمار
- استریک، سکه، XP/هدف روزانه (HeroGoalCard)، دقت، نمودار هفتگی، لیگ و نشان‌ها (نسخه‌ی لوکال)
- تکمیل صفحه‌ی اصلی/پروفایل مطابق دیزاین + `:feature-share:settings` و منوی حساب
- ✅ خروجی: حلقه‌ی انگیزشی کامل

### فاز ۶ — دیکشنری
- bundle دیتای دیکشنری + `DictionaryEntry` + جستجو
- جزئیات لغت: IPA، تلفظ، معانی، ریشه‌شناسی، مترادف/متضاد، مثال‌های سطح‌بندی‌شده، جدول صرف، «افزودن به لایتنر»
- ✅ خروجی: تب دیکشنری کامل

### فاز ۷ — آموزش و کتابخانه
- `:feature-share:lessons`: واحدها/درس‌ها/وضعیت‌ها + exercise (بر پایه‌ی drill engine)
- `:feature-share:library`: گرید ۸ دسته + جزئیات (گرامر/متن/آهنگ/کتاب/ویدیو) + `:feature-share:notes`
- `:feature-share:extras`: کلمه‌ی روز، خانواده‌ها، موقعیت‌ها، Readers، نقشه‌ی مهارت
- ✅ خروجی: تب‌های آموزش و کتابخانه کامل

### فاز ۸ — Onboarding، سرور، دوره‌ها و AI
- `:feature-container:onboarding` (خوش‌آمد/ورود/ثبت‌نام) + حساب کاربری
- `:server`: سینک + کاتالوگ دوره‌ها + پراکسی AI؛ `:feature-share:courses` (فهرست/جزئیات/checkout) و `:feature-share:ai-chat`
- `:feature-share:sync` و `:feature-share:backup-export`
- ✅ خروجی: تب دوره‌ها، چت AI، سینک

### فاز ۹ — نوتیفیکیشن، پرداخت فنی و انتشار
- یادآور مرور روزانه (الگوی `NotificationScheduler` فین‌ترک)
- performance (paging لیست‌ها — الگوی `PageRequest` فین‌ترک)، انیمیشن‌ها، حالت‌های خالی/خطا، تم تیره، تصاویر واقعی به‌جای placeholder
- store listing و انتشار ۱.۰
- ✅ خروجی: نسخه‌ی ۱.۰

---

## ۱۴. استراتژی تست

| لایه | نوع تست | پوشش هدف |
|---|---|---|
| `:core:leitner` | Unit (commonTest) | ~۱۰۰٪ — بحرانی‌ترین منطق |
| `:core:drill` | Unit (buildExam، امتیازدهی، arrange) | ~۱۰۰٪ |
| `:core:domain` UseCases | Unit با Fake Repository | بالا |
| `:core:data` mappers | Unit | بالا |
| `:core:database` | تست کوئری با درایور in-memory JVM | کوئری‌های اصلی |
| ViewModelها | Unit با Turbine (state/effect؛ به‌ویژه گیت `isDone` آزمون) | جریان‌های اصلی |
| UI | Compose UI Test (اسموک: مرور لایتنر + آزمون کیف) | حداقلی |

---

## ۱۵. قراردادهای توسعه

(مطابق `AGENTS.md` این ریپو و قراردادهای فین‌ترک)

- نام صفحه: `[Name]Screen.kt`؛ ViewModel: `[Name]ViewModel.kt`؛ Intent/State/Effect در همان فایل ViewModel
- پکیج‌ها: `com.kazemieh.vajehban.<module>`
- هر feature: `ui/<subfeature>/` + `di/`
- Repository: اینترفیس در domain، پیاده‌سازی `[Name]RepositoryImpl` در data
- UseCase: تک‌مسئولیتی با `operator fun invoke`؛ تجمیع در `[Domain]UseCaseGroup`
- رشته‌ها: فقط compose-resources + `UiText`؛ اعداد فارسی با `toFa()`
- کامیت‌ها: کوچک، فازمحور، پیام توصیفی؛ برنچ‌ها: `feature/<phase>-<name>` → merge به `develop`

---

## ۱۶. ریسک‌ها و نکات فنی پلتفرمی

| ریسک | راهکار |
|---|---|
| TTS آلمانی کیفیت متفاوتی بین پلتفرم‌ها دارد | اینترفیس `GermanTts` در domain؛ fallback به فایل صوتی دانلودی از سرور |
| ضبط صدا (pronun/shadow) روی Web/Desktop محدود است | این دو نوع drill در v1 فقط Android/iOS؛ روی بقیه پنهان (feature-flag) |
| حجم دیتای دیکشنری bundle‌شده | seed فشرده + دانلود افزایشی از سرور؛ FTS برای جستجو |
| درایور SQLDelight روی Web (JS) | الگوی فین‌ترک: web-worker driver + IndexedDB |
| متن دوجهته (فارسی/آلمانی) | `BidiText` + تست بصری زودهنگام در فاز ۲ |
| پرداخت درون‌برنامه‌ای دوره‌ها | v1: درگاه وب (checkout دیزاین)؛ IAP استور در نسخه‌های بعد |
| تغییر الگوریتم مرور در آینده | اینترفیس `LeitnerScheduler` + نگهداری کامل `ReviewLog` برای بازمحاسبه |
| هم‌زمانی سینک و ویرایش آفلاین | soft-delete + `updatedAt` + استراتژی last-write-wins در v1 |
| نوتیفیکیشن روی Web/Desktop | فقط Android/iOS در v1؛ اینترفیس مشترک با no-op |

---

## پیوست — چک‌لیست شروع (فاز ۰)

- [ ] کپی `gradle/libs.versions.toml` از فین‌ترک و حذف وابستگی‌های مالی (fastexcel، sms، jalali-datepicker)
- [ ] ساخت ماژول‌ها طبق بخش ۴ با `build.gradle.kts` الگوبرداری‌شده از `core/domain` فین‌ترک
- [ ] پیاده‌سازی توکن‌های بخش ۱۱ در `:core:designsystem` + بارگذاری فونت وزیرمتن
- [ ] راه‌اندازی CI (بیلد اندروید + تست‌های commonTest)
- [ ] باز کردن `واژهبان.dc.html` در مرورگر به‌عنوان مرجع زنده هنگام پیاده‌سازی هر صفحه
