"""Validate the local v2 handoff and tracker. This does not test the rendered UI."""
import argparse
import hashlib
import struct
import json
import re
from collections import Counter
from pathlib import Path

DESIGN = Path(__file__).resolve().parents[1] / "docs/design/redesign-v2"
COUNT = 132


def rows(markdown):
    return [
        [cell.strip() for cell in line.strip("|").split("|")]
        for line in markdown.splitlines() if re.match(r"^\|\s*[0-9]+\s*\|", line)
    ]


def require(condition, message):
    if not condition:
        raise SystemExit(message)


# File stems emitted by NavigationUiTest, in SCREENS.md order.
CAPTURES = """
HOME LESSONS LIBRARY COURSES DICTIONARY meaning leitner front back bag
manual bulk translation spelling listen gender result mistakes hub arrange
pronun shadow listeningCard sprint memory match dictation study daily families
grammar articles reading berlin audio station books chapters cafe quiz
videos cafeVideo notes newNote chat personal reader everyday travel checkout
paymentSuccess skills stats league welcome login signup goal profile settings
alarm sync files emptyBag reviewDone paymentFailure explore appearance access placement
adaptive placementDone learnGoal week letters syllabus exams simulator goethe examReport
coach town write rewrite syntax voiceCheck story offline mental speaking
smart rating manage night handsfree reverse verb compound context prep
cases collocations numbers imageMatch cloze listenArrange sentenceDaily situations media news
podcast parallel bookImport scanner cards downloads companion anki subscription live
quests shop calendar weekly challenge draft community correction widget quick
privacy recovery
""".split()


VIEWPORTS = {"reference": (390, 844), "compact": (320, 640), "wide": (1024, 900), "largeText": (390, 844)}


def check_captures(directory, viewport="reference"):
    """Detect missing theme pairs and identical PNGs, without asserting visual fidelity."""
    require(len(CAPTURES) == len(set(CAPTURES)) == COUNT, "Capture map must have 132 distinct names")
    profile = directory / "viewport.txt"
    if profile.is_file() or viewport == "largeText":
        require(profile.is_file() and profile.read_text().strip() == viewport,
                f"Missing or mismatched test viewport for {directory}: expected {viewport}")
    seen = {}
    for row, name in enumerate(CAPTURES, 1):
        pair = [directory / f"{theme}-{name}.png" for theme in ("Light", "Dark")]
        for path in pair:
            require(path.is_file(), f"Row {row} missing {path}")
            data = path.read_bytes()
            require(data.startswith(b"\x89PNG\r\n\x1a\n") and len(data) > 24 and
                    struct.unpack(">II", data[16:24]) == VIEWPORTS[viewport], f"Unexpected capture size for {path}")
            digest = hashlib.sha256(data).digest()
            require(digest not in seen, f"Duplicate captures {seen.get(digest)} and {path.name}")
            seen[digest] = path.name
    print(f"Distinct PNG files {len(seen)}, including UI-only receipt fixtures")


def check_design_system():
    main = DESIGN.parents[2] / "core/designsystem/src/commonMain"
    colors = (main / "kotlin/com/kazemieh/vajehban/designsystem/theme/VajehbanColors.kt").read_text()
    tokens = json.loads((DESIGN / "tokens.json").read_text())
    require(len(tokens) == 23, "Expected 23 v2 semantic colors")
    for theme in ("Light", "Dark"):
        palette = colors.split(f"val {theme}VajehbanColors = VajehbanColorPalette(", 1)[-1].split("\n)", 1)[0]
        actual = dict(re.findall(r"(?m)^\s*(\w+)\s*=\s*Color\(0xFF([0-9A-Fa-f]{6})\)", palette))
        for name, pair in tokens.items():
            require("#" + actual.get(name, "").upper() == pair[theme].upper(),
                    f"{theme} palette differs from handoff for {name}")
    for i in range(11):
        original = DESIGN / (f"generated-{i}.png" if i else "generated.png")
        packaged = main / f"composeResources/drawable/vb_scene_{i + 1:02}.png"
        require(original.read_bytes() == packaged.read_bytes(), f"Incorrect artwork for {packaged.name}")
    print(f"Matched {len(tokens)} colors in each theme and 11 illustrations")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--require-accepted", action="store_true",
                        help="Fail if either theme has outstanding rows.")
    parser.add_argument("--captures", type=Path, metavar="DIR",
                        help="Check the PNG pairs produced by :composeApp:jvmTest.")
    parser.add_argument("--viewport", choices=VIEWPORTS, default="reference",
                        help="Match -PredesignViewport on the Gradle test task.")
    args = parser.parse_args()
    check_design_system()
    tracker = (DESIGN / "IMPLEMENTATION_STATUS.md").read_text(encoding="utf-8")
    reference = rows((DESIGN / "SCREENS.md").read_text(encoding="utf-8"))
    status = rows(tracker)
    pages = json.loads((DESIGN / "vajehban-redesign.pen").read_text(encoding="utf-8"))["children"]
    require(len(pages) == 2, "Expected light and dark Pen pages")
    frames = [{f["id"]: f["name"] for f in p["children"]} for p in pages]
    require(len(reference) == len(status) == COUNT, "Incorrect number of rows")
    seen = set()
    sources = set()
    blocked, pending = [], []
    for i, (spec, row) in enumerate(zip(reference, status), 1):
        require(len(spec) == 6 and len(row) == 10 and all(row), f"Incomplete row {i}")
        require(spec[:2] == row[:2] and row[0] == str(i), f"Title or order mismatch at {i}")
        ids = re.findall(r"`([^`]+)`", row[2])
        require(ids == [cell.strip("`") for cell in spec[3:5]], f"Wrong IDs at {i}")
        for theme, frame in enumerate(ids):
            require(frame not in seen and frames[theme].get(frame) == row[1],
                    f"Duplicate or mismatched frame {frame} at {i}")
            seen.add(frame)
        source = re.search(r"\]\(([^)]+\.kt)\)", row[4])
        require(source, f"Missing Kotlin source at {i}")
        sources.add(source.group(1))
        for state in row[6:8]:
            require(state in {"مشاهده", "مسدود", "پذیرفته", "اولیه", "باز"},
                    f"Unknown status at {i}: {state}")
        if "مسدود" in row[6:8]:
            blocked.append(i)
        elif row[6:8] != ["پذیرفته", "پذیرفته"]:
            pending.append(i)
    links = set(re.findall(r"\]\((?!https?://)([^)]+)\)", tracker))
    for link in links:
        path = DESIGN / link.split("#")[0]
        require(path.is_file() and path.stat().st_size, f"Missing or empty file {path}")
    print(f"{COUNT} rows, {len(seen)} frames, {len(sources)} Kotlin files, "
          f"{sum(link.startswith('evidence/') for link in links)} evidence links")
    for theme, column in [("light", 6), ("dark", 7)]:
        print(theme, dict(Counter(r[column] for r in status)))
    print("Blocked rows", blocked)
    print("Other pending rows", len(pending))
    if args.captures:
        check_captures(args.captures, args.viewport)
    if args.require_accepted:
        require(not blocked and not pending, "Final acceptance is incomplete")


if __name__ == "__main__":
    main()
