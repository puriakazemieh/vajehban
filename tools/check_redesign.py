"""Validate the local v2 handoff and tracker. This does not test the rendered UI."""
import argparse
import json
import re
from collections import Counter
from pathlib import Path

DESIGN = Path(__file__).resolve().parents[1] / "docs/design/redesign-v2"
COUNT = 132


def rows(markdown):
    return [
        [cell.strip() for cell in line.strip("|").split("|")]
        for line in markdown.splitlines() if re.match(r"^\|\s*[0-9]+\s*\|", line)
    ]


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--require-accepted", action="store_true",
                        help="Fail if either theme has outstanding rows.")
    args = parser.parse_args()
    tracker = (DESIGN / "IMPLEMENTATION_STATUS.md").read_text(encoding="utf-8")
    reference = rows((DESIGN / "SCREENS.md").read_text(encoding="utf-8"))
    status = rows(tracker)
    pages = json.loads((DESIGN / "vajehban-redesign.pen").read_text(encoding="utf-8"))["children"]
    require(len(pages) == 2, "Expected light and dark Pen pages")
    frames = [{f["id"]: f["name"] for f in p["children"]} for p in pages]
    require(len(reference) == len(status) == COUNT, "Incorrect number of rows")
    seen = set()
    sources = set()
    blocked, pending = [], []
    for i, (spec, row) in enumerate(zip(reference, status), 1):
        require(len(spec) == 6 and len(row) == 10 and all(row), f"Incomplete row {i}")
        require(spec[:2] == row[:2] and row[0] == str(i), f"Title or order mismatch at {i}")
        ids = re.findall(r"`([^`]+)`", row[2])
        require(ids == [cell.strip("`") for cell in spec[3:5]], f"Wrong IDs at {i}")
        for theme, frame in enumerate(ids):
            require(frame not in seen and frames[theme].get(frame) == row[1],
                    f"Duplicate or mismatched frame {frame} at {i}")
            seen.add(frame)
        source = re.search(r"\]\(([^)]+\.kt)\)", row[4])
        require(source, f"Missing Kotlin source at {i}")
        sources.add(source.group(1))
        for state in row[6:8]:
            require(state in {"مشاهده", "مسدود", "پذیرفته", "اولیه", "باز"},
                    f"Unknown status at {i}: {state}")
        if "مسدود" in row[6:8]:
            blocked.append(i)
        elif row[6:8] != ["پذیرفته", "پذیرفته"]:
            pending.append(i)
    links = set(re.findall(r"\]\((?!https?://)([^)]+)\)", tracker))
    for link in links:
        path = DESIGN / link.split("#")[0]
        require(path.is_file() and path.stat().st_size, f"Missing or empty file {path}")
    print(f"{COUNT} rows, {len(seen)} frames, {len(sources)} Kotlin files, "
          f"{sum(link.startswith('evidence/') for link in links)} evidence links")
    for theme, column in [("light", 6), ("dark", 7)]:
        print(theme, dict(Counter(r[column] for r in status)))
    print("Blocked rows", blocked)
    print("Other pending rows", len(pending))
    if args.require_accepted:
        require(not blocked and not pending, "Final acceptance is incomplete")


if __name__ == "__main__":
    main()
