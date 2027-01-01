"""Produce a reproducible metadata receipt from the exact downloaded samples, without republishing them."""
import bz2
from hashlib import sha256
import json
from pathlib import Path
import sys


def receipt(folder):
    entity = (folder / "L2957.json").read_bytes()
    haus = json.loads(entity)["entities"]["L2957"]
    raw = (folder / "de.jsonl").read_bytes()
    entries = [json.loads(line) for line in raw.splitlines()]
    archive = (folder / "real.bz2").read_bytes()
    pairs = [tuple(map(int, row.split())) for row in bz2.decompress(archive).splitlines()]
    if any(len(p) != 2 or min(p) < 1 for p in pairs):
        raise ValueError("invalid link")
    if haus["language"] != "Q188" or len(entries) != 4:
        raise ValueError("wrong sample")
    return [
        dict(id="D03", url="https://www.wikidata.org/wiki/Special:EntityData/L2957.json",
             version=haus["lastrevid"], sha256=sha256(entity).hexdigest(), size=len(entity),
             forms=len(haus["forms"]), senses=len(haus["senses"]),
             terms="https://www.wikidata.org/wiki/Wikidata:Licensing", license="CC0-1.0",
             author="Wikidata contributors", distributed=False),
        dict(id="D01", url="https://kaikki.org/dictionary/downloads/de/de-extract.jsonl",
             sample="First four complete JSONL rows only, including LF",
             version="2026-10-30", sha256=sha256(raw).hexdigest(), size=len(raw),
             german_rows=sum(row.get("lang_code") == "de" for row in entries),
             terms="https://foundation.wikimedia.org/wiki/Terms_of_Use",
             license="pending", author="German Wiktionary contributors, extraction by Wiktextract",
             distributed=False),
        dict(id="E01", url="https://downloads.tatoeba.org/exports/per_language/pes/pes-deu_links.tsv.bz2",
             version="2026-12-26", sha256=sha256(archive).hexdigest(), size=len(archive),
             pairs=len(pairs), unique_pairs=len(set(pairs)),
             terms="https://tatoeba.org/en/downloads", license="CC-BY-2.0-FR",
             author="Tatoeba contributors", distributed=False),
    ]


if __name__ == "__main__":
    print(json.dumps(receipt(Path(sys.argv[1])), indent=2, ensure_ascii=False))
