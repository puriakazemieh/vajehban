"""Aggregate anonymous paired observations. Never infer results from lesson completion."""
import argparse
import csv
from datetime import date
import json
import math
from pathlib import Path
import re


def summary(rows):
    attempts = {}
    for row in rows:
        identifier = row["code"]
        if not re.fullmatch("P(?:0[1-9]|10)", identifier) or row["consent"] != "yes":
            raise ValueError("use anonymous codes and only include consenting participants")
        if identifier in attempts or row["group"] not in ("beginner", "intermediate"):
            raise ValueError("duplicate code or unknown group")
        elapsed = (date.fromisoformat(row["retest"]) - date.fromisoformat(row["initial"])).days
        if elapsed < 7 or date.fromisoformat(row["retest"]) > date.today():
            raise ValueError("follow-up must be completed at least a week later")
        values = [row[k] for k in ("baseline", "order", "change", "total", "assisted")]
        if any(x not in ("0", "1") for x in values):
            raise ValueError("incomplete observation")
        attempts[identifier] = (row["group"], int(values[0]), values[1:] == ["1", "1", "1", "0"])
    if len(attempts) != 10 or len({t[0] for t in attempts.values()}) != 2:
        raise ValueError("expected 10 participants across two groups")
    def tally(observations):
        return {
            "participants": len(observations),
            "baseline": sum(before for before, _ in observations),
            "independent_after_week": sum(after for _, after in observations),
            "improved": sum(after > before for before, after in observations),
            "declined": sum(after < before for before, after in observations),
        }

    total = tally([(before, after) for _, before, after in attempts.values()])
    return {
        **total, "target_met": total["independent_after_week"] >= 8,
        "groups": {
            group: tally([(before, after) for label, before, after in attempts.values() if label == group])
            for group in ("beginner", "intermediate")
        },
    }


def capacity(rows):
    by_kind = {}
    for row in rows:
        kind = row["artifact"].strip()
        minutes = float(row["minutes"])
        produced = int(row["produced"])
        accepted = int(row["accepted"])
        if not kind or not math.isfinite(minutes) or minutes <= 0 or not 0 <= accepted <= produced:
            raise ValueError("invalid observed production batch")
        stats = by_kind.setdefault(kind, dict(batches=0, minutes=0, produced=0, accepted=0))
        stats["batches"] += 1
        stats["minutes"] += minutes
        stats["produced"] += produced
        stats["accepted"] += accepted
    for stats in by_kind.values():
        stats["accepted_per_hour"] = round(60 * stats["accepted"] / stats["minutes"], 2)
    return by_kind


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("observations", type=Path, nargs="?")
    parser.add_argument("--capacity", type=Path)
    args = parser.parse_args()
    if not args.observations and not args.capacity:
        parser.error("provide the pilot observations or an observed production log")
    output = {}
    if args.observations:
        with args.observations.open(encoding="utf-8-sig") as f:
            output.update(summary(csv.DictReader(f)))
    if args.capacity:
        with args.capacity.open(encoding="utf-8-sig") as f:
            output["production_capacity"] = capacity(csv.DictReader(f))
    print(json.dumps(output, ensure_ascii=False))
