import bz2
import json
from pathlib import Path
import sqlite3
from tempfile import TemporaryDirectory
import unittest

import build_dict as builder


class BuilderTest(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.folder = Path(tmp.name)
        self.sentences = self.folder / "sentences.tsv"
        self.links = self.folder / "links.bz2"
        self.db = self.folder / "review.db"
        self.raw = self.folder / "kaikki.jsonl"
        self.raw.write_text(json.dumps(dict(word="Haus", lang_code="de", pos="noun",
                                             translations=[dict(lang_code="fa", word="خانه")])))

    def test_direct_pairs(self):
        for lang in ("fas", "pes"):
            self.sentences.write_text(f"1\tdeu\tHaus\tAlex\n2\t{lang}\tخانه\n3\teng\thouse\n")
            for links in (b"1\t2\n", b"2\t1\n", b"2\t1\n1\t2\n1\t3\n2\t3\n2\t1\n"):
                self.links.write_bytes(bz2.compress(links))
                self.assertEqual(builder.load_tatoeba_pairs(self.sentences, self.links), [("Haus", "خانه")])

    def test_no_pairs_preserves_previous_output(self):
        self.db.write_bytes(b"previous")
        self.sentences.write_text("1\tdeu\tHaus\n2\teng\thouse\n")
        self.links.write_bytes(bz2.compress(b"2\t1"))
        with self.assertRaises(ValueError):
            builder.build_database(self.raw, self.db, tatoeba_sentences=self.sentences, tatoeba_links=self.links)
        self.assertEqual(self.db.read_bytes(), b"previous")

    def test_no_guessed_level_or_missing_owner_approval(self):
        self.sentences.write_text("1\tdeu\tHaus\tAlex\n2\tpes\tخانه\t\\N\n")
        self.links.write_bytes(bz2.compress(b"2\t1"))
        builder.build_database(self.raw, self.db, tatoeba_sentences=self.sentences, tatoeba_links=self.links)
        db = sqlite3.connect(self.db)
        self.addCleanup(db.close)
        self.assertEqual(db.execute("SELECT de_source_id,fa_source_id,de_owner,fa_owner,level,review_status "
                                    "FROM dict_example").fetchall(), [(1, 2, "Alex", None, None, "pending")])
