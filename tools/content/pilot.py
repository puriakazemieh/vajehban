"""Aggregate anonymous paired observations. Never infer results from lesson completion."""
import csv
from datetime import date
import json
from pathlib import Path
import re
import sys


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
    success = sum(t[2] for t in attempts.values())
    return {"participants": len(attempts), "baseline": sum(t[1] for t in attempts.values()),
            "independent_after_week": success, "target_met": success >= 8}


if __name__ == "__main__":
    with Path(sys.argv[1]).open(encoding="utf-8-sig") as f:
        print(json.dumps(summary(csv.DictReader(f))))
