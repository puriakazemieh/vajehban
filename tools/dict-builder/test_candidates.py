import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from candidates import stage


class CandidateTest(unittest.TestCase):
    def test_duplicates_homonyms_and_bad_input(self):
        with TemporaryDirectory() as tmp:
            path, out = Path(tmp)/"in", Path(tmp)/"out"
            word = dict(word="Bank", pos="noun", lang_code="de", forms=[{"form": str(i)} for i in range(50)])
            other = word | dict(translations=[dict(word="نیمکت", code="fa", sense_index="2")])
            path.write_text("\n".join(map(json.dumps, [word, other, other, dict(lang_code="es")])))
            self.assertEqual(stage("wiktextract", "v1", path, out), dict(
                input=4, staged=2, possible_homonym=1, missing_fa=1, duplicate=1, other_language=1))
            before = out.read_bytes()
            second = json.loads(before.splitlines()[1])
            self.assertEqual((second["translations"][0]["senseIndex"], len(second["forms"])), ("2", 50))
            path.write_text("{}")
            with self.assertRaises(ValueError):
                stage("wiktextract", "v2", path, out)
            self.assertEqual(out.read_bytes(), before)

    def test_wikidata(self):
        with TemporaryDirectory() as tmp:
            path, out = Path(tmp)/"in", Path(tmp)/"out"
            row = dict(language="Q188", id="L1", lexicalCategory="Q1084",
                       lemmas={"de": {"value": "Test"}}, senses=[{"id": "L1-S1"}])
            path.write_text(json.dumps(dict(entities={"L1": row})))
            self.assertEqual(stage("wikidata", "v1", path, out)["staged"], 1)
            self.assertEqual(json.loads(out.read_text())["senses"][0]["id"], "L1-S1")
