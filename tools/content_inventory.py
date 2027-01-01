"""Count the authored catalogues and the packaged dictionary resource."""
from collections import Counter
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]


def read(module, name):
    path, = (ROOT / module / "src/commonMain").rglob(name + ".kt")
    return path.read_text(encoding="utf-8")


def dictionary_catalogue():
    dictionary = "\n".join(read("core/linguistics", name) for name in
                           ("OfflineDictionaryEngine", "TransportEntries", "CafeEntries", "WeekendEntries", "AdvancedEntries", "WorkshopEntries", "ClinicEntries"))
    contrasts = read("core/linguistics", "ContrastEntries").split("internal val contrastEntries =")[1]
    noun_senses = re.findall(r'nounSense\(\d+, "[^"]+", "([^"]+)"', contrasts)
    dictionary += "\n" + contrasts
    entries = re.split(r"(?m)^\s+DictEntryModel\(", dictionary)[1:]
    if not entries:
        raise ValueError("Catalogue structure changed, review the literal counters")
    lemmas = [re.search(r'lemma\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    levels = [re.search(r'cefrLevel\s*=\s*"([^"]+)"', entry)[1] for entry in entries]
    lemmas.extend(noun_senses)
    levels.extend(["A2"] * len(noun_senses))
    return entries, lemmas, levels, noun_senses


def inventory():
    lessons = "feature-share/lessons"
    library = read("feature-share/library", "LibraryCatalog").split("object LibraryCatalog {")[1]
    library += read("feature-share/library", "A1Media")
    library += read("feature-share/library", "A1Grammar")
    library += read("feature-share/library", "A2Media")
    library += read("feature-share/library", "A2Grammar")
    library += read("feature-share/library", "B1Media")
    library += read("feature-share/library", "B1ContinuationMedia")
    library += read("feature-share/library", "B1Grammar")
    library += read("feature-share/library", "B2Media")
    library += read("feature-share/library", "B2ContinuationMedia")
    library += read("feature-share/library", "B2Grammar")
    library += read("feature-share/library", "C1Grammar")
    library += read("feature-share/library", "C1ContinuationMedia")
    library += read("feature-share/library", "C2Grammar")
    library += read("feature-share/library", "C2ContinuationMedia")
    listening_supplement = read("feature-share/library", "ListeningSupplement")
    supplement_levels = re.findall(r'(?m)^    spoken\(\d+L, "([A-C][12])"', listening_supplement)
    library += read("feature-share/library", "AdvancedMedia")
    chapter_readings = read("feature-share/library", "ChapterReadings")
    library += chapter_readings
    animated_dialogues = read("feature-share/library", "AnimatedDialogues")
    clip_count = len(re.findall(r"(?m)^\s*@20\d{3}\|", animated_dialogues))
    clip_cues = len(re.findall(r"(?m)^\s*\d+\|[^|\n]+\|[^|\n]+$", animated_dialogues))
    clip_practice = len(re.findall(r"(?m)^\s*20\d{3}\|", animated_dialogues))
    library += read("feature-share/library", "WorkshopCompanions")
    advanced_questions = sum(sum(line.count("|") in (4, 5) for line in read(lessons, f"AdvancedPractice{level}").splitlines())
                             for level in ("C1", "C2"))
    workplace = read("feature-share/practice", "WorkplacePacks")
    workplace_phrases = read("feature-share/practice", "WorkplacePhrases")
    workplace_materials = read("feature-share/practice", "WorkplaceMaterials").split('"""')[1]
    exam_production = read(lessons, "ExamProductionPractice").split('"""')[1]
    regional = read("feature-share/practice", "RegionalPacks").split('"""')[1]
    catalog = read(lessons, "LessonsCatalog").split("object LessonsCatalog {")[1]
    workshop = read("core/data", "CafeUnit")
    companion = read("core/data", "Introduction")
    a1_units = companion.count("= workshop(")
    exchanges = [line for line in companion.splitlines() if line.count("|") == 7]
    if len(exchanges) != a1_units * 12:
        raise ValueError("check A1 exchanges")
    workshop_sources = {
        "a2": ("Weekend", "MovingDay", "Registration", "ClinicAppointment", "ClothingComparison", "TransitDisruption",
               "SharedMeal", "MissedClass", "HotelChange", "BuildingRequest"),
        "b1": ("Biography", "JobSearch", "JobInterview", "RoommateConflict"),
        "b2": ("TeamMeeting", "Production", "Negotiation", "NewsArticle"),
        "c1": ("SourceReview", "PolicyBrief"),
        "c2": ("Irony", "AppliedTranslation"),
    }
    authored = {
        level: sum(sum(line.count("|") == 7 for line in read("core/data", name).splitlines())
                   for name in names)
        for level, names in workshop_sources.items()
    }
    for level, names in workshop_sources.items():
        if authored[level] != len(names) * 12:
            raise ValueError(f"check {level} exchanges")
    for level, source, factory in (
        ("b1", "B1Continuation", "b1Workshop"),
        ("b2", "B2FurtherUnits", "b2Workshop"),
        ("c1", "C1Continuation", "c1Workshop"),
        ("c2", "C2Continuation", "c2Workshop"),
    ):
        units = read("core/data", source)
        unit_count = len(re.findall(rf"(?m)^    {factory}\(\d+", units))
        continuation_exchanges = sum(line.count("|") == 7 for line in units.splitlines())
        if continuation_exchanges != unit_count * 12:
            raise ValueError(f"check {level} continuation exchanges")
        authored[level] += continuation_exchanges
    additional_units = sum(count // 12 for count in authored.values())
    path = catalog.split("val phonetics")[0]
    placement = read(lessons, "PlacementSession")
    placement_extension = sum(
        sum(line.count("|") in (4, 5) for line in read(lessons, f"Placement{level}").splitlines())
        for level in ("A1", "A2", "B1", "B2")
    )
    practice = read("core/drill", "GrammarPractice")
    short_forms = read(lessons, "ShortReadingForms").split('"""')[1]
    a1_grammar_questions = sum(line.count("|") == 4 for line in read("core/drill", "A1GrammarPractice").splitlines())
    grammar_bank_questions = {
        level: sum(
            sum(line.count("|") == 4 for line in read("core/drill", f"{level}GrammarBank{index}").splitlines())
            for index in range(1, parts + 1)
        )
        for level, parts in {"A2": 3, "B1": 3, "B2": 3, "C1": 3, "C2": 4}.items()
    }
    entries, lemmas, levels, noun_senses = dictionary_catalogue()
    bundled_path = ROOT / "feature-share/dictionary/src/commonMain/composeResources/files/german-persian.tsv"
    bundled_rows = [row.split("\t") for row in bundled_path.read_text(encoding="utf-8").splitlines()]
    bundled_keys = {row[1].lower() for row in bundled_rows}
    seed_keys = {lemma.lower() for lemma in lemmas}
    if len(bundled_keys) != len(bundled_rows) or bundled_keys & seed_keys:
        raise ValueError("Bundled dictionary contains duplicate headwords")
    if not path.count("LessonNodeUi(") or not library.count("GrammarTopicUi("):
        raise ValueError("Catalogue structure changed, review the literal counters")
    return {
        "a1_pack": {"units": a1_units + 1, "authored_exchanges": len(exchanges),
                    "exchange_exercises": len(exchanges) * 5, "cafe_questions": workshop.count("    question(")},
        **{f"{level}_pack": {"units": count // 12, "authored_exchanges": count,
                            "exchange_exercises": count * 5} for level, count in authored.items()},
        "lessons": {
            "LearningUnitUi": path.count("LearningUnitUi(") + workshop.count("StudyUnit(") + a1_units + additional_units,
            "LessonNodeUi": path.count("LessonNodeUi(") + workshop.count("= lesson(") + (a1_units + additional_units) * 5,
            "LessonStepUi": path.count("LessonStepUi(") + len(re.findall(r"(?m)^    question\(", workshop)) + (len(exchanges) + sum(authored.values())) * 5,
        },
        "phonetics": catalog.count("PhoneticRuleUi("),
        "textbook_chapters": catalog.count("TextbookChapterUi("),
        "placement": catalog.split("val placementQuestions")[1].count("LessonStepUi(")
                     + placement.count("item(PlacementSkill.") + placement_extension,
        "advanced_practice_questions": advanced_questions,
        "exam_supplemented_forms": sum(line.count("|") == 5 for line in exam_production.splitlines()),
        "short_reading_forms": {"forms": short_forms.count("@"),
                                "questions": sum(line.count("|") == 4 for line in short_forms.splitlines())},
        "exam_items": catalog.count("OfficialExamItemUi(")
                      + read(lessons, "ReadingPractice").count("OfficialExamItemUi("),
        "library": {
            **{name: library.count(name + "(") for name in
               ("GrammarTopicUi", "ReadingStoryUi")},
            "AudioSongOrPodcastUi": library.count("AudioSongOrPodcastUi(") + len(supplement_levels),
            "VideoLessonUi": library.count("VideoLessonUi(") + clip_count,
        },
        "authored_listening_levels": Counter(
            re.findall(r'AudioSongOrPodcastUi\(1[3]\d{3}L, "گفت‌وگو", "([A-C][12])"', library)
            + supplement_levels
        ),
        "animated_dialogues": {"clips": clip_count, "timed_cues": clip_cues, "questions": clip_practice},
        "chapter_readings": {"stories": chapter_readings.count("ReadingStoryUi("),
                             "chapters": sum(len(starts.split(",")) for starts in
                                             re.findall(r"chapterStarts = listOf\(([^)]+)\)", chapter_readings))},
        "grammar_levels": Counter(re.findall(r'GrammarTopicUi\(\s*\d+L?,\s*"([^"]+)"', library)),
        "regional": {"packs": regional.count("@"), "terms": sum(line.count("|") == 2 for line in regional.splitlines())},
        "workplace": {"packs": workplace.count("SituationPack("), "terms": workplace.count("Triple("),
                      "dialogues": len(re.findall(r"(?m)^\s*D\|", workplace_materials)),
                      "documents": len(re.findall(r"(?m)^\s*F\|", workplace_materials)),
                      "roleplays": len(re.findall(r"(?m)^\s*R\|", workplace_materials)),
                      "phrases": sum(line.count("|") == 1 for line in workplace_phrases.splitlines()
                                     if "line.split" not in line)},
        "a1_grammar_questions": a1_grammar_questions,
        **{f"{level.lower()}_grammar_questions": count for level, count in grammar_bank_questions.items()},
        "gap_questions": len(re.findall(r"(?m)^\s+gap\(", practice)),
        "dictionary": {
            "entries": len(lemmas), "unique_lemmas": len(seed_keys),
            "imported_headwords": len(bundled_keys),
            "imported_articles": sum(row[2] in {"der", "die", "das"} for row in bundled_rows),
            "searchable_headwords": len(seed_keys | bundled_keys),
            "levels": Counter(levels),
            "examples": len(noun_senses) + sum(e.count("DictExampleSentence(") for e in entries),
            "verb_tables": sum(e.count("VerbConjugationTable(") for e in entries),
            "noun_tables": sum(e.count("NounDeclensionTable(") for e in entries),
            "frequency_rank": sum(bool(re.search(r"freqRank\s*=\s*\d+", e)) for e in entries),
        },
    }


if __name__ == "__main__":
    print(json.dumps(inventory(), indent=2, ensure_ascii=False, sort_keys=True))
