"""Check each work item is linked to valid version 2 design rows."""
import csv
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def read_csv(path):
    with path.open(encoding="utf-8") as stream:
        return list(csv.DictReader(stream))


def check():
    content = ROOT / "docs/content"
    backlog = read_csv(content / "BACKLOG.csv")
    mapping = read_csv(content / "DESIGN_MAP.csv")
    report = (ROOT / "docs/design/redesign-v2/IMPLEMENTATION_STATUS.md").read_text(encoding="utf-8")
    rows = [int(number) for number in re.findall(r"^\|(\d+)\|", report, re.MULTILINE)]
    if rows != list(range(1, 133)):
        raise ValueError("Invalid design row sequence")
    if [row["id"] for row in backlog] != [row["content_id"] for row in mapping]:
        raise ValueError("Work items differ between backlog and design map")
    for item in mapping:
        numbers = []
        for token in item["design_rows"].split():
            first, sep, last = token.partition("-")
            end = int(last) if sep else int(first)
            numbers.extend(range(int(first), end + 1))
        if not numbers or numbers != sorted(set(numbers)) or any(n not in rows for n in numbers):
            raise ValueError(item["content_id"])
    print(f"{len(mapping)} content stages mapped to {len(rows)} design rows")


if __name__ == "__main__":
    check()
