# واژه‌بان (Vajehban)

A modern **multiplatform German-learning super-app** for Persian speakers — 5-Box Leitner + FSRS v5 spaced repetition, Word Bag, 4-skill exams, 36+ practice drills & games, CEFR A1–B2 lessons, Goethe/Telc/Einbürgerungstest simulators, 4-color interactive reader, offline German↔Persian dictionary with conjugation/compound splitting, 14 AI learning tools, and courses.

اپلیکیشن چندپلتفرمی یادگیری زبان آلمانی: جعبه‌ی لایتنر ۵ خانه‌ای + الگوریتم هوشمند FSRS، کیف لغت، آزمون چهارمهارته، موتور تمرین با ۳۶+ نوع تمرین و بازی، مسیر آموزش A1–B2 و کتاب‌های مرجع، شبیه‌ساز آزمون‌های رسمی، کتابخانه‌ی غوطه‌وری ۴ رنگ، دیکشنری آفلاین جامع آلمانی↔فارسی، استودیوی هوش مصنوعی (۱۴ قابلیت) و دوره‌ها.

## Platforms

- Android (`:app`) · iOS (`VajehbanKit` XCFramework) · Desktop (`:composeApp` JVM) · Web (`:composeApp` JS) · Backend (`:server` Ktor)

## Tech Stack

- **Kotlin Multiplatform (2.4.x)** + **Compose Multiplatform (1.10.x / Material 3)**
- **Modular Clean Architecture** + **MVI** (`State` / `Intent` / `Effect`)
- **Koin 4** · **SQLDelight 2** · **Ktor 3 Client & Server** · **Coroutines/Flow** · **kotlinx-datetime** · **multiplatform-settings**
- Gradle KTS + Version Catalog (`gradle/libs.versions.toml`)

## Build & Test

```bash
# Run all core, feature, and server unit tests
./gradlew jvmTest :server:test

# Build Android Debug APK
./gradlew :app:assembleDebug

# Run Desktop app
./gradlew :composeApp:run

# Run Ktor backend server
./gradlew :server:run
```

## Docs

- 📐 [سند معماری و پلن پیاده‌سازی ۵۱ فازه](docs/ARCHITECTURE_PLAN.md)
- 📊 [گزارش بنچمارک جامع ۱۱۴ اپلیکیشن آموزش زبان + منابع رایگان دیکشنری + معماری AI](docs/BENCHMARK_REPORT.md)
- 🎨 [دیزاین کامل (hifi handoff)](docs/design/design_handoff_vazheban/README.md)
- 🤖 [قراردادهای توسعه (AGENTS.md)](AGENTS.md)
- 📜 [منابع رایگان و مجوزهای آزاد (Attribution)](docs/ATTRIBUTION.md)
- 📋 [تصمیم‌های خودکار و چک‌لیست تست دستی](docs/MANUAL_TEST_AND_DECISIONS.md)

## Status

بازطراحی و گسترش محتوا در مرحلهٔ پذیرش است. پیشرفت هر ۱۳۲ ردیف رابط، نتیجهٔ بررسی هر دو تم و موارد باز در [گزارش بازطراحی](docs/design/redesign-v2/IMPLEMENTATION_STATUS.md) ثبت می‌شود. وضعیت ۲۶ مرحلهٔ محتوا و معیارهای انتشار در [گزارش پذیرش محتوا](docs/content/RELEASE_STATUS.md) آمده است. گزارش آزمون‌ها و تصمیم‌های نسخهٔ پایه در [مستند آزمون دستی](docs/MANUAL_TEST_AND_DECISIONS.md) در دسترس است.
