#!/usr/bin/env python3
"""Build a review database, not an approved content pack."""

from __future__ import annotations

import argparse
import bz2
import csv
from dataclasses import dataclass
import gzip
import json
import re
import shutil
import sqlite3
import subprocess
import time
from pathlib import Path
from typing import Dict, Iterable, List, Optional, Set, Tuple


SCHEMA_SQL = """
PRAGMA journal_mode = OFF;
PRAGMA synchronous = OFF;

CREATE TABLE IF NOT EXISTS dict_entry (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    lemma TEXT NOT NULL,
    lemma_no_umlaut TEXT NOT NULL,
    pos TEXT NOT NULL,
    article TEXT,
    plural TEXT,
    ipa TEXT,
    cefr_level TEXT,
    freq_rank INTEGER NOT NULL DEFAULT 999999,
    meanings_fa_json TEXT NOT NULL,
    definitions_de_json TEXT NOT NULL DEFAULT '[]',
    etymology_fa TEXT,
    synonyms_json TEXT NOT NULL DEFAULT '[]',
    antonyms_json TEXT NOT NULL DEFAULT '[]',
    collocations_json TEXT NOT NULL DEFAULT '[]',
    conjugation_json TEXT,
    declension_json TEXT,
    audio_ref TEXT
);

CREATE VIRTUAL TABLE IF NOT EXISTS dict_entry_fts USING fts5(
    lemma,
    lemma_no_umlaut,
    meanings_fa_text,
    content='dict_entry',
    content_rowid='id',
    tokenize='unicode61'
);

CREATE TABLE IF NOT EXISTS dict_inflection (
    inflected_form TEXT NOT NULL,
    inflected_no_umlaut TEXT NOT NULL,
    entry_id INTEGER NOT NULL,
    form_tag TEXT NOT NULL,
    FOREIGN KEY(entry_id) REFERENCES dict_entry(id)
);

CREATE INDEX IF NOT EXISTS idx_inflection_form ON dict_inflection(inflected_form);
CREATE INDEX IF NOT EXISTS idx_inflection_no_umlaut ON dict_inflection(inflected_no_umlaut);

CREATE TABLE IF NOT EXISTS dict_example (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    entry_id INTEGER NOT NULL,
    de TEXT NOT NULL,
    fa TEXT NOT NULL,
    level TEXT,
    de_source_id INTEGER,
    fa_source_id INTEGER,
    de_owner TEXT,
    fa_owner TEXT,
    review_status TEXT NOT NULL DEFAULT 'pending',
    audio_ref TEXT,
    FOREIGN KEY(entry_id) REFERENCES dict_entry(id)
);

CREATE INDEX IF NOT EXISTS idx_example_entry ON dict_example(entry_id);
"""


def normalize_persian(text: str) -> str:
    text = text.replace("\u064a", "\u06cc").replace("\u0643", "\u06a9")
    text = re.sub(r"[\u064b-\u0652\u0670]", "", text)
    return re.sub(r"\s+", " ", text).strip()


def fold_german_umlauts(text: str) -> str:
    lower = text.strip().lower()
    return (
        lower.replace("ä", "ae")
        .replace("ö", "oe")
        .replace("ü", "ue")
        .replace("ß", "ss")
    )


def load_cefr_map(cefr_csv: Optional[Path]) -> Dict[str, Tuple[str, int]]:
    mapping: Dict[str, Tuple[str, int]] = {}
    if not cefr_csv or not cefr_csv.exists():
        return mapping
    with cefr_csv.open("r", encoding="utf-8") as fh:
        reader = csv.DictReader(fh)
        for idx, row in enumerate(reader, start=1):
            word = (row.get("lemma") or row.get("word") or "").strip().lower()
            level = (row.get("cefr") or row.get("level") or "B1").strip().upper()
            rank = int(row.get("rank") or idx)
            if word:
                mapping[word] = (level, rank)
    return mapping


@dataclass(frozen=True)
class Sentence:
    id: int
    text: str
    owner: Optional[str]


def open_text(path: Path):
    opener = {".bz2": bz2.open, ".gz": gzip.open}.get(path.suffix, open)
    return opener(path, "rt", encoding="utf-8-sig")


def linked_sentences(sentences_tsv, links_tsv):
    if sentences_tsv is None and links_tsv is None:
        return
    if not sentences_tsv or not links_tsv:
        raise ValueError("Both Tatoeba inputs are required")
    de, fa = {}, {}
    with open_text(sentences_tsv) as fh:
        for line in fh:
            fields = line.rstrip("\r\n").split("\t")
            if len(fields) < 3 or fields[1] not in {"deu", "pes", "fas"}:
                continue
            sid = int(fields[0])
            text = fields[2].strip()
            if not text or sid <= 0:
                continue
            owner = fields[3].strip() if len(fields) > 3 else ""
            sentence = Sentence(sid, text, None if owner in {"", "\\N", "<unknown>"} else owner)
            target = de if fields[1] == "deu" else fa
            other = fa if target is de else de
            if sid in other or target.setdefault(sid, sentence) != sentence:
                raise ValueError(f"Conflicting sentence {sid}")
    seen = set()
    with open_text(links_tsv) as fh:
        for line in fh:
            parts = line.split()
            if len(parts) != 2:
                continue
            a, b = map(int, parts)
            if a in fa:
                a, b = b, a
            if a in de and b in fa and (a, b) not in seen:
                seen.add((a, b))
                yield de[a], fa[b]


def load_tatoeba_pairs(sentences_tsv, links_tsv):
    return [(de.text, normalize_persian(fa.text)) for de, fa in linked_sentences(sentences_tsv, links_tsv)]


def load_openthesaurus(openthesaurus_txt: Optional[Path]) -> Dict[str, List[str]]:
    synonyms_map: Dict[str, Set[str]] = {}
    if not openthesaurus_txt or not openthesaurus_txt.exists():
        return {}
    with openthesaurus_txt.open("r", encoding="utf-8") as fh:
        for line in fh:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            terms = [re.sub(r"\s*\([^)]*\)\s*", "", t).strip() for t in line.split(";")]
            terms = [t for t in terms if t]
            if len(terms) < 2:
                continue
            for term in terms:
                key = term.lower()
                bucket = synonyms_map.setdefault(key, set())
                for other in terms:
                    if other.lower() != key and len(bucket) < 10:
                        bucket.add(other)
    return {k: sorted(v)[:8] for k, v in synonyms_map.items()}


def benchmark_fts5(db_path: Path, queries: Iterable[str] = ("gehen", "schoen", "haus", "arbeit")) -> None:
    conn = sqlite3.connect(db_path)
    for q in queries:
        folded = fold_german_umlauts(q)
        start = time.perf_counter()
        rows = conn.execute(
            "SELECT lemma FROM dict_entry_fts WHERE dict_entry_fts MATCH ? LIMIT 20",
            (f"{folded}*",),
        ).fetchall()
        elapsed_ms = (time.perf_counter() - start) * 1000.0
        print(f"[benchmark] FTS5 query '{q}' -> {len(rows)} hits in {elapsed_ms:.2f} ms")
    conn.close()


def compress_database(db_path: Path) -> Path:
    zstd_bin = shutil.which("zstd")
    if zstd_bin:
        out_path = db_path.with_suffix(db_path.suffix + ".zst")
        subprocess.run([zstd_bin, "-f", "-19", str(db_path), "-o", str(out_path)], check=True)
        return out_path
    out_path = db_path.with_suffix(db_path.suffix + ".gz")
    with db_path.open("rb") as src, gzip.open(out_path, "wb", compresslevel=9) as dst:
        shutil.copyfileobj(src, dst)
    return out_path


def extract_persian_translations(entry: dict) -> List[str]:
    results: List[str] = []
    for tr in entry.get("translations", []):
        if tr.get("lang_code") in ("fa", "fas") or tr.get("lang") == "Persian":
            w = tr.get("word")
            if w:
                norm = normalize_persian(w)
                if norm and norm not in results:
                    results.append(norm)
    return results


def build_database(
    kaikki_jsonl: Path,
    output_db: Path,
    cefr_csv: Optional[Path] = None,
    tatoeba_sentences: Optional[Path] = None,
    tatoeba_links: Optional[Path] = None,
    openthesaurus_txt: Optional[Path] = None,
    max_entries: Optional[int] = None,
) -> int:
    tatoeba_pairs = list(linked_sentences(tatoeba_sentences, tatoeba_links))
    if tatoeba_sentences and not tatoeba_pairs:
        raise ValueError("No direct German-Persian pairs")
    if output_db.exists():
        output_db.unlink()
    conn = sqlite3.connect(output_db)
    conn.executescript(SCHEMA_SQL)
    cefr_map = load_cefr_map(cefr_csv)
    thesaurus_map = load_openthesaurus(openthesaurus_txt)

    inserted = 0
    with kaikki_jsonl.open("r", encoding="utf-8") as fh:
        for line in fh:
            if max_entries and inserted >= max_entries:
                break
            entry = json.loads(line)
            if entry.get("lang_code") != "de":
                continue
            lemma = (entry.get("word") or "").strip()
            if not lemma:
                continue
            meanings_fa = extract_persian_translations(entry)
            if not meanings_fa:
                continue
            pos = entry.get("pos") or "unknown"
            sounds = entry.get("sounds") or []
            ipa = next((s.get("ipa") for s in sounds if s.get("ipa")), None)
            forms = entry.get("forms") or []
            plural = next((f.get("form") for f in forms if "plural" in (f.get("tags") or [])), None)
            article = None
            tags = set(entry.get("tags") or [])
            if "masculine" in tags:
                article = "der"
            elif "feminine" in tags:
                article = "die"
            elif "neuter" in tags:
                article = "das"
            cefr, rank = cefr_map.get(lemma.lower(), (None, 999999))
            synonyms = [s.get("word") for s in (entry.get("synonyms") or []) if s.get("word")]
            for extra in thesaurus_map.get(lemma.lower(), []):
                if extra not in synonyms:
                    synonyms.append(extra)
            synonyms = synonyms[:10]
            antonyms = [a.get("word") for a in (entry.get("antonyms") or []) if a.get("word")][:8]

            cur = conn.execute(
                """
                INSERT INTO dict_entry(
                    lemma, lemma_no_umlaut, pos, article, plural, ipa, cefr_level, freq_rank,
                    meanings_fa_json, synonyms_json, antonyms_json
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    lemma,
                    fold_german_umlauts(lemma),
                    pos,
                    article,
                    plural,
                    ipa,
                    cefr,
                    rank,
                    json.dumps(meanings_fa, ensure_ascii=False),
                    json.dumps(synonyms, ensure_ascii=False),
                    json.dumps(antonyms, ensure_ascii=False),
                ),
            )
            entry_id = cur.lastrowid
            conn.execute(
                "INSERT INTO dict_entry_fts(rowid, lemma, lemma_no_umlaut, meanings_fa_text) VALUES (?, ?, ?, ?)",
                (entry_id, lemma, fold_german_umlauts(lemma), " ".join(meanings_fa)),
            )
            for form in forms[:24]:
                form_text = (form.get("form") or "").strip()
                if form_text and form_text != lemma:
                    form_tag = " ".join(form.get("tags") or ["form"])
                    conn.execute(
                        "INSERT INTO dict_inflection(inflected_form, inflected_no_umlaut, entry_id, form_tag) VALUES (?, ?, ?, ?)",
                        (form_text.lower(), fold_german_umlauts(form_text), entry_id, form_tag),
                    )
            inserted += 1

    if tatoeba_pairs:
        conn.commit()
        rows = conn.execute("SELECT id, lemma FROM dict_entry").fetchall()
        lemma_index = {}
        for eid, lemma in rows:
            lemma_index.setdefault(lemma.lower(), []).append(eid)
        for de, fa in tatoeba_pairs:
            for token in re.findall(r"[A-Za-zÄÖÜäöüßẞ]+", de.text):
                matches = lemma_index.get(token.lower(), [])
                if len(matches) == 1:
                    conn.execute(
                        "INSERT INTO dict_example(entry_id, de, fa, de_source_id, fa_source_id, "
                        "de_owner, fa_owner) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        (matches[0], de.text, fa.text, de.id, fa.id, de.owner, fa.owner),
                    )
                    break

    conn.commit()
    conn.execute("VACUUM")
    conn.close()
    return inserted


def main() -> None:
    parser = argparse.ArgumentParser(description="Build Vajehban offline DE-FA SQLite FTS5 dictionary.")
    parser.add_argument("--kaikki", type=Path, required=True, help="Path to Kaikki German JSONL dump")
    parser.add_argument("--out", type=Path, default=Path("vajehban_dict_core.db"), help="Output SQLite DB path")
    parser.add_argument("--cefr", type=Path, default=None, help="Optional CEFR/Frequency CSV")
    parser.add_argument("--tatoeba-sentences", type=Path, default=None, help="Optional Tatoeba sentences.csv")
    parser.add_argument("--tatoeba-links", type=Path, default=None, help="Optional Tatoeba links.csv")
    parser.add_argument("--openthesaurus", type=Path, default=None, help="Optional OpenThesaurus German synonyms txt")
    parser.add_argument("--max-entries", type=int, default=None, help="Optional cap for core bundle")
    parser.add_argument("--compress", action="store_true", help="Compress output DB (.zst via zstd or .gz fallback)")
    parser.add_argument("--benchmark", action="store_true", help="Run sample FTS5 query latency benchmark")
    args = parser.parse_args()

    count = build_database(
        kaikki_jsonl=args.kaikki,
        output_db=args.out,
        cefr_csv=args.cefr,
        tatoeba_sentences=args.tatoeba_sentences,
        tatoeba_links=args.tatoeba_links,
        openthesaurus_txt=args.openthesaurus,
        max_entries=args.max_entries,
    )
    print(f"Built {args.out} with {count} German-Persian entries.")
    if args.benchmark:
        benchmark_fts5(args.out)
    if args.compress:
        compressed = compress_database(args.out)
        print(f"Compressed archive created: {compressed}")


if __name__ == "__main__":
    main()
