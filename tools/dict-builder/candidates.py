"""Stream Wiktextract and Wikidata into a versioned, non-distributable review queue."""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import sqlite3
import tempfile

from build_dict import open_text


def entities(path):
    with open_text(path) as stream:
        for line in stream:
            line = line.strip().rstrip(",")
            if line in ("", "[", "]"):
                continue
            root = json.loads(line)
            if isinstance(root, list):
                yield from root
            elif "entities" in root:
                yield from root["entities"].values()
            else:
                yield root


def wikidata(row):
    if row.get("language") != "Q188":
        return None
    lemma = row["lemmas"]["de"]["value"]
    return dict(lemma=lemma, pos=row["lexicalCategory"], sourceId=row["id"],
                revision=row.get("lastrevid"),
                senses=[dict(id=s["id"], glosses=s.get("glosses", {})) for s in row.get("senses", [])],
                forms=[dict(id=f["id"], representations=f["representations"],
                            features=f.get("grammaticalFeatures", [])) for f in row.get("forms", [])])


def wiktextract(row):
    if row.get("lang_code") != "de":
        return None
    translations = []
    for group in [row, *row.get("senses", [])]:
        for tr in group.get("translations", []):
            code = tr.get("lang_code") or tr.get("code")
            if code in ("fa", "fas", "pes") or (not code and tr.get("lang") in ("Persian", "Persisch")):
                if tr.get("word"):
                    translations.append(dict(text=tr["word"], sense=tr.get("sense") or group.get("glosses"),
                                             senseIndex=tr.get("sense_index")))
    return dict(lemma=row["word"], pos=row["pos"], forms=row.get("forms", []),
                senses=row.get("senses", []), translations=translations,
                sounds=row.get("sounds", []), tags=row.get("tags", []))


def stage(source, version, path, output):
    if not version.strip() or path.resolve() == output.resolve():
        raise ValueError("supply a source version and a separate output")
    convert = {"wikidata": wikidata, "wiktextract": wiktextract}[source]
    counts = Counter()
    with tempfile.TemporaryDirectory(dir=output.parent) as temp:
        queue = Path(temp) / "candidates.jsonl"
        seen = sqlite3.connect(Path(temp) / "index.db")
        try:
            seen.execute("CREATE TABLE seen (key TEXT PRIMARY KEY, lemma TEXT, pos TEXT)")
            seen.execute("CREATE INDEX lookup ON seen(lemma, pos)")
            with queue.open("w", encoding="utf-8") as out:
                for row in entities(path):
                    counts["input"] += 1
                    item = convert(row)
                    if item is None:
                        counts["other_language"] += 1
                        continue
                    if not item["lemma"].strip() or not item["pos"]:
                        raise ValueError("missing lemma or part of speech")
                    canonical = json.dumps(row, sort_keys=True, ensure_ascii=False)
                    key = hashlib.sha256(canonical.encode()).hexdigest()
                    if seen.execute("SELECT 1 FROM seen WHERE key=?", (key,)).fetchone():
                        counts["duplicate"] += 1
                        continue
                    duplicate = seen.execute("SELECT 1 FROM seen WHERE lemma=? AND pos=?",
                                             (item["lemma"], item["pos"])).fetchone()
                    if duplicate:
                        counts["possible_homonym"] += 1
                    seen.execute("INSERT INTO seen VALUES(?,?,?)", (key, item["lemma"], item["pos"]))
                    if source == "wiktextract" and not item["translations"]:
                        counts["missing_fa"] += 1
                    item.update(source=source, version=version, digest=key, status="pending")
                    out.write(json.dumps(item, ensure_ascii=False, sort_keys=True) + "\n")
                    counts["staged"] += 1
        finally:
            seen.close()
        if not counts["staged"]:
            raise ValueError("no German candidates")
        queue.replace(output)
    return dict(counts)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("source", choices=["wiktextract", "wikidata"])
    parser.add_argument("version")
    parser.add_argument("input", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    print(json.dumps(stage(args.source, args.version, args.input, args.output)))
