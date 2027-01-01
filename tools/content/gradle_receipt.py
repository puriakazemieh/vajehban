"""Summarize local Gradle XML without exporting user.home, logs or system properties."""
import argparse
from collections import Counter
from pathlib import Path
import json
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[2]


def collect(compose_results=None):
    counts = {}
    roots = (ROOT / path for pattern in ("core/*", "feature-share/*", "feature-container/*", "server")
             for path in ROOT.glob(pattern))
    directories = [root / "build/test-results" for root in roots]
    directories.append(compose_results or ROOT / "composeApp/build/test-results")
    for directory in directories:
        for path in sorted(directory.glob("*/TEST-*.xml")):
            target = path.parent.name
            suite = ElementTree.parse(path).getroot()
            totals = counts.setdefault(target, Counter())
            totals.update({k: int(suite.get(k, 0)) for k in ("tests", "skipped", "errors", "failures")})
            totals["suites"] += 1
    if not {"jvmTest", "jsBrowserTest", "iosSimulatorArm64Test", "test"} <= counts.keys():
        raise ValueError("missing target results")
    return counts


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--compose-test-results", type=Path, help="test-results directory of an isolated Compose build")
    args = parser.parse_args()
    print(json.dumps(collect(args.compose_test_results), indent=2, sort_keys=True))
