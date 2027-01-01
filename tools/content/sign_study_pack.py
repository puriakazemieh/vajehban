"""Create a static lesson release with an existing publisher key."""

import argparse
import base64
import hashlib
import json
from pathlib import Path
import re
import subprocess

MAX_PAYLOAD = 64 * 1024 * 1024
KEY = re.compile(r"de-fa\.[A-Za-z0-9_-]{1,64}")


def package(payload_path, private_key, output, min_app):
    if min_app < 1:
        raise ValueError("Minimum app version must be positive")
    with payload_path.open("rb") as source:
        payload = source.read(MAX_PAYLOAD + 1)
    if not 0 < len(payload) < MAX_PAYLOAD:
        raise ValueError("Payload exceeds the client storage limit")
    pack = json.loads(payload)
    key, version = pack["key"], pack["version"]
    if not isinstance(key, str) or not KEY.fullmatch(key) or type(version) is not int or version < 1:
        raise ValueError("Invalid study pack identity")

    digest = hashlib.sha256(payload).hexdigest()
    header = f"1\nde-fa\n{key}\n{version}\n{min_app}\n{len(payload)}\n{len(payload)}\n{digest}\n"
    signature = subprocess.run(
        ["openssl", "dgst", "-sha256", "-sign", str(private_key.resolve())],
        input=header.encode(), stdout=subprocess.PIPE, check=True,
    ).stdout
    manifest = dict(
        key=key, version=version, minApp=min_app, bytes=len(payload), sha256=digest,
        signature=base64.b64encode(signature).decode("ascii"),
    )
    output.mkdir()
    (output / f"{digest}.json").write_bytes(payload)
    (output / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("payload", type=Path)
    parser.add_argument("private_key", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--min-app", type=int, default=1)
    args = parser.parse_args()
    package(args.payload, args.private_key, args.output, args.min_app)
