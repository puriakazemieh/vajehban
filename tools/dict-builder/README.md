# Vajehban Dictionary ETL Builder (`tools/dict-builder/`)

این ابزار خط لوله‌ی ساخت دیتابیس آفلاین دیکشنری آلمانی↔فارسی (`vajehban_dict_core.db` و `vajehban_dict_full.db`) از منابع آزاد و قانونی است.

> وضعیت فعلی آزمایشی است. [برنامه و محدودیت‌های ورود داده](../../docs/content/README.md) را پیش از ساخت بسته بخوانید. این ابزار هنوز `pes` و پیوند معکوس Tatoeba را نمی‌خواند و شناسهٔ منبع و حقوق هر رکورد را نگه نمی‌دارد. مثال زیر قرارداد ورودی محلی را نشان می‌دهد. خروجی مستقیم آن مناسب انتشار نیست.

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
