"""Convert the pinned farramir German–Persian TEI dictionary into an offline resource."""
from argparse import ArgumentParser
from collections import Counter
from hashlib import sha256
import json
from pathlib import Path
import re
import sys
import unicodedata
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
from content_inventory import dictionary_catalogue

SOURCE_REVISION = "2803d678025d0e88d298cb01b3518b63a52143a8"
SOURCE_URL = (
    f"https://github.com/farramir/fd-dictionaries/blob/{SOURCE_REVISION}/deu-pes/deu-pes.tei"
)
LICENSE_URL = "https://creativecommons.org/licenses/by-sa/4.0/"
SOURCE_SHA256 = "a9368d47b5e4d8ca2cf6a77aad09264377d4f682ade73a8c3a7a4db912a9bc62"
TEI = {"tei": "http://www.tei-c.org/ns/1.0"}
WORD = re.compile(r"[A-Za-zÄÖÜäöüẞß]+(?:-[A-Za-zÄÖÜäöüẞß]+)*")
ARTICLES = {"der", "die", "das"}
PERSIAN_LETTERS = frozenset("آابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهی")
PERSIAN_FOLD = str.maketrans("يىك", "ییک")
BUNDLE = ROOT / "feature-share/dictionary/src/commonMain/composeResources/files/german-persian.tsv"


def cleaned(value):
    return " ".join(unicodedata.normalize("NFC", value).split())


def read_entries(root):
    rows = {}
    for node in root.findall(".//tei:entry", TEI):
        lemma = cleaned(node.findtext("tei:form/tei:orth", "", TEI))
        if not WORD.fullmatch(lemma):
            continue
        meanings = []
        for quote in node.findall("tei:sense/tei:cit[@type='trans']/tei:quote", TEI):
            meaning = cleaned("".join(quote.itertext())).translate(PERSIAN_FOLD)
            if PERSIAN_LETTERS.intersection(meaning):
                meanings.append(meaning)
        if not meanings:
            continue
        article = node.findtext("tei:gramGrp/tei:gen", "", TEI)
        article = article if article in ARTICLES else ""
        key = lemma.lower()
        if key in rows:
            previous_lemma, previous_article, previous_meanings = rows[key]
            if previous_article and article and previous_article != article:
                article = ""
            else:
                article = previous_article or article
            rows[key] = (previous_lemma, article, previous_meanings + meanings)
        else:
            rows[key] = (lemma, article, meanings)
    return rows


def stable_id(lemma):
    return 1_000_000 + int.from_bytes(sha256(lemma.encode("utf-8")).digest()[:6], "big")


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="deu-pes.tei from the pinned commit listed in the attribution")
    parser.add_argument("--output", type=Path, default=BUNDLE)
    parser.add_argument("--receipt", type=Path, help="write a reproducible source and output receipt")
    args = parser.parse_args()
    source = args.source.read_bytes()
    if sha256(source).hexdigest() != SOURCE_SHA256:
        parser.error("The source does not match the pinned TEI revision")

    root = ElementTree.fromstring(source)
    license_statement = root.findtext(".//tei:publicationStmt/tei:p", "", TEI).strip()
    if license_statement != "CC BY-SA 4.0":
        parser.error("Unexpected source publication statement")
    _, seed_lemmas, _, _ = dictionary_catalogue()
    seed = {lemma.lower() for lemma in seed_lemmas}
    additions = [(key, row) for key, row in sorted(read_entries(root).items()) if key not in seed]
    if len(additions) + len(seed) < 25_000:
        parser.error("Fewer than 25,000 distinct German headwords contain Persian meanings")
    if len({stable_id(key) for key, _ in additions}) != len(additions):
        parser.error("Stable entry identifiers collide")

    lines = [
        "\t".join([str(stable_id(key)), lemma, article, *dict.fromkeys(meanings)])
        for key, (lemma, article, meanings) in additions
    ]
    document = ("\n".join(lines) + "\n").encode("utf-8")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(document)
    if args.receipt:
        attribution = BUNDLE.with_name("german-persian-attribution.txt").read_bytes()
        receipt = {
            "id": "D05a",
            "title": root.findtext(".//tei:titleStmt/tei:title", "", TEI),
            "author": "farramir",
            "revision": SOURCE_REVISION,
            "source_url": SOURCE_URL,
            "author_statement": "https://github.com/freedict/fd-dictionaries/pull/80",
            "license": "CC-BY-SA-4.0",
            "license_url": LICENSE_URL,
            "input_bytes": len(source),
            "input_sha256": SOURCE_SHA256,
            "output_bytes": len(document),
            "output_sha256": sha256(document).hexdigest(),
            "attribution_sha256": sha256(attribution).hexdigest(),
            "imported_headwords": len(additions),
            "bundled_with_application": True,
            "independent_language_review": "pending",
        }
        args.receipt.write_text(json.dumps(receipt, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Source headwords added: {len(additions)}")
    print(f"Source articles: {dict(Counter(row[1] for _, row in additions))}")
    print(f"Total headwords: {len(seed) + len(additions)}")
    print(f"Bundle SHA-256: {sha256(document).hexdigest()}")


if __name__ == "__main__":
    main()
