"""Measure completed editorial decisions separately from self-review."""
import csv
import json
import math
from pathlib import Path
import sys

from review import ROOT, worksheet


def metrics(rows):
    expected = list(worksheet())
    if len(rows) != len(expected):
        raise ValueError("missing or extra rows")
    rejected = reviewed = 0
    minutes = 0.0
    for row, ref in zip(rows, expected):
        if any(row[k] != ref[k] for k in ref if ref[k]):
            raise ValueError("stale example " + ref["sense_id"])
        if not any(row[k] for k in ("decision", "reviewer", "minutes", "correction")):
            continue
        if row["decision"] not in ("accept", "revise", "reject") or not row["reviewer"].strip():
            raise ValueError("missing decision or reviewer")
        duration = float(row["minutes"])
        if not math.isfinite(duration) or duration <= 0:
            raise ValueError("invalid time")
        if row["decision"] != "accept" and not row["correction"].strip():
            raise ValueError("explain changes or rejection")
        reviewed += 1
        rejected += row["decision"] == "reject"
        minutes += duration
    return dict(source="bundled", examples=len(rows), reviewed=reviewed,
                pending=len(rows)-reviewed, minutes=minutes if reviewed else None,
                rejection_rate=rejected/reviewed if reviewed else None)


if __name__ == "__main__":
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "docs/content/REVIEW.csv"
    with path.open(encoding="utf-8-sig") as f:
        print(json.dumps(metrics(list(csv.DictReader(f))), indent=2))
