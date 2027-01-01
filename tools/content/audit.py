"""Measure completed editorial decisions separately from self-review."""
from collections import Counter, defaultdict
import csv
import json
import math
from pathlib import Path
import sys

from review import ROOT, catalogue_entries, worksheet


def finish_counts(counts):
    reviewed = counts["reviewed"]
    return dict(examples=counts["examples"], reviewed=reviewed,
                pending=counts["examples"] - reviewed,
                accepted=counts["accept"], revise=counts["revise"], rejected=counts["reject"],
                minutes=counts["minutes"] if reviewed else None,
                rejection_rate=counts["reject"] / reviewed if reviewed else None)


def metrics(rows):
    entries = catalogue_entries()
    expected = list(worksheet(entries))
    if len(rows) != len(expected):
        raise ValueError("missing or extra rows")
    per_catalogue = defaultdict(Counter)
    for row, ref in zip(rows, expected):
        if any(row[k] != ref[k] for k in ref if ref[k]):
            raise ValueError("stale example " + ref["sense_id"])
        counts = per_catalogue[entries[row["legacy_id"]][2]]
        counts["examples"] += 1
        if not any(row[k] for k in ("decision", "reviewer", "minutes", "correction")):
            continue
        if row["decision"] not in ("accept", "revise", "reject") or not row["reviewer"].strip():
            raise ValueError("missing decision or reviewer")
        duration = float(row["minutes"])
        if not math.isfinite(duration) or duration <= 0:
            raise ValueError("invalid time")
        if row["decision"] != "accept" and not row["correction"].strip():
            raise ValueError("explain changes or rejection")
        counts["reviewed"] += 1
        counts[row["decision"]] += 1
        counts["minutes"] += duration
    total = sum(per_catalogue.values(), Counter())
    return dict(source="bundled", **finish_counts(total), catalogues={
        name: finish_counts(counts) for name, counts in sorted(per_catalogue.items())
    })


if __name__ == "__main__":
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "docs/content/REVIEW.csv"
    with path.open(encoding="utf-8-sig") as f:
        print(json.dumps(metrics(list(csv.DictReader(f))), indent=2))
