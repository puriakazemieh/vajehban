import json
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import unittest

from rights import audit, digest, validate
from release_pack import json_bytes, release_pack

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

    def test_export_binds_payload_to_review_and_excludes_private_metadata(self):
        with TemporaryDirectory() as root:
            folder = Path(root) / "review"
            folder.mkdir()
            source = SOURCE | dict(license_url="urn:test:license")
            (folder / "sources.json").write_text(json.dumps([source]))
            (folder / "input").write_bytes(b"source")
            (folder / "note").write_text("Test evidence")
            content = {"lemma": "Haus"}
            record = RECORD | dict(content=content, internal_note="editor only",
                                   approved_content_sha256=digest(json_bytes(content)))
            records = folder / "records.jsonl"
            records.write_text(json.dumps(record))
            output = folder.parent / "candidate.zip"

            with self.assertRaisesRegex(ValueError, "outside"):
                release_pack(folder, records)

            self.assertEqual(release_pack(folder, output), 1)
            approved = output.read_bytes()
            with ZipFile(output) as candidate:
                self.assertEqual(set(candidate.namelist()), {
                    "manifest.json", "records.jsonl", "attribution.json",
                })
                payload = candidate.read("records.jsonl")
                self.assertEqual(json.loads(payload), {
                    key: record[key] for key in ("id", "content", "sources")
                })
                self.assertNotIn(b"editor only", payload)
                manifest = json.loads(candidate.read("manifest.json"))
                self.assertEqual(manifest["files"]["records.jsonl"], digest(payload))
                self.assertEqual(manifest["reviewed_records_sha256"], digest(records.read_bytes()))
                self.assertEqual(manifest["reviewed_register_sha256"],
                                 digest((folder / "sources.json").read_bytes()))
                self.assertEqual(json.loads(candidate.read("attribution.json"))[0]["license_url"],
                                 "urn:test:license")

            release_pack(folder, output)
            self.assertEqual(output.read_bytes(), approved)
            for change in (dict(content={"lemma": "Haus", "meaningFa": "خانه"}),
                           dict(content={"lemma": "Wohnung"}), dict(status="draft")):
                records.write_text(json.dumps(record | change))
                with self.assertRaises(ValueError):
                    release_pack(folder, output)
                self.assertEqual(output.read_bytes(), approved)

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
