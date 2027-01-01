"""Render one row per acceptance decision using the project backlog and evidence notes."""
import argparse
import csv
import sys
from pathlib import Path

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
    labels = {"done": "تکمیل‌شده", "partial": "بخشی اجرا شده", "planned": "در صف"}
    output = [
        "# وضعیت پذیرش ۲۶ مرحلهٔ محتوا", "",
        "معیارهای اصلی در [جدول کارها](BACKLOG.csv) و وضعیت طراحی در "
        "[گزارش ۱۳۲ ردیف](../design/redesign-v2/IMPLEMENTATION_STATUS.md) آمده‌اند.",
        "جزئیات و روش تکرار آزمون‌ها در [گزارش اجرا](IMPLEMENTATION.md) و "
        "[پروندهٔ شواهد](evidence/README.md) قابل دسترسی‌اند.", "",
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
