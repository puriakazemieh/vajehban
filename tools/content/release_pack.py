"""Export a reviewed local candidate without raw sources or review notes."""

import argparse
import json
from pathlib import Path
import tempfile
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

from rights import digest, reviewed_inputs

ATTRIBUTION_FIELDS = (
    "id", "version", "title", "author", "url", "license", "license_url", "attribution", "changes",
)


def json_bytes(value):
    return (json.dumps(value, ensure_ascii=False, sort_keys=True) + "\n").encode("utf-8")


def prepare_candidate(folder):
    register, records, receipt = reviewed_inputs(folder)
    published = []
    used_sources = set()
    for record in records:
        content = record.get("content")
        references = record["sources"]
        if (not isinstance(content, dict) or not content
                or content.keys() != {ref["field"] for ref in references}):
            raise ValueError(f"content fields and approved references differ for {record['id']}")
        if record.get("approved_content_sha256") != digest(json_bytes(content)):
            raise ValueError(f"reviewed content digest mismatch for {record['id']}")
        used_sources.update(ref["id"] for ref in references)
        published.append({
            "id": record["id"],
            "content": content,
            "sources": [
                {key: ref[key] for key in ("id", "version", "originalId", "field")}
                for ref in references
            ],
        })

    attributions = []
    for source in register:
        if source["id"] not in used_sources:
            continue
        if not isinstance(source.get("license_url"), str) or not source["license_url"].strip():
            raise ValueError(f"missing license link for {source['id']}")
        attributions.append({field: source[field] for field in ATTRIBUTION_FIELDS})

    return published, attributions, receipt


def release_pack(folder, output):
    if output.resolve().is_relative_to(folder.resolve()):
        raise ValueError("write the candidate outside the reviewed source directory")
    published, attributions, receipt = prepare_candidate(folder)
    record_data = b"".join(map(json_bytes, published))
    attribution_data = json_bytes(attributions)
    manifest = json_bytes({
        "format": 1,
        "record_count": receipt["count"],
        "reviewed_records_sha256": receipt["records_sha256"],
        "reviewed_register_sha256": receipt["register_sha256"],
        "files": {
            "records.jsonl": digest(record_data),
            "attribution.json": digest(attribution_data),
        },
    })

    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as scratch:
        candidate = Path(scratch) / "candidate.zip"
        with ZipFile(candidate, "w", compression=ZIP_DEFLATED) as archive:
            for name, data in (
                ("records.jsonl", record_data),
                ("attribution.json", attribution_data),
                ("manifest.json", manifest),
            ):
                archive.writestr(ZipInfo(name), data, compress_type=ZIP_DEFLATED)
        candidate.replace(output)
    return receipt["count"]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("folder", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    count = release_pack(args.folder, args.output)
    print(f"Exported {count} reviewed records to {args.output}")
