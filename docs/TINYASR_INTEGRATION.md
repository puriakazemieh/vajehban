# بررسی و ادغام مدل TinyASR تلگرام در واژه‌بان

## ۱. مدل منتشرشده‌ی تلگرام چیست؟
مدل متن‌باز سبک و آفلاین تلگرام با نام **TinyASR** منتشر شده است:
- **مخزن کد (Rust / C API / WASM):** https://github.com/dkaraush/tinyasr
- **وزن‌های مدل (Hugging Face):** https://huggingface.co/TelegramMessenger/TinyASR
- **مجوز:** `GPL-3.0` *(پیش از انتشار تجاری/اپ‌استور باید الزامات لایسنس GPL-3.0 بررسی شود)*

### مشخصات کلیدی
- **نوع مدل:** فقط **تبدیل صوت به متن (Speech-to-Text / ASR)** — برای خواندن متن نوشته با صدا (**TTS**) نیست.
- **پشتیبانی زبان:** **۷۵ زبان** (شامل **آلمانی `de`** و **فارسی `fa`**).
- **حجم فوق‌سبک:** کوانتایز `INT4` حدود **۳۰ تا ۳۸ مگابایت** برای هر زبان؛ مصرف رم حدود **۴۶ مگابایت**.
- **ماژول‌های همراه:**
  - `tinylid` (~۴ MB): تشخیص خودکار ۷۸ زبان گفتاری
  - `tinypar` (~۷۰۰ KB): بندبندی خودکار متن‌های طولانی
  - **Silero VAD** داخلی برای تشخیص شروع/پایان گفتار
  - خروجی با علائم نگارشی، حروف بزرگ و **زمان‌بندی کلمه‌به‌کلمه (Word-level timestamps)**

## ۲. نکته‌ی بسیار مهم درباره‌ی «خواندن متن و کلمات» (TTS vs STT)
- **TinyASR** برای **شنیدن و تبدیل صدای کاربر به متن (STT)** عالی است (مثل: تمرین تلفظ، شادوئینگ، دیکته‌ی صوتی، ورودی صوتی چت AI و استخراج متن از ویس).
- برای **خواندن نوشته‌ها و کلمات با صدای بلند (TTS)**، اپ هم‌اکنون از **`GermanTts`** آفلاین سیستم‌عامل (با صف پخش و بررسی زبان آلمانی روی Android/iOS) استفاده می‌کند. در آینده می‌توان در کنار آن یک موتور TTS عصبی آفلاین و سبک مثل **Piper TTS** یا **Kokoro TTS** را به‌صورت دانلود اختیاری اضافه کرد.

## ۳. وضعیت پیاده‌سازی در پروژه
در ماژول `:core:audio`:
- فایل [TinyAsrEngine.kt](file:///d:/Android/AndroidStudioProjects/vajehban/core/audio/src/commonMain/kotlin/com/kazemieh/vajehban/audio/TinyAsrEngine.kt) اضافه و در `audioModule` با Koin تزریق شد (`TinyAsrCatalog`، `TinyAsrModelPack`، `AsrWordTimestamp`، `AsrTranscription`، `TinyAsrEngine` و `FallbackTinyAsrEngine`).
- تست واحد [TinyAsrEngineTest.kt](file:///d:/Android/AndroidStudioProjects/vajehban/core/audio/src/commonTest/kotlin/com/kazemieh/vajehban/core/audio/TinyAsrEngineTest.kt) اضافه شد.

## ۴. مراحل فعال‌سازی Runtime بومی (در صورت تمایل به باندل‌کردن باینری‌ها)
1. کامپایل کتابخانه‌ی Rust (`dkaraush/tinyasr`) با `cargo-ndk` برای `arm64-v8a` / `armeabi-v7a` (`libtinyasr.so`) و `XCFramework` برای iOS و `WASM` برای وب.
2. دانلود وزن‌های `INT4` زبان آلمانی (`de`, ~۳۴ MB) و در صورت نیاز فارسی (`fa`) و `tinylid` از `TelegramMessenger/TinyASR` به حافظه‌ی داخلی اپ (توصیه: دانلود اختیاری درون‌اپ تا حجم APK کم بماند).
3. نوشتن `NativeTinyAsrEngine` (JNI در `androidMain` و C-interop در `iosMain`) که اینترفیس `TinyAsrEngine` را پیاده‌سازی می‌کند و در `audioModule` جایگزین `FallbackTinyAsrEngine` می‌شود.
