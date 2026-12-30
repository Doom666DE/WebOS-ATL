# C7 playback checks

These Java 8 components isolate reusable parts of a webOS 3 playback experiment. They are compiled by the host tests only. No application opts in by building this repository.

| Component | Behaviour | Scope |
| --- | --- | --- |
| FilmBuffer | Reserves input space for the largest known adaptive format and rejects oversized copies | Two size classes used by the experimental element path |
| WindowSlot | Finds a sufficiently large ancestor for a collapsed child inside the same window | Callers supply a view adapter and check the owner |
| PlaybackClock | Bounds progress by measured time and submitted samples | 1001-tick video cadence and 48 kHz audio |
| AudioTimeline | Keeps the video origin when an audio track is replaced | Same-format track changes, with early and late limits |
| OutputBinding | Tracks one surface and independent audio and video claims | Bookkeeping only. Authorization and output policy belong to the caller |
| SelectionBoundary | Compares initial and final track indices independent of ordering | Requires the same group, renderer and selection pass |
| CeilingRange | Checks which inclusive upper limits could produce an observed subset | Assumes one positive integer metric and no other filter |
| SelectionExport | Recognizes the numeric write order of a Media3 1.5.1 parameter bundle | Requires an actual export on one thread. A match does not establish active player state |

Use the selection checks with indices in the original group. An unchanged subset can already be constrained before a late override. For a single metric, the largest included value and the smallest excluded value bound a possible ceiling. If different metrics explain the same subset, these checks cannot identify the parameter the player used. No check changes playback preferences.

The export check follows the [Media3 1.5.1 source](https://github.com/androidx/media/blob/1.5.1/libraries/common/src/main/java/androidx/media3/common/TrackSelectionParameters.java). The numeric fields are version-dependent. Only a complete matching sequence yields video width, height, frame rate, bitrate, viewport width and height, audio channel count and audio bitrate in that order. Treat no match as unknown. Do not substitute defaults or use a match to grant playback capabilities.

Run the checks from the repository root with Python 3 and a JDK supporting Java 8 targets.

```sh
python3 experimental/c7-playback/run.py
```

The two runtime patches on this branch correspond to the existing AudioTrack timestamp and MediaCodec flush fixes. To check them against the actual patched Java sources, choose an unused output directory.

```sh
sh runtime-build/patch-tree.sh atl ../atl-c7-check
python3 runtime-build/tests/audiotrack-timestamp/run.py ../atl-c7-check
python3 runtime-build/tests/codec-flush-wait/run.py ../atl-c7-check
```

The portable tests use synthetic values and fake view objects. The integrated device experiment used a separate application launcher, player host and operating-system playback service. Those integrations are outside this source set. The host checks make no claim about service eligibility, resolution or device certification.

The new sources are licensed under GPL-3.0-only. See the [project license](../../LICENSE).
