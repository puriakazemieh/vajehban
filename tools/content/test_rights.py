import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest

from rights import audit, digest, validate

SOURCE = dict(id="test", version="1", title="Fixture", author="Test", license="CC0-1.0",
              reviewer="Reviewer", attribution="Test", changes="none", file="input", modified=False,
              url="urn:test", decision="approved", evidence="note", offline=True, commercial=True,
              evidence_sha256=digest(b"Test evidence"), sha256=digest(b"source"))
RECORD = dict(id="term", reviewer="Editor", status="approved",
              sources=[dict(id="test", version="1", originalId="entry", field="lemma")])


class RightsTest(unittest.TestCase):
    def test_rejects_unapproved_and_incomplete(self):
        for change in (dict(license="CC-BY-NC-4.0"), dict(license=" pending "),
                       dict(license="CC BY NC"), dict(decision="pending"), dict(reviewer=""),
                       dict(offline=False), dict(modified=True), dict(version="2")):
            with self.assertRaises(ValueError):
                validate([SOURCE | change], [RECORD])
        for records in ([], [RECORD, RECORD], [RECORD | dict(sources=[])], [RECORD | dict(status="draft")]):
            with self.assertRaises(ValueError):
                validate([SOURCE], records)

    def test_local_evidence_and_immutable_input(self):
        with TemporaryDirectory() as root:
            folder = Path(root)
            (folder / "sources.json").write_text(json.dumps([SOURCE]))
            (folder / "records.jsonl").write_text(json.dumps(RECORD))
            (folder / "input").write_bytes(b"source")
            with self.assertRaises(ValueError):
                audit(folder)
            (folder / "note").write_text("Test evidence")
            self.assertEqual(audit(folder)["count"], 1)
            (folder / "note").write_text("Altered evidence")
            with self.assertRaisesRegex(ValueError, "evidence digest"):
                audit(folder)
            (folder / "note").write_text("Test evidence")
            (folder / "input").write_bytes(b"changed")
            with self.assertRaises(ValueError):
                audit(folder)
