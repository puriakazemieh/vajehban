# بررسی و ادغام مدل TinyASR تلگرام در واژه‌بان

## ۱. مدل منتشرشده‌ی تلگرام چیست؟
مدل متن‌باز سبک و آفلاین تلگرام با نام **TinyASR** منتشر شده است:
- **مخزن کد (Rust / C API / WASM):** [مخزن رسمی TinyASR](https://github.com/dkaraush/tinyasr)
- **وزن‌های مدل (Hugging Face):** [وزن‌های رسمی تلگرام](https://huggingface.co/TelegramMessenger/TinyASR)
- **مجوز کد و وزن‌های رسمی:** `Apache-2.0` در کارت مدل و مخزن کد ثبت شده است. [مجوز مدل](https://huggingface.co/TelegramMessenger/TinyASR/blob/main/LICENSE) · [مجوز موتور](https://github.com/dkaraush/tinyasr/blob/main/LICENSE)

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

## وضعیت ممیزی انتشار

جایگزین فعلی رونویسی تولید نمی‌کند. واکشی مستقیم از محیط ساخت به مهلت زمانی رسید. فهرست رسمی، نسخهٔ ۱۰ آلمانی را در بستهٔ `fr-de.tzf.gz` و فارسی را در `fa.tzf.gz` نشان می‌دهد. اندازه‌های گزارش‌شدهٔ مدل‌ها ۳۰٫۸ و ۳۴٫۲ مِبی‌بایت‌اند. [فهرست مدل‌ها](https://huggingface.co/TelegramMessenger/TinyASR/blob/main/models.json) · [کارت مدل](https://huggingface.co/TelegramMessenger/TinyASR) وزن و باینری بومی به برنامه یا بستهٔ انتشار اضافه نشدند. برای دریافت اختیاری، رسید نسخهٔ معیار، اندازه، صحت فایل و شرایط توزیع هر باینری و وزن باید ثبت شوند. آزمون دقت به صدای نمونهٔ مجاز آلمانی و فارسی و مقایسه با متن مرجع نیاز دارد. [ممیزی انتشار](RELEASE_READINESS_AUDIT.md)

فهرست رسمی، نسخهٔ هر دو مدل را ۱۰ اعلام می‌کند. مقادیر SHA-256 زیر از صفحهٔ ناشر ثبت شده‌اند. صحت بایت‌های دانلودشده در این محیط هنوز بررسی نشده است.

| زبان | فایل رسمی | حجم اعلام‌شده | SHA-256 منتشرشده |
|---|---|---:|---|
| آلمانی، مشترک با فرانسوی | [fr-de.tzf.gz](https://huggingface.co/TelegramMessenger/TinyASR/blob/main/models/fr-de.tzf.gz) | ۳۲٫۳ مگابایت | `bad824503ae2250abab9004e36e863746e540209e01200a2294314e185a6b226` |
| فارسی | [fa.tzf.gz](https://huggingface.co/TelegramMessenger/TinyASR/blob/main/models/fa.tzf.gz) | ۳۵٫۸ مگابایت | `88dce8f9af55e337f325834222808017fe5764a35e5a8ac52375b4779808e71f` |

## ۳. وضعیت پیاده‌سازی در پروژه
در ماژول `:core:audio`:
- فایل [TinyAsrEngine.kt](../core/audio/src/commonMain/kotlin/com/kazemieh/vajehban/audio/TinyAsrEngine.kt) اضافه و در `audioModule` با Koin تزریق شد (`TinyAsrCatalog`، `TinyAsrModelPack`، `AsrWordTimestamp`، `AsrTranscription`، `TinyAsrEngine` و `FallbackTinyAsrEngine`).
- تست واحد [TinyAsrEngineTest.kt](../core/audio/src/commonTest/kotlin/com/kazemieh/vajehban/core/audio/TinyAsrEngineTest.kt) اضافه شد.

## ۴. مراحل فعال‌سازی Runtime بومی (در صورت تمایل به باندل‌کردن باینری‌ها)
1. کامپایل کتابخانه‌ی Rust (`dkaraush/tinyasr`) با `cargo-ndk` برای `arm64-v8a` / `armeabi-v7a` (`libtinyasr.so`) و `XCFramework` برای iOS و `WASM` برای وب.
2. دانلود وزن‌های `INT4` زبان آلمانی (`de`) و فارسی (`fa`) از مخزن وزن‌ها. اندازه و نسخه را پیش از تعریف بستهٔ دانلود در برنامه ثبت کنید.
3. نوشتن `NativeTinyAsrEngine` (JNI در `androidMain` و C-interop در `iosMain`) که اینترفیس `TinyAsrEngine` را پیاده‌سازی می‌کند و در `audioModule` جایگزین `FallbackTinyAsrEngine` می‌شود.
