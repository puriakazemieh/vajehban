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
    catalog = read(lessons, "LessonsCatalog").split("object LessonsCatalog {")[1]
    workshop = read(lessons, "CafeUnit")
    path = catalog.split("val phonetics")[0]
    placement = read(lessons, "PlacementSession")
    practice = read("core/drill", "GrammarPractice")
    dictionary = "\n".join(read("core/linguistics", name) for name in
                           ("OfflineDictionaryEngine", "TransportEntries", "CafeEntries"))
    entries = re.split(r"(?m)^\s+DictEntryModel\(", dictionary)[1:]
    if not entries or not path.count("LessonNodeUi(") or not library.count("GrammarTopicUi("):
        raise ValueError("Catalogue structure changed, review the literal counters")
    lemmas = [re.search(r'lemma\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    levels = [re.search(r'cefrLevel\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    return {
        "lessons": {
            "LearningUnitUi": path.count("LearningUnitUi(") + workshop.count("LearningUnitUi("),
            "LessonNodeUi": path.count("LessonNodeUi(") + workshop.count("= lesson("),
            "LessonStepUi": path.count("LessonStepUi(") + len(re.findall(r"(?m)^    question\(", workshop)),
        },
        "phonetics": catalog.count("PhoneticRuleUi("),
        "textbook_chapters": catalog.count("TextbookChapterUi("),
        "placement": catalog.split("val placementQuestions")[1].count("LessonStepUi(")
                     + placement.count("item(PlacementSkill."),
        "exam_items": catalog.count("OfficialExamItemUi(")
                      + read(lessons, "ReadingPractice").count("OfficialExamItemUi("),
        "library": {name: library.count(name + "(") for name in
                    ("GrammarTopicUi", "ReadingStoryUi", "AudioSongOrPodcastUi", "VideoLessonUi")},
        "grammar_levels": Counter(re.findall(r'GrammarTopicUi\(\s*\d+,\s*"([^"]+)"', library)),
        "gap_questions": len(re.findall(r"(?m)^\s+gap\(", practice)),
        "dictionary": {
            "entries": len(entries), "unique_lemmas": len(set(lemmas)),
            "levels": Counter(levels),
            "examples": sum(e.count("DictExampleSentence(") for e in entries),
            "verb_tables": sum(e.count("VerbConjugationTable(") for e in entries),
            "noun_tables": sum(e.count("NounDeclensionTable(") for e in entries),
            "frequency_rank": sum(bool(re.search(r"freqRank\s*=\s*\d+", e)) for e in entries),
        },
    }


if __name__ == "__main__":
    print(json.dumps(inventory(), indent=2, ensure_ascii=False, sort_keys=True))
