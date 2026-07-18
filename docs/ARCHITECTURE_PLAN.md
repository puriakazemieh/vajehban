# واژه‌بان (Vajehban) — سند معماری و پلن جامع پیاده‌سازی

> اپلیکیشن آموزش زبان و مدیریت واژگان — **Kotlin Multiplatform + Compose Multiplatform**
>
> این سند بر اساس تحلیل کامل معماری پروژه‌ی **FinTrack** نوشته شده و همان الگوها، قراردادها و ساختار ماژولار آن را برای دامنه‌ی «آموزش زبان» بازطراحی می‌کند.

---

## فهرست

1. [معرفی و اهداف](#۱-معرفی-و-اهداف)
2. [پشته‌ی فنی (Tech Stack)](#۲-پشتهی-فنی-tech-stack)
3. [پلتفرم‌های هدف](#۳-پلتفرمهای-هدف)
4. [نقشه‌ی ماژول‌ها](#۴-نقشهی-ماژولها)
5. [جهت وابستگی‌ها (Dependency Flow)](#۵-جهت-وابستگیها-dependency-flow)
6. [الگوی MVI — پروتکل سخت‌گیرانه](#۶-الگوی-mvi--پروتکل-سختگیرانه)
7. [مدل داده و طرح دیتابیس](#۷-مدل-داده-و-طرح-دیتابیس)
8. [موتور مرور با فاصله (SRS)](#۸-موتور-مرور-با-فاصله-srs)
9. [ناوبری (Navigation)](#۹-ناوبری-navigation)
10. [تزریق وابستگی (DI)](#۱۰-تزریق-وابستگی-di)
11. [دیزاین‌سیستم و پشتیبانی RTL](#۱۱-دیزاینسیستم-و-پشتیبانی-rtl)
12. [بک‌اند و همگام‌سازی (Sync)](#۱۲-بکاند-و-همگامسازی-sync)
13. [نقشه‌ی راه پیاده‌سازی — فاز به فاز](#۱۳-نقشهی-راه-پیادهسازی--فاز-به-فاز)
14. [استراتژی تست](#۱۴-استراتژی-تست)
15. [قراردادهای توسعه](#۱۵-قراردادهای-توسعه)
16. [ریسک‌ها و نکات فنی پلتفرمی](#۱۶-ریسکها-و-نکات-فنی-پلتفرمی)

---

## ۱. معرفی و اهداف

**واژه‌بان** یک اپلیکیشن آموزش زبان است که محور اصلی آن یادگیری و تثبیت واژگان با روش **مرور با فاصله (Spaced Repetition)** است. قابلیت‌های محوری محصول:

- **دسته‌های واژه (Deck)**: ساخت، ویرایش، وارد/صادر کردن دسته‌های واژگان (شخصی و آماده)
- **فلش‌کارت و مرور روزانه**: جلسات مرور مبتنی بر الگوریتم SRS با صف روزانه
- **آزمون (Quiz)**: چندگزینه‌ای، تایپی، تطبیق (Matching)، شنیداری
- **دیکشنری و جستجو**: جستجوی واژه، مثال‌ها، تلفظ (TTS)، معانی چندگانه
- **پیشرفت و آمار**: نمودار یادگیری، نرخ موفقیت، واژه‌های سخت، heatmap فعالیت
- **گیمیفیکیشن**: استریک روزانه، XP، سطح، دستاوردها (Achievement)
- **یادآور و نوتیفیکیشن**: یادآوری مرور روزانه
- **پشتیبان‌گیری و همگام‌سازی**: Export/Import و سینک اختیاری با سرور

> 📌 **توجه:** فایل دیزاین محصول قرار است در مسیر `docs/design/` قرار بگیرد. پس از اضافه‌شدن آن، بخش «فهرست صفحات» هر فاز باید با دیزاین نهایی تطبیق داده شود.

### اصول معماری (به تبعیت از FinTrack)

- **Modular Clean Architecture** + **MVI**
- **commonMain first** — هیچ API اندرویدی در ماژول‌های اشتراکی
- **State تغییرناپذیر (Immutable)** در UI
- منطق کسب‌وکار فقط در **domain**
- Repositoryها در لایه‌ی **data**، اینترفیس‌شان در **domain**
- DataSourceها اینترفیس در **data-contract**، پیاده‌سازی در **database**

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
| تاریخ/زمان | kotlinx-datetime (+ تقویم جلالی برای آمار) | ✅ |
| ناوبری | Navigation Compose (Type-Safe با `@Serializable`) | ✅ |
| ViewModel | Jetpack Lifecycle ViewModel (اشتراکی در commonMain) | ✅ |
| لاگ | Kermit | ✅ |
| بک‌اند | Ktor Server (ماژول `:server`) | ✅ |
| مدیریت وابستگی | Gradle KTS + Version Catalog (`libs.versions.toml`) | ✅ |
| صدا/تلفظ (TTS) | expect/actual per-platform | 🆕 مخصوص واژه‌بان |

---

## ۳. پلتفرم‌های هدف

مانند FinTrack، هر ماژول KMP این targetها را دارد:

- **Android** (`minSdk 24`, `compileSdk 36`)
- **iOS** (`iosX64`, `iosArm64`, `iosSimulatorArm64` — خروجی XCFramework)
- **Desktop / JVM**
- **Web / JS (browser)**

درایور دیتابیس per-platform (الگوی FinTrack):

| پلتفرم | درایور SQLDelight |
|---|---|
| Android | `android-driver` |
| iOS | `native-driver` |
| JVM | `sqlite-driver` |
| JS | `web-worker-driver` (sql.js / IndexedDB) |

---

## ۴. نقشه‌ی ماژول‌ها

ساختار دقیقاً از الگوی سه‌لایه‌ی FinTrack پیروی می‌کند: `:core:*` (زیرساخت)، `:feature-share:*` (فیچرهای قابل‌استفاده‌ی مجدد)، `:feature-container:*` (صفحات اصلی/تب‌ها).

```
settings.gradle.kts
├── :app                          ← Entry Point اندروید (Application, MainActivity)
├── :composeApp                   ← Aggregator؛ entry point همه‌ی پلتفرم‌ها + AppNavHost + Bottom Bar
│
├── :core
│   ├── :common                   ← مدل‌های پایه، utilها، UiText، Result، بدون وابستگی
│   ├── :domain                   ← UseCaseها + اینترفیس Repositoryها (Kotlin خالص)
│   ├── :data                     ← پیاده‌سازی Repositoryها، mapperها، orchestration
│   ├── :data-contract            ← اینترفیس DataSourceها (شکستن وابستگی حلقوی)
│   ├── :database                 ← SQLDelight + پیاده‌سازی LocalDataSourceها
│   ├── :designsystem             ← تم (VajehbanTheme)، LocalSpacing، کامپوننت‌ها، ریسورس‌ها
│   ├── :preferences              ← multiplatform-settings (تم، زبان، تنظیمات مرور)
│   ├── :network                  ← Ktor Client، سرویس‌های سینک و دیکشنری آنلاین
│   ├── :storage                  ← فایل‌سیستم چندپلتفرمی (صدا، تصویر، فایل‌های import/export)
│   ├── :srs                      ← 🆕 موتور مرور با فاصله — Kotlin خالص، بدون هیچ وابستگی UI/DB
│   └── :audio                    ← 🆕 TTS و پخش تلفظ (expect/actual per-platform)
│
├── :feature-share                ← هر فیچر: ui/ + di/ (ViewModel + Screen/Sheet)
│   ├── :word                     ← CRUD واژه، جزئیات واژه، مثال‌ها، معانی
│   ├── :deck                     ← مدیریت دسته‌ها، وارد/صادر کردن دسته
│   ├── :review                   ← جلسه‌ی مرور فلش‌کارت (صف SRS، گریدینگ)
│   ├── :quiz                     ← آزمون‌ها (چندگزینه‌ای، تایپی، تطبیق، شنیداری)
│   ├── :dictionary               ← جستجوی دیکشنری (آفلاین + آنلاین)
│   ├── :stats                    ← آمار، نمودارها، heatmap، گزارش پیشرفت
│   ├── :gamification             ← استریک، XP، سطح، دستاوردها
│   ├── :tags                     ← برچسب‌گذاری واژه‌ها
│   ├── :search                   ← جستجوی سراسری (واژه/دسته/برچسب)
│   ├── :notifications            ← یادآور مرور روزانه (per-platform scheduler)
│   ├── :backup-export            ← Export/Import (JSON/CSV/Anki-like)
│   ├── :sync                     ← همگام‌سازی با سرور
│   └── :settings                 ← تنظیمات مرور، تم، زبان اپ
│
├── :feature-container            ← صفحات اصلی (تب‌های Bottom Bar)
│   ├── :onboarding               ← خوش‌آمدگویی، انتخاب زبان مقصد، هدف روزانه
│   ├── :home                     ← داشبورد: صف مرور امروز، استریک، خلاصه‌ی پیشرفت
│   ├── :library                  ← کتابخانه: دسته‌ها و واژه‌ها
│   ├── :practice                 ← ورودی جلسات مرور و آزمون
│   └── :profile                  ← پروفایل، آمار کلی، تنظیمات، ابزارها
│
└── :server                       ← Ktor Server: سینک، دسته‌های آماده، احراز هویت
```

### قاعده‌ی تقسیم feature-share / feature-container

- **feature-container** فقط صفحات سطح اول (تب‌ها) و ترکیب‌کننده‌ی فیچرهای share است؛ منطق ندارد.
- **feature-share** واحد قابل استفاده‌ی مجدد است: یک فیچر ممکن است در چند کانتینر ظاهر شود (مثلاً `review` هم از `home` و هم از `practice` شروع می‌شود).
- ماژول جدید = همان الگو: `ui/` (Screen + ViewModel + Component) و `di/` (ماژول Koin).

---

## ۵. جهت وابستگی‌ها (Dependency Flow)

دقیقاً مطابق FinTrack:

```
UI (feature-share / feature-container)  ──►  :core:domain  ──►  :core:common
UI  ──►  :core:designsystem
:core:data  ──►  :core:domain
:core:data  ──►  :core:data-contract  ◄──  :core:database
:core:data  ──►  :core:network , :core:storage , :core:preferences
:core:domain ──► :core:srs        (موتور SRS به‌عنوان سرویس دامنه)
:composeApp ──► همه‌ی فیچرها (فقط aggregation و ناوبری)
```

قوانین سخت:

- ماژول‌های `feature-*` هرگز به `:core:data` یا `:core:database` وابسته نمی‌شوند — فقط `domain`.
- `:core:srs` هیچ وابستگی‌ای جز `kotlinx-datetime` ندارد (تست‌پذیری کامل).
- `:core:common` به هیچ ماژولی وابسته نیست.
- هیچ API اندرویدی در `commonMain` هیچ ماژولی.

---

## ۶. الگوی MVI — پروتکل سخت‌گیرانه

همان پروتکل FinTrack، بدون تغییر:

- **State**: دیتاکلاس immutable (شامل `isLoading`، فیلدها، خطاها)
- **Intent**: sealed interface تمام اکشن‌های کاربر
- **Effect**: sealed interface برای رویدادهای یک‌باره (`Navigate`, `ShowMessage`, `PlayAudio`)
- **ViewModel**: در `commonMain`، تک‌نقطه‌ی ورود `fun onIntent(intent: Intent)`

```kotlin
// feature-share/review/ui/session/ReviewSessionViewModel.kt
sealed interface ReviewSessionIntent {
    data object Init : ReviewSessionIntent
    data object RevealAnswer : ReviewSessionIntent
    data class Grade(val grade: ReviewGrade) : ReviewSessionIntent   // Again/Hard/Good/Easy
    data object PlayPronunciation : ReviewSessionIntent
    data object EndSession : ReviewSessionIntent
}

sealed interface ReviewSessionEffect {
    data class ShowMessage(val message: UiText) : ReviewSessionEffect
    data object NavigateToSummary : ReviewSessionEffect
}

data class ReviewSessionState(
    val isLoading: Boolean = true,
    val current: ReviewCardUi? = null,
    val isAnswerRevealed: Boolean = false,
    val queueRemaining: Int = 0,
    val sessionProgress: Float = 0f,
    val correctCount: Int = 0,
    val againCount: Int = 0,
)

class ReviewSessionViewModel(
    private val reviewUseCases: ReviewUseCaseGroup,
) : ViewModel() {
    private val _state = MutableStateFlow(ReviewSessionState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ReviewSessionEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: ReviewSessionIntent) { /* ... */ }
}
```

### قواعد Screen (از AGENTS.md فین‌ترک)

- نام فایل: `[Name]Screen.kt`
- `koinViewModel()` + `collectAsStateWithLifecycle()`
- ریشه‌ی layout همیشه `Box` برای لایه‌بندی محتوا، لودر و Overlayها (BottomSheet/Dialog)
- هیچ رشته‌ی hardcode؛ فقط `Res.string.*` و `UiText` برای پیام‌های ViewModel

### گروه‌بندی UseCaseها

مانند `TransactionUseCaseGroup` فین‌ترک، UseCaseهای هر دامنه در یک Group تجمیع و به ViewModel تزریق می‌شوند:

```kotlin
class ReviewUseCaseGroup(
    val buildDailyQueue: BuildDailyQueueUseCase,
    val gradeCard: GradeCardUseCase,
    val observeDueCount: ObserveDueCountUseCase,
    val completeSession: CompleteSessionUseCase,
)
```

---

## ۷. مدل داده و طرح دیتابیس

اسکیما با SQLDelight در `:core:database` (فایل‌های `.sq` + مایگریشن `.sqm` شماره‌دار، مثل FinTrack):

```
Language.sq        ← زبان‌های مبدأ/مقصد (code, name, direction)
Deck.sq            ← دسته: id, name, description, languageId, iconKey, colorKey,
                      isBuiltIn, position, createdAt, updatedAt, deletedAt
Word.sq            ← واژه: id, deckId, term, reading (تلفظ نوشتاری), meaning,
                      partOfSpeech, note, imageUri, audioUri, createdAt, updatedAt, deletedAt
Example.sq         ← مثال: id, wordId, sentence, translation
Tag.sq / WordTag.sq← برچسب‌ها و رابطه‌ی many-to-many
SrsCard.sq         ← وضعیت SRS هر واژه: wordId, state (NEW/LEARNING/REVIEW/RELEARNING),
                      due, interval, easeFactor, stability, lapses, reps, lastReviewAt
ReviewLog.sq       ← لاگ هر مرور: id, wordId, grade, elapsedMs, reviewedAt,
                      previousInterval, newInterval   ← منبع آمار و سینک
QuizResult.sq      ← نتیجه‌ی آزمون‌ها: id, deckId, mode, total, correct, takenAt
DailyStats.sq      ← تجمیع روزانه: date, reviewCount, newCount, correctRate, xpEarned
Streak.sq          ← استریک: currentStreak, longestStreak, lastActiveDate, freezeCount
Achievement.sq     ← دستاوردها: id, key, unlockedAt, progress
SyncHistory.sq     ← تاریخچه‌ی سینک (الگوی FinTrack)
```

نکات:

- **Soft delete** با `deletedAt` برای سازگاری با سینک (الگوی FinTrack).
- همه‌ی زمان‌ها epoch millis (UTC)؛ نمایش جلالی/میلادی در لایه‌ی UI.
- `ReviewLog` منبع حقیقت آمار است؛ `DailyStats` فقط cache تجمیعی.
- مدل‌های دامنه (`Word`, `Deck`, `SrsCard`, ...) در `:core:common` مانند `Transaction` فین‌ترک.

---

## ۸. موتور مرور با فاصله (SRS)

ماژول `:core:srs` — قلب واژه‌بان و معادل نقش `:core:money`/`:core:jalali` در فین‌ترک (منطق دامنه‌ی خالص و مستقل):

```kotlin
enum class ReviewGrade { AGAIN, HARD, GOOD, EASY }

sealed interface CardState { /* New, Learning, Review, Relearning */ }

interface SrsScheduler {
    fun schedule(card: SrsCardSnapshot, grade: ReviewGrade, now: Instant): SrsCardSnapshot
    fun isDue(card: SrsCardSnapshot, now: Instant): Boolean
}
```

- **الگوریتم پیش‌فرض:** SM-2 بهبود‌یافته (interval, easeFactor, lapses) — ساده، شناخته‌شده، تست‌پذیر.
- اینترفیس `SrsScheduler` طوری طراحی می‌شود که بعداً **FSRS** بدون تغییر لایه‌های دیگر جایگزین شود.
- پارامترهای قابل‌تنظیم کاربر (در `:core:preferences`): تعداد واژه‌ی جدید روزانه، سقف مرور روزانه، ترتیب صف.
- **صف روزانه** در `BuildDailyQueueUseCase` (domain) ساخته می‌شود: کارت‌های due + سهمیه‌ی new، با interleaving.
- پوشش تست واحد ۱۰۰٪ برای این ماژول الزامی است.

---

## ۹. ناوبری (Navigation)

الگوی Type-Safe فین‌ترک با `@Serializable sealed class Screen` در `:composeApp`:

```kotlin
@Serializable
sealed class Screen {
    // تب‌های Bottom Bar
    @Serializable data class Home(val startReview: Boolean = false) : Screen()
    @Serializable data object Library : Screen()
    @Serializable data object Practice : Screen()
    @Serializable data object Profile : Screen()

    // صفحات داخلی
    @Serializable data class DeckDetail(val deckId: Long) : Screen()
    @Serializable data class WordDetail(val wordId: Long) : Screen()
    @Serializable data class ReviewSession(val deckId: Long? = null) : Screen()
    @Serializable data class Quiz(val deckId: Long, val mode: QuizMode) : Screen()
    @Serializable data object Dictionary : Screen()
    @Serializable data object Search : Screen()
    @Serializable data object Stats : Screen()
    @Serializable data object Achievements : Screen()
    @Serializable data object Settings : Screen()
    @Serializable data object Onboarding : Screen()
    @Serializable data object BackupExport : Screen()
}
```

- `AppNavigation.kt` + `VajehbanNavigationBar` (معادل `FintrackNavigationBar`).
- فرم‌های کوتاه (افزودن واژه، افزودن دسته) به‌صورت **BottomSheet** مانند `AddTransactionBottomSheet` فین‌ترک، نه صفحه‌ی جدا.

---

## ۱۰. تزریق وابستگی (DI)

الگوی Koin فین‌ترک:

- هر feature یک یا چند ماژول presentation دارد: `reviewPresentationModule`, `deckPresentationModule`, ...
- `:core:data` → `dataModule` (Repositoryها)، `:core:database` → `databaseModule` (Driver per-platform + DataSourceها)، `:core:network` → `networkModule`.
- تجمیع همه در `:composeApp` (`App.kt` → `startKoin`).
- ViewModelها با `org.koin.core.module.dsl.viewModel` ثبت و با `koinViewModel()` در Screen تزریق می‌شوند.

---

## ۱۱. دیزاین‌سیستم و پشتیبانی RTL

ماژول `:core:designsystem`:

- `VajehbanTheme` (معادل `FintrackTheme`) + `LocalSpacing` + تایپوگرافی فارسی (فونت وزیرمتن/یکان‌بخ از compose-resources)
- **RTL first**: اپ فارسی‌زبان است؛ `LayoutDirection.Rtl` پیش‌فرض، اما محتوای واژه‌ها (انگلیسی/آلمانی/...) LTR — کامپوننت `BidiText` برای متن دوجهته
- کامپوننت‌های اشتراکی: `VajehbanCard`, `FlashCard` (انیمیشن flip), `GradeButtonsRow`, `ProgressRing`, `StreakBadge`, `EmptyState`, `VajehbanTopBar`
- تم روشن/تیره + انتخاب رنگ (الگوی ThemeSettings فین‌ترک)
- همه‌ی رشته‌ها و آیکن‌ها در compose-resources همین ماژول

پس از رسیدن فایل دیزاین به `docs/design/`، توکن‌های رنگ/فاصله/تایپوگرافی از آن استخراج و اینجا پیاده می‌شوند.

---

## ۱۲. بک‌اند و همگام‌سازی (Sync)

ماژول `:server` (Ktor Server) مانند فین‌ترک:

- **فاز اول:** فقط سینک پشتیبان (upload/download snapshot + `SyncHistory`) — همان الگوی `SyncRoutes` فین‌ترک
- **فاز دوم:** دسته‌های آماده‌ی عمومی (مثلاً «۵۰۴ واژه»، «تافل»، سطح‌بندی A1–C2) قابل دانلود از سرور
- **فاز سوم:** احراز هویت سبک + سینک incremental بر پایه‌ی `updatedAt`/`deletedAt`
- کلاینت: `:core:network` → `SyncService` (Ktor Client) و `:feature-share:sync` برای UI

اپ **Offline-first** است؛ سرور همیشه اختیاری.

---

## ۱۳. نقشه‌ی راه پیاده‌سازی — فاز به فاز

> قاعده‌ی فین‌ترک: بعد از هر فاز `./gradlew assembleDebug` (و `:composeApp:run` برای دسکتاپ) → تست دستی → commit. **هر فاز اپ را در حالت پایدار و قابل‌انتشار نگه می‌دارد.**

### فاز ۰ — اسکلت پروژه (Foundation)
- ساخت `settings.gradle.kts` با همه‌ی ماژول‌ها، Version Catalog (کپی و به‌روزرسانی از فین‌ترک)
- کانفیگ KMP targetها در همه‌ی ماژول‌ها (الگوی `core/domain/build.gradle.kts` فین‌ترک)
- `:composeApp` با یک صفحه‌ی خالی روی هر ۴ پلتفرم بیلد و اجرا شود
- راه‌اندازی Koin خالی + `VajehbanTheme` اولیه
- ✅ خروجی: اپ Hello-Vajehban روی Android/iOS/Desktop/Web

### فاز ۱ — هسته‌ی داده
- اسکیمای SQLDelight: `Language`, `Deck`, `Word`, `Example`, `Tag`, `WordTag`
- مدل‌های دامنه در `:core:common`، DataSourceها (`data-contract` + `database`)، Repositoryها (`domain` + `data`)
- UseCaseهای CRUD دسته و واژه + تست واحد
- ✅ خروجی: لایه‌ی داده‌ی تست‌شده بدون UI

### فاز ۲ — کتابخانه (Library)
- `:feature-share:deck` و `:feature-share:word`: لیست دسته‌ها، جزئیات دسته، افزودن/ویرایش واژه (BottomSheet)
- `:feature-container:library` + ناوبری و Bottom Bar واقعی
- ✅ خروجی: مدیریت کامل دسته و واژه

### فاز ۳ — موتور SRS و مرور
- `:core:srs` با تست کامل (SM-2)
- جدول‌های `SrsCard`, `ReviewLog` + مایگریشن
- `:feature-share:review`: جلسه‌ی فلش‌کارت (flip، گرید ۴دکمه‌ای، progress جلسه، صفحه‌ی خلاصه)
- `:feature-container:home`: صف امروز + دکمه‌ی شروع مرور
- ✅ خروجی: حلقه‌ی اصلی یادگیری کامل — **MVP**

### فاز ۴ — آزمون‌ها
- `:feature-share:quiz`: چندگزینه‌ای و تایپی (تطبیق و شنیداری در فاز ۷)
- `QuizResult` + اتصال نتیجه به SRS (پاسخ غلط → کارت due می‌شود)
- `:feature-container:practice`
- ✅ خروجی: دو مسیر تمرین

### فاز ۵ — آمار و گیمیفیکیشن
- `:feature-share:stats`: نمودار مرور روزانه، نرخ موفقیت، heatmap (تقویم جلالی/میلادی)
- `:feature-share:gamification`: استریک، XP، دستاوردها (الگوی `gamification` فین‌ترک)
- `DailyStats`, `Streak`, `Achievement`
- ✅ خروجی: حلقه‌ی انگیزشی

### فاز ۶ — نوتیفیکیشن و تنظیمات
- `:feature-share:notifications`: یادآور روزانه (expect/actual — الگوی `NotificationScheduler` فین‌ترک)
- `:feature-share:settings` + `:feature-container:profile`: تم، زبان، پارامترهای SRS، هدف روزانه
- `:feature-container:onboarding`: انتخاب زبان، هدف روزانه، دسته‌ی شروع
- ✅ خروجی: تجربه‌ی کامل شخصی‌سازی

### فاز ۷ — صدا و دیکشنری
- `:core:audio`: TTS با expect/actual (Android TTS / AVSpeechSynthesizer / Web SpeechSynthesis / JVM)
- `:feature-share:dictionary` + `:feature-share:search`
- حالت‌های آزمون شنیداری و تطبیق
- ✅ خروجی: تلفظ و جستجوی کامل

### فاز ۸ — پشتیبان‌گیری و سینک
- `:feature-share:backup-export`: Export/Import JSON و CSV (الگوی `backup-export` فین‌ترک)
- `:server` + `:feature-share:sync`: سینک snapshot + دسته‌های آماده
- ✅ خروجی: داده‌ی کاربر امن و قابل‌انتقال

### فاز ۹ — پرداخت فنی و انتشار
- بازبینی performance (صف‌های بزرگ، paging لیست واژه‌ها — الگوی `PageRequest` فین‌ترک)
- polish انیمیشن‌ها، حالت‌های خالی، خطاها
- آماده‌سازی store listing، آیکن، اسکرین‌شات
- ✅ خروجی: نسخه‌ی ۱.۰

---

## ۱۴. استراتژی تست

| لایه | نوع تست | پوشش هدف |
|---|---|---|
| `:core:srs` | Unit (commonTest) | ~۱۰۰٪ — بحرانی‌ترین منطق |
| `:core:domain` UseCases | Unit با Fake Repository | بالا |
| `:core:data` mappers | Unit | بالا |
| `:core:database` | تست کوئری با درایور in-memory JVM | کوئری‌های اصلی |
| ViewModelها | Unit با Turbine (state/effect) | جریان‌های اصلی |
| UI | Compose UI Test (اسموک روی جریان مرور) | حداقلی |

---

## ۱۵. قراردادهای توسعه

(مطابق `AGENTS.md` و `project_conventions.md` فین‌ترک)

- نام صفحه: `[Name]Screen.kt`؛ نام ViewModel: `[Name]ViewModel.kt`؛ Intent/State/Effect در همان فایل ViewModel
- پکیج‌ها: `com.kazemieh.vajehban.<module>`
- هر feature: `ui/<subfeature>/` + `di/`
- Repository: اینترفیس در domain، پیاده‌سازی `[Name]RepositoryImpl` در data
- UseCase: تک‌مسئولیتی با `operator fun invoke`؛ تجمیع در `[Domain]UseCaseGroup`
- رشته‌ها: فقط compose-resources + `UiText`
- کامیت‌ها: کوچک، فازمحور، پیام توصیفی
- برنچ‌ها: `feature/<phase>-<name>`، merge به `develop`

---

## ۱۶. ریسک‌ها و نکات فنی پلتفرمی

| ریسک | راهکار |
|---|---|
| درایور SQLDelight روی Web (JS) محدودیت دارد | الگوی فین‌ترک: web-worker driver + IndexedDB؛ فیچرهای حجیم (audio) روی وب degrade می‌شوند |
| TTS کیفیت متفاوتی بین پلتفرم‌ها دارد | اینترفیس `PronunciationPlayer` در domain؛ fallback به فایل صوتی دانلودی از سرور |
| نوتیفیکیشن روی Web/Desktop | فقط Android/iOS در v1؛ اینترفیس مشترک با no-op |
| متن دوجهته (فارسی/لاتین) در فلش‌کارت | کامپوننت `BidiText` + تست بصری زودهنگام در فاز ۲ |
| تغییر الگوریتم SRS در آینده | اینترفیس `SrsScheduler` + نگهداری کامل `ReviewLog` برای بازمحاسبه |
| هم‌زمانی سینک و ویرایش آفلاین | soft-delete + `updatedAt` + استراتژی last-write-wins در v1 |

---

## پیوست — چک‌لیست شروع (فاز ۰)

- [ ] کپی `gradle/libs.versions.toml` از فین‌ترک و حذف وابستگی‌های مالی (jalali datepicker مالی، fastexcel، sms)
- [ ] ساخت ماژول‌ها طبق بخش ۴ با `build.gradle.kts` الگوبرداری‌شده از `core/domain` فین‌ترک
- [ ] راه‌اندازی CI (بیلد اندروید + تست‌های commonTest)
- [ ] قراردادن فایل دیزاین در `docs/design/` و تطبیق فازها با آن
- [ ] ساخت `AGENTS.md` (انجام شد — کنار همین سند)
