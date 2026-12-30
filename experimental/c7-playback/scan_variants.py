# SPDX-License-Identifier: GPL-3.0-only
"""Scan prefiltered numeric video reports. Emit only variant and selection data."""
import re
import sys
from pathlib import Path

ROW = re.compile(
    r"\d+ (group_count|selection_count|group_variant|selection_variant)="
    r"(\d{1,3}r\d{1,2})_(\d{1,3})"
    r"(?:_(avc|hevc|dvp\d\dl\d\d)_(\d{1,5})x(\d{1,5})_(-?\d{1,9}))?"
)


def groups(lines):
    """Use one input per playback process. Require complete, matching index sets."""
    reports = {}
    for line in lines:
        match = ROW.fullmatch(line.strip())
        if not match:
            continue
        key, report, index, codec, width, height, rate = match.groups()
        data = reports.setdefault(report, {"group": {}, "selection": {}})
        category, kind = key.split("_")
        i = int(index)
        if kind == "count":
            if codec or key in data or not 1 <= i <= 96:
                data["invalid"] = True
            data[key] = i
        elif not codec or i in data[category] or min(int(width), int(height), int(rate)) <= 0:
            data["invalid"] = True
        else:
            data[category][i] = (codec, int(width), int(height), int(rate))

    for report, data in reports.items():
        offered, chosen = data["group"], data["selection"]
        if data.get("invalid") or not offered or not chosen:
            continue
        if set(offered) != set(range(data.get("group_count", 0))):
            continue
        if len(chosen) != data.get("selection_count") or not chosen.items() <= offered.items():
            continue
        yield report, tuple(offered[i] for i in range(len(offered))), frozenset(chosen)


def summary(lines, limit=2500000):
    """Keep distinct groups and flag rows where the two ceilings disagree."""
    seen = set()
    for report, rows, chosen in groups(lines):
        if (rows, chosen) in seen:
            continue
        seen.add((rows, chosen))
        for i, (codec, width, height, rate) in enumerate(rows):
            size = width <= 960 and height <= 544
            bitrate = rate <= limit
            if (width, height) not in ((1280, 720), (1920, 1080)) and size == bitrate:
                continue
            status = "in-pool" if i in chosen else "outside-pool"
            prediction = "same" if size == bitrate else "size-only" if size else "rate-only"
            yield f"{report} {codec} {width}x{height} {rate} {status} {prediction}"


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Supply one filtered event file")
    with Path(sys.argv[1]).open(encoding="utf-8-sig") as source:
        for result in summary(source):
            print(result)
