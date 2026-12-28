# Vajehban Dictionary ETL Builder (`tools/dict-builder/`)

این ابزار خط لوله‌ی ساخت دیتابیس آفلاین دیکشنری آلمانی↔فارسی (`vajehban_dict_core.db` و `vajehban_dict_full.db`) از منابع آزاد و قانونی است.

## دانلود منابع رایگان
1. **Kaikki.org German JSONL:** https://kaikki.org/dictionary/German/ (`kaikki.org-dictionary-German.jsonl`)
2. **Tatoeba (`sentences.csv` + `links.csv`):** https://tatoeba.org/en/downloads
3. **Goethe CEFR & Frequency CSV:** https://github.com/Adityav20/vocabforge-cefr-german

## اجرا
```bash
python3 build_dict.py \
  --kaikki raw_downloads/kaikki.org-dictionary-German.jsonl \
  --cefr raw_downloads/cefr_vocabulary.csv \
  --tatoeba-sentences raw_downloads/sentences.csv \
  --tatoeba-links raw_downloads/links.csv \
  --max-entries 25000 \
  --out vajehban_dict_core.db
```
