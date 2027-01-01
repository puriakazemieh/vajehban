"""Count bundled catalogue literals, not downloads, runtime sessions or licensed assets."""
from collections import Counter
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]


def read(module, name):
    path, = (ROOT / module / "src/commonMain").rglob(name + ".kt")
    return path.read_text(encoding="utf-8")


def inventory():
    lessons = "feature-share/lessons"
    library = read("feature-share/library", "LibraryCatalog").split("object LibraryCatalog {")[1]
    library += read("feature-share/library", "A1Media")
    library += read("feature-share/library", "A1Grammar")
    library += read("feature-share/library", "A2Media")
    library += read("feature-share/library", "B1Media")
    library += read("feature-share/library", "B2Media")
    library += read("feature-share/library", "AdvancedMedia")
    chapter_readings = read("feature-share/library", "ChapterReadings")
    library += chapter_readings
    workplace = read("feature-share/practice", "WorkplacePacks")
    catalog = read(lessons, "LessonsCatalog").split("object LessonsCatalog {")[1]
    workshop = read("core/data", "CafeUnit")
    companion = read("core/data", "Introduction")
    a1_units = companion.count("= workshop(")
    exchanges = [line for line in companion.splitlines() if line.count("|") == 7]
    if len(exchanges) != a1_units * 12:
        raise ValueError("check A1 exchanges")
    a2_sources = ("Weekend", "MovingDay")
    a2_exchanges = [line for name in a2_sources for line in read("core/data", name).splitlines() if line.count("|") == 7]
    if len(a2_exchanges) != len(a2_sources) * 12:
        raise ValueError("check A2 exchanges")
    b1_exchanges = [line for line in read("core/data", "Biography").splitlines() if line.count("|") == 7]
    if len(b1_exchanges) != 12:
        raise ValueError("check B1 biography exchanges")
    b2_exchanges = [line for line in read("core/data", "TeamMeeting").splitlines() if line.count("|") == 7]
    if len(b2_exchanges) != 12:
        raise ValueError("check B2 meeting exchanges")
    advanced = {level: [line for line in read("core/data", name).splitlines() if line.count("|") == 7]
                for level, name in (("c1", "SourceReview"), ("c2", "Irony"))}
    if any(len(lines) != 12 for lines in advanced.values()):
        raise ValueError("check advanced exchanges")
    path = catalog.split("val phonetics")[0]
    placement = read(lessons, "PlacementSession")
    placement_extension = sum(
        sum(line.count("|") in (4, 5) for line in read(lessons, f"Placement{level}").splitlines())
        for level in ("A1", "A2", "B1", "B2")
    )
    practice = read("core/drill", "GrammarPractice")
    dictionary = "\n".join(read("core/linguistics", name) for name in
                           ("OfflineDictionaryEngine", "TransportEntries", "CafeEntries", "WeekendEntries", "AdvancedEntries"))
    contrasts = read("core/linguistics", "ContrastEntries").split("internal val contrastEntries =")[1]
    noun_senses = re.findall(r'nounSense\(\d+, "[^"]+", "([^"]+)"', contrasts)
    dictionary += "\n" + contrasts
    entries = re.split(r"(?m)^\s+DictEntryModel\(", dictionary)[1:]
    if not entries or not path.count("LessonNodeUi(") or not library.count("GrammarTopicUi("):
        raise ValueError("Catalogue structure changed, review the literal counters")
    lemmas = [re.search(r'lemma\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    levels = [re.search(r'cefrLevel\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    lemmas.extend(noun_senses)
    levels.extend(["A2"] * len(noun_senses))
    return {
        "a1_pack": {"units": a1_units + 1, "authored_exchanges": len(exchanges),
                    "exchange_exercises": len(exchanges) * 5, "cafe_questions": workshop.count("    question(")},
        "a2_pack": {"units": len(a2_sources), "authored_exchanges": len(a2_exchanges), "exchange_exercises": len(a2_exchanges) * 5},
        "b1_pack": {"units": 1, "authored_exchanges": len(b1_exchanges), "exchange_exercises": len(b1_exchanges) * 5},
        "b2_pack": {"units": 1, "authored_exchanges": len(b2_exchanges), "exchange_exercises": len(b2_exchanges) * 5},
        **{f"{level}_pack": {"units": 1, "authored_exchanges": len(lines), "exchange_exercises": len(lines) * 5}
           for level, lines in advanced.items()},
        "lessons": {
            "LearningUnitUi": path.count("LearningUnitUi(") + workshop.count("StudyUnit(") + a1_units + len(a2_sources) + 2 + len(advanced),
            "LessonNodeUi": path.count("LessonNodeUi(") + workshop.count("= lesson(") + (a1_units + len(a2_sources) + 2 + len(advanced)) * 5,
            "LessonStepUi": path.count("LessonStepUi(") + len(re.findall(r"(?m)^    question\(", workshop)) + (len(exchanges) + len(a2_exchanges) + len(b1_exchanges) + len(b2_exchanges) + sum(map(len, advanced.values()))) * 5,
        },
        "phonetics": catalog.count("PhoneticRuleUi("),
        "textbook_chapters": catalog.count("TextbookChapterUi("),
        "placement": catalog.split("val placementQuestions")[1].count("LessonStepUi(")
                     + placement.count("item(PlacementSkill.") + placement_extension,
        "exam_items": catalog.count("OfficialExamItemUi(")
                      + read(lessons, "ReadingPractice").count("OfficialExamItemUi("),
        "library": {name: library.count(name + "(") for name in
                    ("GrammarTopicUi", "ReadingStoryUi", "AudioSongOrPodcastUi", "VideoLessonUi")},
        "chapter_readings": {"stories": chapter_readings.count("ReadingStoryUi("),
                             "chapters": sum(len(starts.split(",")) for starts in
                                             re.findall(r"chapterStarts = listOf\(([^)]+)\)", chapter_readings))},
        "grammar_levels": Counter(re.findall(r'GrammarTopicUi\(\s*\d+,\s*"([^"]+)"', library)),
        "workplace": {"packs": workplace.count("SituationPack("), "terms": workplace.count("Triple(")},
        "gap_questions": len(re.findall(r"(?m)^\s+gap\(", practice)),
        "dictionary": {
            "entries": len(lemmas), "unique_lemmas": len(set(lemmas)),
            "levels": Counter(levels),
            "examples": len(noun_senses) + sum(e.count("DictExampleSentence(") for e in entries),
            "verb_tables": sum(e.count("VerbConjugationTable(") for e in entries),
            "noun_tables": sum(e.count("NounDeclensionTable(") for e in entries),
            "frequency_rank": sum(bool(re.search(r"freqRank\s*=\s*\d+", e)) for e in entries),
        },
    }


if __name__ == "__main__":
    print(json.dumps(inventory(), indent=2, ensure_ascii=False, sort_keys=True))
