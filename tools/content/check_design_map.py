"""Check each work item is linked to valid version 2 design rows."""
import argparse
from collections import Counter
import csv
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def read_csv(path):
    with path.open(encoding="utf-8") as stream:
        return list(csv.DictReader(stream))


def check(require_accepted=False):
    content = ROOT / "docs/content"
    backlog = read_csv(content / "BACKLOG.csv")
    mapping = read_csv(content / "DESIGN_MAP.csv")
    report = (ROOT / "docs/design/redesign-v2/IMPLEMENTATION_STATUS.md").read_text(encoding="utf-8")
    design = {
        int(row[0]): row[6:8]
        for line in report.splitlines() if re.match(r"^\|\d+\|", line)
        for row in [[cell.strip() for cell in line.strip("|").split("|")]]
    }
    rows = list(design)
    if rows != list(range(1, 133)):
        raise ValueError("Invalid design row sequence")
    if [row["id"] for row in backlog] != [row["content_id"] for row in mapping]:
        raise ValueError("Work items differ between backlog and design map")
    statuses = {row["id"]: row["status"] for row in backlog}
    if any(status not in {"done", "partial", "planned"} for status in statuses.values()):
        raise ValueError("Invalid content status")
    joint = []
    for item in mapping:
        numbers = []
        for token in item["design_rows"].split():
            first, sep, last = token.partition("-")
            end = int(last) if sep else int(first)
            numbers.extend(range(int(first), end + 1))
        if not numbers or numbers != sorted(set(numbers)) or any(n not in rows for n in numbers):
            raise ValueError(item["content_id"])
        if statuses[item["content_id"]] == "done" and all(design[n] == ["پذیرفته"] * 2 for n in numbers):
            joint.append(item["content_id"])
    print(f"{len(mapping)} content stages mapped to {len(rows)} design rows")
    print("Content status:", dict(Counter(statuses.values())))
    print(f"Jointly accepted stages: {len(joint)} of {len(mapping)}")
    if require_accepted and len(joint) != len(mapping):
        raise SystemExit("Joint acceptance is incomplete")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--require-accepted", action="store_true")
    check(parser.parse_args().require_accepted)
