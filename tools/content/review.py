"""Make an editorial worksheet from the first two examples of each pilot term."""
import csv
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[2]


def catalogue_entries():
    entries = {}
    for name in ["OfflineDictionaryEngine", "TransportEntries", "CafeEntries"]:
        path, = (ROOT / "core/linguistics/src/commonMain").rglob(name + ".kt")
        for entry in re.split(r"(?m)^\s+DictEntryModel\(", path.read_text())[1:]:
            key = re.search(r'id = (\d+), lemma = "([^"]+)"', entry)
            examples = re.findall(r'DictExampleSentence\("([^"]+)", "([^"]+)"', entry)
            entries[key[1]] = key[2], examples, name
    return entries


def worksheet(entries=None):
    if entries is None:
        entries = catalogue_entries()
    with (ROOT / "docs/content/PILOT.csv").open() as f:
        terms = list(csv.DictReader(f))
    if len(terms) != 100 or len({row["sense_id"] for row in terms}) != len(terms):
        raise ValueError("invalid pilot IDs")
    for term in terms:
        lemma, examples, _ = entries[term["legacy_id"]]
        if lemma != term["lemma"] or len(set(examples[:2])) != 2:
            raise ValueError(term["sense_id"])
        for de, fa in examples[:2]:
            yield dict(**term, de=de, fa=fa, reviewer="", minutes="", decision="", correction="")


if __name__ == "__main__":
    rows = list(worksheet())
    writer = csv.DictWriter(sys.stdout, fieldnames=list(rows[0]), lineterminator="\n")
    writer.writeheader()
    writer.writerows(rows)
