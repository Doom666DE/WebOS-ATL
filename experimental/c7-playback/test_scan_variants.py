# SPDX-License-Identifier: GPL-3.0-only
import unittest
from scan_variants import summary


def sample(rate, choose=False):
    first = "0_avc_1280x720_" + str(rate)
    second = "1_avc_960x540_1600000"
    lines = [
        "1 group_count=1r0_2",
        "2 selection_count=1r0_" + ("2" if choose else "1"),
        "3 group_variant=1r0_" + second,
        "4 group_variant=1r0_" + first,
        "5 selection_variant=1r0_" + second,
    ]
    if choose:
        lines.append("6 selection_variant=1r0_" + first)
    return lines


class ScanTest(unittest.TestCase):
    def test_limit(self):
        for rate in (2499999, 2500000, 2500001):
            tag = "same" if rate > 2500000 else "rate-only"
            for chosen in (True, False):
                status = "in-pool" if chosen else "outside-pool"
                self.assertEqual(list(summary(sample(rate, chosen))),
                                 [f"1r0 avc 1280x720 {rate} {status} {tag}"])

    def test_incomplete_or_duplicate(self):
        lines = sample(2000000)
        for incomplete in (lines[1:], lines[:-1], lines + lines[:1], lines + lines[-1:],
                           lines[:-1] + [lines[-1].replace("1600000", "1600001")],
                           sample(-1), sample(0)):
            self.assertEqual(list(summary(incomplete)), [])

    def test_same_variant_different_pool(self):
        lines = sample(2000000)
        lines += [s.replace("1r0", "2r0") for s in sample(2000000)]
        lines += [s.replace("1r0", "3r0") for s in sample(2000000, True)]
        self.assertEqual(len(list(summary(lines))), 2)

    def test_high_bitrate_small_frame(self):
        lines = [s.replace("1600000", "2600000") for s in sample(3000000)]
        self.assertIn("1r0 avc 960x540 2600000 in-pool size-only", list(summary(lines)))

    def test_ignore_unrelated_data(self):
        lines = ["7 group_variant=1r0_2_avc_1280x720_2000000 extra", "unrelated"]
        self.assertEqual(list(summary(lines + sample(2100000))), list(summary(sample(2100000))))


if __name__ == "__main__":
    unittest.main()
