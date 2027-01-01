from unittest import TestCase

from pilot import capacity, summary


class PilotTest(TestCase):
    def setUp(self):
        self.rows = [dict(code=f"P{i+1:02}", consent="yes", initial="2026-01-01", retest="2026-01-08",
                          group="beginner" if i < 5 else "intermediate", baseline="0",
                          order="1", change="1", total="1", assisted="1" if i < 2 else "0") for i in range(10)]

    def test_independent_success(self):
        self.assertTrue(summary(self.rows)["target_met"])
        self.rows[-1]["change"] = "0"
        self.assertFalse(summary(self.rows)["target_met"])
        self.rows[0]["baseline"] = "1"
        result = summary(self.rows)
        self.assertEqual(result["groups"]["beginner"], {
            "participants": 5, "baseline": 1, "independent_after_week": 3, "improved": 3, "declined": 1,
        })
        self.assertEqual(result["groups"]["intermediate"]["independent_after_week"], 4)
        self.assertEqual(result["improved"], 7)

    def test_invalid_observations(self):
        for invalid in (dict(consent="no"), dict(code="P11"), dict(retest="9999-01-01"), dict(code="P01"), dict(retest="2026-01-07"), dict(order="")):
            with self.assertRaises(ValueError):
                summary(self.rows[:-1] + [self.rows[-1] | invalid])


    def test_capacity_counts_accepted_work_per_hour(self):
        rows = [
            dict(artifact="example", minutes="30", produced="10", accepted="6"),
            dict(artifact="example", minutes="15", produced="4", accepted="3"),
        ]
        self.assertEqual(capacity(rows)["example"]["accepted_per_hour"], 12)
        with self.assertRaises(ValueError):
            capacity([dict(artifact="example", minutes="15", produced="4", accepted="5")])
