"""Summarize local Gradle XML without exporting user.home, logs or system properties."""
from collections import Counter
from pathlib import Path
import json
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[2]


def collect():
    counts = {}
    for parent in ("core/*", "feature-share/*", "feature-container/*", "server", "composeApp"):
        for path in sorted(ROOT.glob(parent + "/build/test-results/*/TEST-*.xml")):
            target = path.parent.name
            suite = ElementTree.parse(path).getroot()
            totals = counts.setdefault(target, Counter())
            totals.update({k: int(suite.get(k, 0)) for k in ("tests", "skipped", "errors", "failures")})
            totals["suites"] += 1
    if not {"jvmTest", "jsBrowserTest", "iosSimulatorArm64Test", "test"} <= counts.keys():
        raise ValueError("missing target results")
    return counts


if __name__ == "__main__":
    print(json.dumps(collect(), indent=2, sort_keys=True))
