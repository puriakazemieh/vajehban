"""Build the offline Persian content report from tracked evidence."""
import csv
from html import escape
import json
from pathlib import Path

HERE = Path(__file__).resolve().parents[2] / "docs/content/evidence"


def read(path):
    return json.loads((HERE / path).read_text())


def fa(value):
    return str(value).translate(str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹"))


def link(path, title):
    if not (HERE / path).is_file():
        raise ValueError(path)
    return f'<a href="{path}">{escape(title)}</a>'


def build():
    with (HERE / "../BACKLOG.csv").open() as f:
        rows = list(csv.DictReader(f))
    assert [r["id"] for r in rows] == [f"B{i:02}" for i in range(1, 27)]
    states = dict(done="تکمیل‌شده", partial="در حال اجرا", planned="در صف")
    current = read("../current.json")
    tests = read("gradle.json")
    review = read("review.json")
    probe = read("search.json")
    table = "".join(f'<tr><td dir="ltr">{r["id"]}</td><td>{escape(r["deliverable"])}</td>'
                    f'<td>{escape(r["acceptance"])}</td><td class="{r["status"]}">{states[r["status"]]}</td></tr>'
                    for r in rows)
    counts = " · ".join(f'{fa(sum(r["status"] == key for r in rows))} {label}' for key, label in states.items())
    tests_table = "".join(f'<tr><td dir="ltr">{escape(key)}</td><td>{fa(row["tests"])}</td>'
                          f'<td>{fa(row["failures"]+row["errors"])}</td><td>{fa(row["skipped"])}</td></tr>'
                          for key, row in tests.items())
    library = current["library"]
    workplace = current["workplace"]
    return f"""<!doctype html>
<html lang="fa" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>پروندهٔ محتوای واژه‌بان</title>
<style>
:root{{color-scheme:light dark;--ink:#192337;--paper:#f8fafc;--accent:#4338ca;--line:#cbd5e1;--ok:#047857}}
@media(prefers-color-scheme:dark){{:root{{--ink:#eef2ff;--paper:#111827;--line:#475569;--accent:#c7d2fe;--ok:#6ee7b7}}}}
body{{margin:auto;max-width:960px;padding:3vw;font:16px/2 Tahoma,Arial,sans-serif;background:var(--paper);color:var(--ink)}}
a,.partial,h2{{color:var(--accent)}} .done{{color:var(--ok)}} a{{display:inline-block;margin-inline-end:1em}}
table{{width:100%;border-collapse:collapse}} td,th{{text-align:start;border-bottom:1px solid var(--line);padding:.5em}}
section{{overflow:auto}} img{{max-width:100%;height:auto}} figure{{margin:0}} .shots{{display:grid;gap:1em;grid-template-columns:repeat(auto-fit,minmax(160px,1fr))}}
</style>
<main><h1>پروندهٔ محتوای واژه‌بان</h1><strong>{counts}</strong>
<p>پذیرش نهایی باز است. آمار از کاتالوگ و شواهد ثبت‌شده خوانده می‌شود.</p>
{link("../CONTENT_FOLLOWUP.md","پیگیری مرحله‌های باز")}{link("../INTEGRATED.md","پلن یکپارچهٔ محتوا و طرح")}{link("../IMPLEMENTATION.md","گزارش تغییرات")}{link("../BACKLOG.csv","جدول اجرا")}{link("../RELEASE_STATUS.md","پذیرش ۲۶ مرحله")}{link("../current.json","موجودی")}
<h2>کتابخانه و فرهنگ</h2>
<p>{fa(current["dictionary"]["searchable_headwords"])} سرواژهٔ قابل جست‌وجو · {fa(current["dictionary"]["examples"])} مثال تألیفی ·
{fa(library["GrammarTopicUi"])} موضوع دستور · {fa(library["ReadingStoryUi"])} خواندنی · {fa(library["AudioSongOrPodcastUi"])} شنیدنی ·
{fa(current["animated_dialogues"]["clips"])} پویانمایی زیرنویس‌دار با
{fa(current["animated_dialogues"]["questions"])} پرسش درک مطلب</p>
<p>{fa(workplace["dialogues"])} مکالمهٔ شغلی، {fa(workplace["documents"])} سند تمرینی،
{fa(workplace["roleplays"])} نقش‌آفرینی و {fa(current["exam_supplemented_forms"])} فرم دارای تمرین تکمیلی</p>
<p>از {fa(review["examples"])} مثال پایلوت، برای {fa(review["reviewed"])} مثال تصمیم بازبین مستقل ثبت شده است. آزمون هفت‌روزه هنوز اجرا نشده است.</p>
{link("EDITORIAL.md","بازخوانی داخلی")}{link("EDITS.csv","اصلاحات")}{link("../REVIEW.csv","کاربرگ")}
{link("../PILOT_PROTOCOL.md","رضایت و آزمون")}{link("../OBSERVATIONS.csv","فرم خام")}
<h2>منشأ و نسخه</h2>
<p>رسیدها نسخه و تغییرات را ثبت می‌کنند. مجوز هر دادهٔ همراه اپ در سند همان بسته ثبت می‌شود.</p>
{link("BUNDLED_DICTIONARY.md","منبع و مجوز فرهنگ همراه اپ")}{link("sources/local.json","فایل‌های پروژه")}{link("sources/receipt.json","سه نمونهٔ خارجی")}{link("../SOURCES.md","فهرست منابع")}
<h2>آزمون‌های نرم‌افزاری</h2>
<section><table><thead><tr><th>هدف</th><th>آزمون</th><th>خطا یا شکست</th><th>اجرا نشده</th></tr></thead><tbody>{tests_table}</tbody></table></section>
<p>در {fa(probe["synthetic_queries"])} جست‌وجوی تولیدشده از {fa(probe["entries"])} مدخل، در {fa(probe["missing"])} مورد نتیجهٔ مورد انتظار غایب بود. آزمون عملکرد روی مجموعهٔ تألیفی فرهنگ اجرا شده است.</p>
{link("gradle.json","نتایج Gradle")}{link("followup-search.json","سنجش دوبارهٔ جست‌وجو")}{link("INSTALL.md","آزمون نصب")}
{link("../../design/redesign-v2/evidence/study-pack-rollback-paired.jpg","بازگشت بستهٔ درس در دو تم")}
<h2>تصاویر آزمون</h2>
{link("../../design/redesign-v2/evidence/pass185-108.jpg","مقایسهٔ بسته‌های مهاجرت")}
{link("../../design/redesign-v2/evidence/pass185-workplace.jpg","بستهٔ شغلی در دو تم")}
{link("../../design/redesign-v2/evidence/pass188-chapter.jpg","داستان فصل‌دار در دو تم")}
{link("../../design/redesign-v2/evidence/pass188-parallel.jpg","خواندن هم‌زمان در دو تم")}
{link("../../design/redesign-v2/evidence/pass188-compact.jpg","نمای فشرده در دو تم")}
{link("REGIONAL.md","پشتوانهٔ واژه‌های منطقه‌ای")}{link("DICTIONARY_SCALE.md","ساخت و آزمون فرهنگ‌های حجیم")}
{link("../../design/redesign-v2/evidence/c2-three-chapters.jpg","داستان سه‌فصلی C2")}
{link("../../design/redesign-v2/evidence/clip-bilingual-paired.jpg","پویانمایی زیرنویس‌دار در دو تم")}
{link("../../design/redesign-v2/evidence/clip-comprehension-paired.jpg","بازخورد پرسش پویانمایی در دو تم")}
{link("../../design/redesign-v2/evidence/a2-clinic-reading.jpg","خواندنی قرار درمانگاه در دو تم")}
{link("../../design/redesign-v2/evidence/a2-transit-paired.jpg","خواندنی مسیر جایگزین در دو تم")}
{link("../../design/redesign-v2/evidence/a2-building-paired.jpg","خواندنی همسایه و ساختمان در دو تم")}
{link("../../design/redesign-v2/evidence/b1-roommate-paired.jpg","خواندنی حل اختلاف هم‌خانه در دو تم")}
{link("../../design/redesign-v2/evidence/a1-grammar-bank-paired.jpg","بانک دستور A1 در دو تم")}
{link("../../design/redesign-v2/evidence/a1-grammar-feedback-paired.jpg","بازخورد دستور A1 در دو تم")}
{link("../../design/redesign-v2/evidence/a2-grammar-feedback-paired.jpg","بازخورد دستور A2 در دو تم")}
{link("../../design/redesign-v2/evidence/b1-grammar-feedback-paired.jpg","بازخورد دستور B1 در دو تم")}
{link("../../design/redesign-v2/evidence/b2-grammar-feedback-paired.jpg","بازخورد دستور B2 در دو تم")}
{link("../../design/redesign-v2/evidence/c1-grammar-feedback-paired.jpg","بازخورد دستور C1 در دو تم")}
{link("../../design/redesign-v2/evidence/c2-grammar-feedback-paired.jpg","بازخورد تمرین C2 در دو تم")}
{link("../../design/redesign-v2/evidence/regional-packs-paired.jpg","مقایسهٔ منطقه‌ای در دو تم")}
{link("../../design/redesign-v2/evidence/short-a1-exam-report.jpg","کارنامهٔ فرم کوتاه")}
{link("../../design/redesign-v2/evidence/advanced-c2-listening.jpg","تمرین شنیداری C2")}
<div class="shots">
{''.join(f'<figure><img src="{p}.png" alt="{label}"><figcaption>{link(p+".png",label)}</figcaption></figure>' for p,label in (("b09start","درس کافه"),("b09answer","پاسخ درس"),("b09bank","معنی بانک"),("b09bench","معنی نیمکت"),("b09savedBank","کارت ذخیره‌شده"),("Light-cafeListening","شنیدن در تم روشن"),("Dark-cafeListening","شنیدن در تم تیره")))}
</div><h2>معیارهای تحویل</h2><section><table><thead><tr><th>کد</th><th>موضوع</th><th>معیار</th><th>وضعیت</th></tr></thead><tbody>{table}</tbody></table></section></main></html>"""


if __name__ == "__main__":
    print(build())
