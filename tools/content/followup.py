"""Refresh versioned inventory and blank editorial sheets without recording approvals."""
import argparse
from collections import Counter
import csv
from hashlib import sha256
import json
import math
from pathlib import Path
import re

from audit import metrics
from review import ROOT, worksheet

DOCS = ROOT / "docs/content"
EVIDENCE = DOCS / "evidence"
LEVELS = {"A1": 800, "A2": 1200, "B1": 1800, "B2": 2200, "C1": 2500, "C2": 3500}
DECISION = {"reviewer": "", "minutes": "", "decision": "", "correction": ""}


def source_path(module, name):
    return next((ROOT / module / "src/commonMain").rglob(f"{name}.kt"))


def digest(path):
    return sha256(path.read_bytes()).hexdigest()


def output_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def editorial_sheet(path, rows, key):
    if path.exists():
        with path.open(encoding="utf-8-sig") as handle:
            previous = {row[key]: row for row in csv.DictReader(handle)}
        for row in rows:
            old = previous.pop(row[key], None)
            if not old or not any(old[field] for field in DECISION):
                continue
            if any(str(value) != old.get(field) for field, value in row.items() if field not in DECISION):
                raise ValueError(f"Decided entry changed and needs a new review: {row[key]}")
            row.update({field: old[field] for field in DECISION})
        if any(any(row[field] for field in DECISION) for row in previous.values()):
            raise ValueError("The worksheet has decisions for rows no longer present")
    reviewed = []
    for row in rows:
        if not any(row[field] for field in DECISION):
            continue
        decision = row["decision"]
        if decision not in ("accept", "revise", "reject") or not row["reviewer"].strip():
            raise ValueError(f"Incomplete editorial decision: {row[key]}")
        minutes = float(row["minutes"])
        if not math.isfinite(minutes) or minutes <= 0 or (decision != "accept" and not row["correction"].strip()):
            raise ValueError(f"Missing editorial time or explanation: {row[key]}")
        reviewed.append((decision, minutes))
    write_csv(path, rows)
    tally = Counter(decision for decision, _ in reviewed)
    return dict(rows=len(rows), recorded_decisions=len(reviewed), accepted=tally["accept"],
                revise=tally["revise"], rejected=tally["reject"],
                minutes=sum(minutes for _, minutes in reviewed) if reviewed else None,
                rejection_rate=tally["reject"] / len(reviewed) if reviewed else None)


def write_csv(path, rows):
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]), lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)


def placement_rows():
    def row(level, skill, question, choices, transcript, path):
        if len(choices) != 4 or len(set(choices)) != 4 or bool(transcript) != (skill == "Listening"):
            raise ValueError(f"Malformed placement item: {question}")
        identity = f"{level}|{skill}|{question}|{transcript}"
        return dict(item_id=sha256(identity.encode()).hexdigest()[:16], level=level, skill=skill,
                    prompt=question, expected=choices[0], distractor_1=choices[1],
                    distractor_2=choices[2], distractor_3=choices[3], transcript=transcript,
                    source=str(path.relative_to(ROOT)), **DECISION)

    module = "feature-share/lessons"
    base = source_path(module, "LessonsCatalog")
    pattern = r'LessonStepUi\("([^"]+)", "[^"]+", listOf\((.*?)\), 0, "(A1|A2|B1|B2)"\)'
    for question, options, level in re.findall(pattern, base.read_text().split("val placementQuestions")[1]):
        yield row(level, "Grammar", question, re.findall(r'"([^"]+)"', options), "", base)
    session = source_path(module, "PlacementSession")
    pattern = r'item\(PlacementSkill\.(\w+), "([^"]+)", "([^"]+)", "([^"]+)"(?:, "([^"]+)")?\)'
    for skill, level, prompt, choices, transcript in re.findall(pattern, session.read_text()):
        yield row(level, skill, prompt, choices.split("|"), transcript, session)
    for level in ("A1", "A2", "B1", "B2"):
        path = source_path(module, "Placement" + level)
        skill = None
        for line in path.read_text(encoding="utf-8").split('"""')[1].splitlines():
            line = line.strip()
            if not line:
                continue
            if line.startswith("["):
                skill = line[1:-1]
                continue
            parts = line.split("|")
            if skill not in {"Grammar", "Vocabulary", "Reading", "Listening"} or len(parts) != (6 if skill == "Listening" else 5):
                raise ValueError(f"Unexpected format: {path.name}: {line}")
            yield row(level, skill, parts[0], parts[1:5], parts[5] if len(parts) == 6 else "", path)


def curriculum(path):
    pack = json.loads(path.read_text(encoding="utf-8"))
    result = {}
    for level, target in LEVELS.items():
        lessons = [lesson for unit in pack["units"] if unit["level"] == level for lesson in unit["lessons"]]
        pairs = {(word["first"].casefold().strip(), word["second"].strip()) for lesson in lessons
                 for word in lesson["vocabToSave"] if word["first"].strip() and word["second"].strip()}
        steps = Counter(question.get("skill", "Grammar") for lesson in lessons for question in lesson["steps"])
        result[level] = dict(target=target, lessons=len(lessons), distinct_lesson_pairs=len(pairs),
                             gap_against_lesson_pairs=target - len(pairs), activities=dict(steps))
    return result


def asset_register():
    common = ROOT / "core/designsystem/src/commonMain/composeResources"
    dictionary = ROOT / "feature-share/dictionary/src/commonMain/composeResources/files"
    groups = [
        ([dictionary / "german-persian.tsv", dictionary / "german-persian-attribution.txt"],
         "D05a / 2803d678", "CC-BY-SA-4.0-distribution-with-attribution", "evidence/sources/d05a.json"),
        (sorted((common / "font").glob("vazirmatn_*.ttf")) + [common / "files/licenses/Vazirmatn-OFL.txt"],
         "Vazirmatn 33.003", "font-redistribution-OFL", "https://github.com/rastikerdar/vazirmatn/blob/v33.003/OFL.txt"),
        (sorted((common / "font").glob("outfit_*.ttf")) + [common / "files/licenses/Outfit-OFL.txt"],
         "Outfit 1.100 (embedded metadata)", "font-redistribution-OFL", "https://github.com/Outfitio/Outfit-Fonts/blob/main/OFL.txt"),
        (sorted((common / "drawable").glob("vb_scene_*.png")), "design handoff", "owner-confirmation-pending", "../design/redesign-v2/README.md"),
        ([common / "files/audio/station-dialogue.wav"], "Vajehban / Sound speech", "speech-generation-documented-review-pending", "../ATTRIBUTION.md"),
    ]
    return [dict(file=str(path.relative_to(ROOT)), sha256=digest(path), source=source, scope=scope, evidence=evidence)
            for paths, source, scope, evidence in groups for path in paths]


def supplemental_content():
    workplace = source_path("feature-share/practice", "WorkplaceMaterials").read_text().split('"""')[1]
    groups = {}
    for block in workplace.split("@"):
        lines = block.strip().splitlines()
        if not lines:
            continue
        groups[lines[0]] = dict(Counter(line.strip()[0] for line in lines[1:]))
    if len(groups) != 8 or any(counts != {"D": 10, "F": 5, "R": 2} for counts in groups.values()):
        raise ValueError("Workplace materials do not cover all eight packs")

    lessons = "feature-share/lessons"
    reading = source_path(lessons, "ShortReadingForms").read_text().split('"""')[1]
    expected_forms = re.findall(r"(?m)^\s*@([^|]+)\|", reading)
    production = source_path(lessons, "ExamProductionPractice").read_text().split('"""')[1]
    forms = [line.strip().split("|") for line in production.splitlines() if line.strip()]
    if len(forms) != 27 or [item[0] for item in forms] != expected_forms or any(len(item) != 6 for item in forms):
        raise ValueError("Every reading form needs its own listening, writing and speaking tasks")

    animated = source_path("feature-share/library", "AnimatedDialogues").read_text().split('"""')[1]
    clips = []
    for block in animated.split("@"):
        lines = block.strip().splitlines()
        if not lines:
            continue
        clip, level, title, _, _ = lines[0].split("|")
        timings = [int(line.split("|")[0]) for line in lines[1:]]
        clips.append(dict(clip_id=clip, level=level, title_fa=title, reference_cues=len(timings),
                          animation_duration_ms=sum(timings), recorded_asset="", recording_license="",
                          cue_check="", educational_reviewer="", playback_check=""))
    if len(clips) != 24 or any(item["reference_cues"] != 4 for item in clips):
        raise ValueError("Recorded video intake no longer matches the script inventory")
    path = DOCS / "VIDEO_INTAKE.csv"
    if path.exists():
        with path.open(encoding="utf-8-sig") as handle:
            old = {row["clip_id"]: row for row in csv.DictReader(handle)}
        for clip in clips:
            previous = old.pop(clip["clip_id"], None)
            checks = ("recorded_asset", "recording_license", "cue_check", "educational_reviewer", "playback_check")
            if previous and any(previous[name] for name in checks):
                if any(previous[field] != str(clip[field]) for field in clip if field not in checks):
                    raise ValueError(f"Recording sheet reference changed: {clip['clip_id']}")
                clip.update((field, previous[field]) for field in checks)
        if old:
            raise ValueError("The recording sheet includes a clip absent from the catalogue")
    write_csv(path, clips)
    return dict(workplace=groups, exam_forms=len(forms), video_scripts=len(clips),
                recorded_assets=sum(bool(clip["recorded_asset"] and clip["recording_license"]) for clip in clips))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("study_pack", type=Path)
    options = parser.parse_args()
    with (DOCS / "PILOT.csv").open(encoding="utf-8-sig") as handle:
        meanings = [dict(item, **DECISION) for item in csv.DictReader(handle)]
    if len(meanings) != 100 or len(list(worksheet())) != 200:
        raise ValueError("Pilot editorial targets differ from the catalogue")
    with (DOCS / "REVIEW.csv").open(encoding="utf-8-sig") as handle:
        examples = metrics(list(csv.DictReader(handle)))
    placement = list(placement_rows())
    distribution = Counter((item["level"], item["skill"]) for item in placement)
    if len(placement) != 320 or len(distribution) != 16 or set(distribution.values()) != {20}:
        raise ValueError("Placement catalogue totals differ from the published claim")
    if len({row["item_id"] for row in placement}) != len(placement):
        raise ValueError("Duplicate placement IDs")
    production = supplemental_content()
    report = dict(supplemental=production, curriculum=curriculum(options.study_pack), example_review=examples,
                  meaning_review=editorial_sheet(DOCS / "MEANING_REVIEW.csv", meanings, "sense_id"),
                  placement_review=editorial_sheet(DOCS / "PLACEMENT_REVIEW.csv", placement, "item_id"))
    output_json(EVIDENCE / "followup-inventory.json", report)
    output_json(EVIDENCE / "sources/bundled-assets.json", asset_register())


if __name__ == "__main__":
    main()
