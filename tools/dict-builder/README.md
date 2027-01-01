# Vajehban Dictionary ETL Builder (`tools/dict-builder/`)

این ابزار خط لوله‌ی ساخت دیتابیس آفلاین دیکشنری آلمانی↔فارسی (`vajehban_dict_core.db` و `vajehban_dict_full.db`) از منابع آزاد و قانونی است.

> وضعیت فعلی آزمایشی است. [برنامه و محدودیت‌های ورود داده](../../docs/content/README.md) را پیش از ساخت بسته بخوانید. ابزار pes و fas و دو جهت پیوند را می‌پذیرد. مثال‌های بدون صاحب نیز در صف بررسی باقی می‌مانند. مثال زیر قرارداد ورودی محلی را نشان می‌دهد. خروجی مستقیم آن مناسب انتشار نیست.

## تهیهٔ ورودی آزمایشی
1. **Kaikki.org German JSONL:** [دادهٔ خام](https://kaikki.org/dictionary/rawdata.html) پس از تبدیل به قالب ورودی و آزمون نسخه.
2. **Tatoeba (`sentences.csv` + `links.csv`):** https://tatoeba.org/en/downloads
3. **CEFR و بسامد** فایل محلی با منشأ معلوم و تأیید مدرس. VocabForge فهرست رسمی گوته نیست.

## اجرا
```bash
python3 build_dict.py \
  --kaikki raw_downloads/validated-german.jsonl \
  --cefr raw_downloads/cefr_vocabulary.csv \
  --tatoeba-sentences raw_downloads/sentences.csv \
  --tatoeba-links raw_downloads/links.csv \
  --max-entries 25000 \
  --out vajehban_dict_core.db
```

## ورود اولیه و گزارش ریزش

در همین پوشه این فرمان‌ها را با نسخه و ورودی محلی معتبر اجرا کنید. داده‌های بیرونی و صف تأیید را بیرون از مخزن نگه دارید.

```sh
python3 candidates.py wikidata 2469296485 /tmp/L2957.json /tmp/lexemes.jsonl
python3 candidates.py wiktextract 2026-10-30 /tmp/de.jsonl /tmp/entries.jsonl
python3 -m unittest
```

دادهٔ خام JSONL و gzip یا bz2، خروجی تک‌موجودیت Wikidata و dump سطر به سطر پشتیبانی می‌شوند. همهٔ رکوردهای خروجی pending هستند. برخورد سرواژه و نقش، نشانهٔ نیاز به تفکیک معنی است. کلید هش فقط برای تشخیص تکرار همان نسخه است. خروجی این مرحله مستقیماً ورودی build_dict.py نیست. ابتدا بازبینی و نگاشت معنی لازم است.

برای تولید نامزدهای بازبینی‌شدهٔ ۱۵هزار و ۲۵هزار سرواژه‌ای، [فرایند جداگانهٔ ساخت و سنجش](../../docs/content/evidence/DICTIONARY_SCALE.md) را ببینید. این فرایند از دادهٔ دارای مدارک بازبینی استفاده می‌کند و فایل آزمایشی حاصل از تبدیل‌کننده را مستقیماً وارد نمی‌کند.
