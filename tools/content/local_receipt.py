"""Pin the authored and mixed source files without inferring distribution rights."""
import hashlib
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[2]


def receipt():
    paths = subprocess.check_output(["git", "ls-files", "*.kt"], cwd=ROOT, text=True).splitlines()
    for name in ("A1Workshop", "CafeUnit", "Introduction", "ContrastEntries", "A1Media", "A1Grammar",
                 "Weekend", "WeekendEntries", "A2Media", "A2Grammar", "MovingDay", "PlacementSession",
                 "Biography", "B1Media", "B1Grammar", "TeamMeeting", "B2Media", "B2Grammar",
                 "SourceReview", "Irony", "AdvancedMedia", "C1Grammar", "C2Grammar", "AdvancedEntries",
                 "CafeEntries", "TransportEntries", "OfflineDictionaryEngine", "LibraryCatalog",
                 "WorkplacePacks", "RegionalPacks", "ChapterReadings", "AnimatedDialogues", "Registration", "ClinicAppointment", "ClothingComparison", "TransitDisruption",
                 "SharedMeal", "MissedClass", "HotelChange", "BuildingRequest", "JobSearch", "JobInterview", "RoommateConflict", "Production",
                 "PolicyBrief", "AppliedTranslation", "WorkshopCompanions", "WorkshopEntries", "ClinicEntries",
                 "A1GrammarPractice", "A2GrammarPractice", "A2GrammarBank1", "A2GrammarBank2", "A2GrammarBank3",
                 "B1GrammarPractice", "B1GrammarBank1", "B1GrammarBank2", "B1GrammarBank3",
                 "B2GrammarPractice", "B2GrammarBank1", "B2GrammarBank2", "B2GrammarBank3",
                 "C1GrammarPractice", "C1GrammarBank1", "C1GrammarBank2", "C1GrammarBank3",
                 "C2GrammarPractice", "C2GrammarBank1", "C2GrammarBank2", "C2GrammarBank3", "C2GrammarBank4",
                 "ShortReadingForms", "AdvancedPracticeC1", "AdvancedPracticeC2", "PlacementA1", "PlacementA2", "PlacementB1", "PlacementB2"):
        candidates = [p for p in paths if p.endswith("/" + name + ".kt")]
        if name in ("A1Grammar", "A2Grammar", "B1Grammar", "B2Grammar", "C1Grammar", "C2Grammar"):
            candidates = [p for p in candidates if p.startswith("feature-share/library/")]
        path, = candidates
        data = (ROOT / path).read_bytes()
        version = subprocess.check_output(["git", "log", "-1", "--format=%H", "--", path],
                                          cwd=ROOT, text=True).strip()
        if subprocess.check_output(["git", "show", version + ":" + path], cwd=ROOT) != data:
            raise ValueError("commit content changes before recording " + path)
        yield dict(path=path, commit=version, sha256=hashlib.sha256(data).hexdigest(),
                   origin="mixed" if name in ("CafeEntries", "TransportEntries", "OfflineDictionaryEngine",
                                               "LibraryCatalog") else "project_ai_assisted",
                   independent_review="pending", distribution_approval="pending")


if __name__ == "__main__":
    print(json.dumps(list(receipt()), indent=2))
