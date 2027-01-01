from unittest import TestCase

from pilot import summary


class PilotTest(TestCase):
    def setUp(self):
        self.rows = [dict(code=f"P{i+1:02}", consent="yes", initial="2026-01-01", retest="2026-01-08",
                          group="beginner" if i < 5 else "intermediate", baseline="0",
                          order="1", change="1", total="1", assisted="1" if i < 2 else "0") for i in range(10)]

    def test_independent_success(self):
        self.assertTrue(summary(self.rows)["target_met"])
        self.rows[-1]["change"] = "0"
        self.assertFalse(summary(self.rows)["target_met"])

    def test_invalid_observations(self):
        for invalid in (dict(consent="no"), dict(code="P11"), dict(retest="9999-01-01"), dict(code="P01"), dict(retest="2026-01-07"), dict(order="")):
            with self.assertRaises(ValueError):
                summary(self.rows[:-1] + [self.rows[-1] | invalid])
