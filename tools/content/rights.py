"""Validate a reviewed JSONL pack against its source register before distribution."""
import argparse
import hashlib
import json
from pathlib import Path


def require_text(row, fields):
    for field in fields:
        if not isinstance(row.get(field), str) or not row[field].strip():
            raise ValueError(f"missing {field} for {row.get('id')}")


def digest(data):
    return hashlib.sha256(data).hexdigest()


def validate(register, records):
    sources = {}
    for row in register:
        require_text(row, ("id", "version", "title", "url", "author", "license", "evidence",
                           "attribution", "changes", "reviewer", "sha256", "evidence_sha256"))
        if row["id"] in sources or row.get("decision") != "approved":
            raise ValueError(f"duplicate or unapproved source {row['id']}")
        if row.get("offline") is not True or row.get("commercial") is not True:
            raise ValueError("missing distribution approval")
        if row.get("modified") is not False and row.get("adaptation") is not True:
            raise ValueError("missing adaptation approval")
        license_id = row["license"].strip().upper()
        if license_id in {"UNKNOWN", "PENDING"} or "-NC" in license_id or " NC" in license_id:
            raise ValueError("ineligible license")
        sources[row["id"]] = row

    ids = set()
    for record in records:
        require_text(record, ("id", "reviewer"))
        if record["id"] in ids or record.get("status") != "approved":
            raise ValueError(f"duplicate or unreviewed record {record['id']}")
        ids.add(record["id"])
        refs = record.get("sources")
        if not isinstance(refs, list) or not refs:
            raise ValueError("missing source references")
        for ref in refs:
            require_text(ref, ("id", "version", "originalId", "field"))
            source = sources.get(ref["id"])
            if not source or ref["version"] != source["version"]:
                raise ValueError("missing or stale source")
    if not ids:
        raise ValueError("empty pack")
    return len(ids)


def reviewed_inputs(folder):
    register_data = (folder / "sources.json").read_bytes()
    register = json.loads(register_data)
    for source in register:
        require_text(source, ("file", "evidence", "sha256", "evidence_sha256"))
        if (folder / source["file"]).resolve() == (folder / source["evidence"]).resolve():
            raise ValueError("separate evidence required")
        for field, digest_key in (("file", "sha256"), ("evidence", "evidence_sha256")):
            path = (folder / source[field]).resolve()
            if not path.is_relative_to(folder.resolve()) or not path.is_file() or not path.stat().st_size:
                raise ValueError(f"missing local evidence or input {path.name}")
            with path.open("rb") as stream:
                checksum = hashlib.file_digest(stream, "sha256").hexdigest()
            if checksum != source[digest_key]:
                raise ValueError(f"{field} digest mismatch")
    data = (folder / "records.jsonl").read_bytes()
    records = [json.loads(line) for line in data.splitlines()]
    count = validate(register, records)
    receipt = {"count": count, "records_sha256": digest(data),
               "register_sha256": digest(register_data)}
    return register, records, receipt


def audit(folder):
    return reviewed_inputs(folder)[2]


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("folder", type=Path)
    print(json.dumps(audit(parser.parse_args().folder)))
