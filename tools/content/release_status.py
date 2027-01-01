"""Render one row per acceptance decision using the project backlog and evidence notes."""
import argparse
import csv
import json
import sys
from pathlib import Path
from collections import Counter

from check_design_map import ROOT, read_csv

FOLDER = ROOT / "docs/content"


def render():
    backlog = read_csv(FOLDER / "BACKLOG.csv")
    mappings = read_csv(FOLDER / "DESIGN_MAP.csv")
    with (FOLDER / "ACCEPTANCE_NOTES.tsv").open(encoding="utf-8") as file:
        notes = list(csv.DictReader(file, delimiter="\t"))
    ids = [f"B{number:02}" for number in range(1, 27)]
    if any([row[key] for row in rows] != ids for rows, key in (
        (backlog, "id"), (mappings, "content_id"), (notes, "id"),
    )):
        raise ValueError("Expected a note and design mapping for each stage")
    statuses = {item["id"]: item["status"] for item in backlog}
    counts = Counter(statuses.values())
    labels = {"done": "تکمیل‌شده", "partial": "بخشی اجرا شده", "planned": "در صف"}
    output = [
        "# وضعیت پذیرش ۲۶ مرحلهٔ محتوا", "",
        f"از ۲۶ ردیف، **{counts['done']} ردیف تکمیل شده** و "
        f"**{counts['partial']} ردیف بخشی اجرا شده** است. ردیف‌های در صف {counts['planned']} موردند.", "",
        "معیارهای اصلی در [جدول کارها](BACKLOG.csv) و وضعیت طراحی در "
        "[گزارش ۱۳۲ ردیف](../design/redesign-v2/IMPLEMENTATION_STATUS.md) آمده‌اند.",
        "جزئیات و روش تکرار آزمون‌ها در [گزارش اجرا](IMPLEMENTATION.md) و "
        "[پروندهٔ شواهد](evidence/README.md) قابل دسترسی‌اند. "
        "[پیگیری مرحله‌های باز](CONTENT_FOLLOWUP.md) شواهد تازهٔ هر ردیف را نشان می‌دهد.", "",
        "|مرحله|کار|وضعیت|ردیف‌های طرح|پیش‌نیازهای باز|شاهد فعلی|باقی‌مانده|",
        "|---|---|---|---|---|---|---|",
    ]
    for item, mapping, note in zip(backlog, mappings, notes, strict=True):
        status = item["status"]
        remaining = note["remaining"]
        if not note["evidence"].strip() or (remaining == "—") != (status == "done"):
            raise ValueError(f"Evidence or remaining work inconsistent for {item['id']}")
        parents = item["depends_on"].split()
        if any(parent not in statuses or parent >= item["id"] for parent in parents):
            raise ValueError(f"Invalid dependency for {item['id']}")
        pending = " ".join(parent for parent in parents if statuses[parent] != "done") or "—"
        fields = (item["id"], item["deliverable"], labels[status], mapping["design_rows"],
                  pending, note["evidence"], remaining)
        if any(not field.strip() or "|" in field for field in fields):
            raise ValueError(f"Invalid table cell for {item['id']}")
        output.append("|" + "|".join(fields) + "|")
    inventory = json.loads((FOLDER / "current.json").read_text(encoding="utf-8"))
    output.extend([
        "", "## پوشش بسته‌های آموزشی آفلاین", "",
        "شمار درس‌ها از بسته‌های تألیفی می‌آید. هر واحد پنج درس دارد. "
        "فعالیت‌های ساخته‌شده از یک موقعیت و سؤال‌های مستقل در شمارش جدا هستند.",
        "", "|سطح|واحد از ۱۰|درس از ۵۰|موقعیت تألیفی|فعالیت بستهٔ آموزشی|موضوع دستور|شنیدنی تألیفی|",
        "|---|---:|---:|---:|---:|---:|---:|",
    ])
    for level in ("A1", "A2", "B1", "B2", "C1", "C2"):
        pack = inventory[level.lower() + "_pack"]
        units = pack["units"]
        exercises = pack["exchange_exercises"] + pack.get("cafe_questions", 0)
        grammar = inventory["grammar_levels"].get(level, 0)
        spoken = inventory["authored_listening_levels"].get(level, 0)
        output.append(f"|{level}|{units}|{units * 5}|{pack['authored_exchanges']}|{exercises}|{grammar}|{spoken}|")

    output.extend([
        "",
        f"{inventory['a1_grammar_questions']} سؤال مستقل دستور A1، "
        f"{inventory['a2_grammar_questions']} سؤال مستقل دستور A2، "
        f"{inventory['b1_grammar_questions']} سؤال مستقل دستور B1، "
        f"{inventory['b2_grammar_questions']} سؤال مستقل دستور B2، "
        f"{inventory['c1_grammar_questions']} سؤال مستقل دستور C1، "
        f"{inventory['c2_grammar_questions']} سؤال مستقل دستور و کاربرد C2 و "
        f"{inventory['placement']} سؤال تعیین سطح A1 تا B2 جداگانه در دسترس‌اند. "
        f"شبیه‌ساز {inventory['short_reading_forms']['forms']} فرم کوتاه خواندن با "
        f"{inventory['short_reading_forms']['questions']} سؤال و بانک جداگانهٔ "
        f"{inventory['advanced_practice_questions']} سؤال تمرینی C1 و C2 دارد. "
        "انتخاب سطح پیشرفته دستی است و نتیجهٔ تمرین صرفاً عملکرد همان جلسه را گزارش می‌کند.",
        "", "## شواهد آزمون و انتشار", "",
        "[ممیزی نسخه و معیارهای باقی‌مانده](evidence/RELEASE_AUDIT.md)، "
        "خلاصهٔ [آزمون‌های JVM، سرور، iOS و مرورگر](evidence/gradle.json)، "
        "[حقوق و انتساب](SOURCES.md#کنترل-پیش-از-انتشار)، "
        "[نصب و بازگشت نسخه](evidence/INSTALL.md) و "
        "[بررسی رابط و دسترس‌پذیری](../design/redesign-v2/IMPLEMENTATION_STATUS.md) قابل بررسی‌اند.",
    ])
    return "\n".join(output) + "\n"


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Check the tracked report matches its data")
    args = parser.parse_args()
    report = render()
    if args.check:
        if report != (FOLDER / "RELEASE_STATUS.md").read_text(encoding="utf-8"):
            raise SystemExit("RELEASE_STATUS.md needs regeneration")
        print("Verified evidence, status, dependencies, and design mapping for all 26 stages.")
    else:
        sys.stdout.write(report)
