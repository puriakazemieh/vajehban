from contextlib import closing
import json
from pathlib import Path
import sqlite3
from tempfile import TemporaryDirectory
from unittest import TestCase

from release_pack import json_bytes
from reviewed_dictionary import CATEGORIES, benchmark, build_dictionary, read_only
from rights import digest
from test_rights import SOURCE


def fixture_records(folder, count, shifted=False):
    folder.mkdir(exist_ok=True)
    (folder / "input").write_bytes(b"source")
    (folder / "note").write_bytes(b"Test evidence")
    source = SOURCE | {"license_url": "urn:test:license"}
    (folder / "sources.json").write_bytes(json_bytes([source]))
    with (folder / "records.jsonl").open("wb") as output:
        for i in range(count):
            fields = {
                "entry_id": (1_100_000 if shifted and i == 0 else 1_000_000 + i),
                "lemma": f"Prüfwort{i}",
                "pos": "fixture",
                "meanings_fa": [f"نشانه {i}"],
            }
            if i < 100:
                fields.update(form_aliases=[f"Prüfform{i}"], phrase_aliases=[f"Prüfphrase {i}"],
                              typo_aliases=[f"Prfwort{i}"])
            sources = [dict(id="test", version="1", originalId=str(i), field=field) for field in fields]
            output.write(json_bytes(dict(id=f"fixture-{i}", content=fields, status="approved",
                                         reviewer="fixture", sources=sources,
                                         approved_content_sha256=digest(json_bytes(fields)))))


class ReviewedDictionaryTest(TestCase):
    def test_full_candidate_sizes_rollback_boundary_and_separate_queries(self):
        with TemporaryDirectory() as root:
            base = Path(root)
            source = base / "reviewed"
            core = base / "core.sqlite"
            optional = base / "optional.sqlite"
            fixture_records(source, 15_000)
            self.assertEqual(build_dictionary(source, core, "core", 7)["headwords"], 15_000)
            pristine = core.read_bytes()
            queries = {
                "lemma": "PRÜFWORT{i}", "fa": "نشانه {i}", "form": "Prüfform{i}",
                "phrase": "Prüfphrase {i}", "typo": "Prfwort{i}",
            }
            cases = [
                dict(category=category, query=queries[category].format(i=i), entry_id=1_000_000 + i)
                for category in CATEGORIES for i in range(100)
            ]
            report = benchmark(core, cases)
            self.assertEqual(report["queries"], 500)
            self.assertTrue(report["search_threshold_met"])
            self.assertTrue(all(group["top5"] == 100 for group in report["categories"].values()))
            with self.assertRaisesRegex(ValueError, "100 queries|distinct query"):
                benchmark(core, cases[:-1])
            with self.assertRaisesRegex(ValueError, "absent"):
                benchmark(core, cases[:-1] + [cases[-1] | {"entry_id": 199}])
            missing = [
                case if case["category"] != "fa" or index % 100 < 94
                else case | {"query": "بی‌پاسخ " + str(index)}
                for index, case in enumerate(cases)
            ]
            self.assertFalse(benchmark(core, missing)["search_threshold_met"])

            fixture_records(source, 25_000, shifted=True)
            with self.assertRaisesRegex(ValueError, "identity changed"):
                build_dictionary(source, optional, "extended", 8, core)
            self.assertFalse(optional.exists())
            fixture_records(source, 25_000)
            self.assertEqual(build_dictionary(source, optional, "extended", 8, core)["headwords"], 25_000)
            self.assertEqual(core.read_bytes(), pristine)
            self.assertTrue(benchmark(optional, cases)["search_threshold_met"])
            with closing(read_only(optional)) as db:
                self.assertEqual(db.execute("SELECT lemma FROM entry WHERE id = ?", (1_024_999,)).fetchone(),
                                 ("Prüfwort24999",))
                self.assertEqual(json.loads(db.execute("SELECT value FROM metadata WHERE key = 'tier'").fetchone()[0]),
                                 "extended")
                with self.assertRaises(sqlite3.OperationalError):
                    db.execute("DELETE FROM entry")
            with self.assertRaisesRegex(ValueError, "15000 distinct"):
                build_dictionary(source, core, "core", 8)
            self.assertEqual(core.read_bytes(), pristine)
