from unittest import TestCase
from audit import metrics, worksheet, ROOT
import csv


class EditorialTest(TestCase):
    def test_shipped_sheet(self):
        with (ROOT / "docs/content/REVIEW.csv").open() as f:
            self.assertEqual(metrics(list(csv.DictReader(f)))["examples"], 200)

    def test_reviewed_denominator(self):
        rows = list(worksheet())
        self.assertIsNone(metrics(rows)["rejection_rate"])
        rows[0].update(decision="reject", reviewer="fixture", correction="test", minutes="1.5")
        rows[1].update(decision="accept", reviewer="fixture", minutes="2")
        self.assertEqual(metrics(rows)["rejection_rate"], 0.5)
        self.assertEqual(metrics(rows)["minutes"], 3.5)
        for change in (dict(minutes="nan"), dict(reviewer=" "), dict(de="stale"), dict(correction="")):
            with self.assertRaises(ValueError):
                metrics([rows[0] | change] + rows[1:])
