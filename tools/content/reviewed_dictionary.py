"""Build and verify versioned offline dictionary candidates from reviewed data."""

import argparse
from collections import defaultdict
from contextlib import closing
import csv
import json
from pathlib import Path
import sqlite3
import statistics
import tempfile
import time
import unicodedata

from release_pack import json_bytes, prepare_candidate

TIERS = {"core": 15_000, "extended": 25_000}
FIRST_EXTERNAL_ID = 1_000_000
CATEGORIES = ("lemma", "form", "fa", "phrase", "typo")
SCHEMA = """
PRAGMA foreign_keys = ON;
PRAGMA user_version = 1;
CREATE TABLE entry(
    id INTEGER PRIMARY KEY,
    review_id TEXT NOT NULL UNIQUE,
    lemma TEXT NOT NULL,
    normalized_lemma TEXT NOT NULL,
    pos TEXT NOT NULL,
    meanings_fa TEXT NOT NULL,
    provenance TEXT NOT NULL
);
CREATE TABLE lookup(
    term TEXT NOT NULL,
    rank INTEGER NOT NULL,
    entry_id INTEGER NOT NULL REFERENCES entry(id),
    PRIMARY KEY(term, rank, entry_id)
) WITHOUT ROWID;
CREATE TABLE metadata(key TEXT PRIMARY KEY, value TEXT NOT NULL) WITHOUT ROWID;
"""


def normalize(value):
    value = unicodedata.normalize("NFC", value).casefold().translate(
        str.maketrans({"ي": "ی", "ك": "ک", "\u200c": " ", "\u0640": None})
    )
    return " ".join("".join(c for c in value if c not in "\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652\u0670").split())


def source_text(value):
    if not isinstance(value, str) or not normalize(value):
        raise ValueError("expected non-empty reviewed text")
    return value.strip()


def canonical_entry(record):
    fields = record["content"]
    record_id = fields.get("entry_id")
    if type(record_id) is not int or not FIRST_EXTERNAL_ID <= record_id <= 2_147_483_647:
        raise ValueError(f"missing stable external entry_id for {record['id']}")
    lemma = source_text(fields.get("lemma"))
    if not any(c.isalpha() and "LATIN" in unicodedata.name(c, "") for c in lemma):
        raise ValueError(f"expected a German lemma for {record['id']}")
    pos = source_text(fields.get("pos"))
    glosses = fields.get("meanings_fa")
    if not isinstance(glosses, list) or not glosses:
        raise ValueError(f"missing Persian meaning for {record['id']}")
    meanings = [source_text(gloss) for gloss in glosses]
    if any(not any(c.isalpha() and "ARABIC" in unicodedata.name(c, "") for c in gloss) for gloss in meanings):
        raise ValueError(f"expected Persian-script meaning for {record['id']}")
    lookups = {(normalize(lemma), 0)}
    lookups.update((normalize(meaning), 1) for meaning in meanings)
    for rank, category in enumerate(CATEGORIES[1:], 2):
        if category == "fa":
            continue
        aliases = fields.get(category + "_aliases", [])
        if not isinstance(aliases, list):
            raise ValueError(f"invalid {category} aliases for {record['id']}")
        lookups.update((normalize(source_text(alias)), rank) for alias in aliases)
    return (record_id, record["id"], lemma, normalize(lemma), pos, json_bytes(meanings).decode(),
            json_bytes(record["sources"]).decode()), lookups


def read_only(path):
    return sqlite3.connect(path.resolve().as_uri() + "?mode=ro", uri=True)


def ensure_compatible(previous, entries, version):
    with closing(read_only(previous)) as reference:
        prior = dict(reference.execute("SELECT key, value FROM metadata"))
        if json.loads(prior["tier"]) != "core" or json.loads(prior["version"]) > version:
            raise ValueError("extended pack must preserve a core pack of the same or an older version")
        old = reference.execute("SELECT id, review_id, normalized_lemma, pos FROM entry").fetchall()
    if len({row[2] for row in old}) != TIERS["core"]:
        raise ValueError("core reference has the wrong number of headwords")
    current = {row[0]: (row[1], row[3], row[4]) for row, _ in entries}
    for entry_id, review_id, lemma, pos in old:
        if current.get(entry_id) != (review_id, lemma, pos):
            raise ValueError(f"stored entry identity changed: {entry_id}")


def build_dictionary(folder, output, tier, version, core_reference=None):
    if tier not in TIERS or type(version) is not int or version <= 0:
        raise ValueError("expected a supported tier and a positive version")
    if (output.resolve().is_relative_to(folder.resolve())
            or (core_reference is not None and output.resolve() == core_reference.resolve())):
        raise ValueError("candidate output must be separate from reviewed inputs and the core reference")
    if (tier == "extended") != (core_reference is not None):
        raise ValueError("an extended candidate requires a core reference")
    records, attribution, receipt = prepare_candidate(folder)
    entries = sorted((canonical_entry(record) for record in records), key=lambda item: item[0][0])
    headwords = len({row[3] for row, _ in entries})
    if headwords != TIERS[tier]:
        raise ValueError(f"expected {TIERS[tier]} distinct reviewed headwords, found {headwords}")
    if len({row[0] for row, _ in entries}) != len(entries):
        raise ValueError("duplicate external entry_id")
    if core_reference is not None:
        ensure_compatible(core_reference, entries, version)

    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as scratch:
        target = Path(scratch) / "dictionary.sqlite"
        with closing(sqlite3.connect(target)) as db, db:
            db.executescript(SCHEMA)
            db.executemany("INSERT INTO entry VALUES (?, ?, ?, ?, ?, ?, ?)", (row for row, _ in entries))
            db.executemany("INSERT INTO lookup VALUES (?, ?, ?)", (
                (term, rank, row[0]) for row, lookups in entries for term, rank in sorted(lookups)
            ))
            metadata = {
                "language": "de-fa", "tier": tier, "version": version, "headwords": headwords,
                "entries": len(entries), "review_receipt": receipt, "attribution": attribution,
            }
            db.executemany("INSERT INTO metadata VALUES (?, ?)",
                           ((key, json_bytes(value).decode()) for key, value in sorted(metadata.items())))
            if db.execute("PRAGMA quick_check").fetchone() != ("ok",):
                raise ValueError("candidate database failed integrity check")
        target.replace(output)
    return {"headwords": headwords, "entries": len(entries), "bytes": output.stat().st_size}


def benchmark(candidate, cases):
    groups = defaultdict(list)
    seen = set()
    for case in cases:
        category, query, entry_id = case["category"], normalize(source_text(case["query"])), int(case["entry_id"])
        if category not in CATEGORIES or (category, query) in seen:
            raise ValueError("benchmark rows must have a supported category and distinct query within it")
        groups[category].append((query, entry_id))
        seen.add((category, query))
    if any(len(groups[category]) != 100 for category in CATEGORIES):
        raise ValueError("the separate benchmark must have 100 queries from each category")

    def lookup(db, query):
        return [row[0] for row in db.execute(
            "SELECT entry_id FROM lookup WHERE term = ? GROUP BY entry_id "
            "ORDER BY min(rank), entry_id LIMIT 5", (query,),
        )]

    results = {}
    with closing(read_only(candidate)) as db:
        ids = {row[0] for row in db.execute("SELECT id FROM entry")}
        for category in CATEGORIES:
            group = groups[category]
            if any(entry_id not in ids for _, entry_id in group):
                raise ValueError(f"{category} benchmark references an absent entry_id")
            for query, _ in group:
                lookup(db, query)
            elapsed, found, exact = [], 0, 0
            for query, entry_id in group:
                start = time.perf_counter_ns()
                hits = lookup(db, query)
                elapsed.append((time.perf_counter_ns() - start) / 1_000)
                found += entry_id in hits
                exact += bool(hits and hits[0] == entry_id)
            elapsed.sort()
            results[category] = {
                "top5": found, "top1": exact, "p50_us": round(statistics.median(elapsed), 2),
                "p95_us": round(elapsed[94], 2),
            }
    return {
        "queries": len(seen), "categories": results,
        "search_threshold_met": all(row["top5"] >= 95 for row in results.values()) and results["lemma"]["top1"] >= 98,
        "bytes": candidate.stat().st_size,
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)
    build = sub.add_parser("build")
    build.add_argument("folder", type=Path)
    build.add_argument("output", type=Path)
    build.add_argument("--tier", choices=TIERS, required=True)
    build.add_argument("--version", type=int, required=True)
    build.add_argument("--core-reference", type=Path)
    assess = sub.add_parser("benchmark")
    assess.add_argument("candidate", type=Path)
    assess.add_argument("queries", type=Path)
    args = parser.parse_args()
    if args.command == "build":
        report = build_dictionary(args.folder, args.output, args.tier, args.version, args.core_reference)
    else:
        with args.queries.open(encoding="utf-8-sig") as source:
            report = benchmark(args.candidate, csv.DictReader(source))
    print(json.dumps(report, indent=2))
    if args.command == "benchmark" and not report["search_threshold_met"]:
        raise SystemExit(1)
