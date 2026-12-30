# C7 playback checks

These Java 8 components isolate reusable parts of a webOS 3 playback experiment. They are compiled by the host tests only. No application opts in by building this repository.

| Component | Behaviour | Scope |
| --- | --- | --- |
| FilmBuffer | Reserves input space for the largest known adaptive format and rejects oversized copies | Two size classes used by the experimental element path |
| WindowSlot | Finds a sufficiently large ancestor for a collapsed child inside the same window | Callers supply a view adapter and check the owner |
| LayoutScale | Cross-checks resource and configuration density, dp and window pixels | Full-window layouts with integer scaling and a fixed orientation. Never limits a media track |
| VideoRouteFilter | Returns a subset of optional video decoders for compatibility tests | `nodv` omits Dolby Vision. `avc` omits Dolby Vision and HEVC. Other video families and audio are left alone |
| PlaybackClock | Bounds progress by measured time and submitted samples | 1001-tick video cadence and 48 kHz audio |
| AudioTimeline | Keeps the video origin when an audio track is replaced | Same-format track changes, with early and late limits |
| OutputBinding | Tracks one surface and independent audio and video claims | Bookkeeping only. Authorization and output policy belong to the caller |
| SelectionBoundary | Compares initial and final track indices independent of ordering | Requires the same group, renderer and selection pass |
| CeilingRange | Checks which inclusive upper limits could produce an observed subset | Assumes one positive integer metric and no other filter |
| SharedCeiling | Compares the same metric across multiple complete groups and reports the limiting track indices | Assumes one fixed bound across comparable selections. Fully selected groups supply a lower bound only |
| CeilingComparison | Tests a size ceiling and a declared video bitrate ceiling independently against the entire adaptive set | Requires complete positive measurements. Matching both leaves the cause unresolved. Link speed and bandwidth estimates are separate metrics |
| SelectionExport | Recognizes the numeric write order of a Media3 1.5.1 parameter bundle | Requires an actual export on one thread. A match does not establish active player state |
| SecureInputPolicy | Rejects an explicit protected dispatch without an owned, bound session | An independent precondition. Never grants a license or declares codec support |

The inventory filter accepts only the caller's existing rows, in the original order. Unknown modes leave the list unchanged. It does not convert an input stream, select a track or provide a decoder. Compare the selected group and its delivered subset independently. An application can switch groups, keep its existing group or fail if it has no supported alternative.

Use the selection checks with indices in the original group. An unchanged subset can already be constrained before a late override. For a single metric, the largest included value and the smallest excluded value bound a possible ceiling. If different metrics explain the same subset, these checks cannot identify the parameter the player used. No check changes playback preferences.

Run `python3 scan_variants.py FILE` on one prefiltered numeric event file per process.
The scanner matches group and selection counts and indexed variants by report and renderer,
then lists 720p and 1080p rows and any other rows where a 960 × 544 ceiling and a
2,500,000 bit/s ceiling disagree. The last column indicates which hypothetical ceiling
would admit the row. `same` means both agree. A pool entry alone proves neither license
approval nor actual playback. Check the report sequence to distinguish lead-ins,
fallback attempts and the main feature. Run `python3 test_scan_variants.py` for fixtures.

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

## Android decoder survey

The optional Android API 24+ helper in `android/DecoderSurvey.java` runs after track selection. Pass only numeric format descriptors. It creates fresh MediaFormat objects for each lookup, without allocating codecs or starting sessions. The default query has no feature requirement. The secure and adaptive queries each require one feature. The combined result requires profile, bitrate, frame size, frame rate and format support on the same decoder. Check the separate feature results independently. None of the queries establishes a playback grant, negotiated resolution or audio track availability.

Run `python3 experimental/c7-playback/android/test_survey.py` to test the query code with synthetic Java fixtures, including two decoders that individually satisfy different requirements. For Android builds, compile the helper against the Android SDK. The main runtime does not include it automatically.

## Media3 host comparison

The optional Android helper `RendererProbe` uses the Media3 1.5.1 video renderer with the platform's default decoder list. Supply numeric Dolby Vision profile 5 descriptors only. The output contains format, adaptive, hardware acceleration, decoder and tunneling support in that order. An empty DRM descriptor tests a lookup branch only. It cannot confirm authorization, decode performance or which tracks a different player accepts. No player is created and no media is opened by this helper.

The optional host fixture uses two synthetic decoder lists with the Media3 1.5.1 renderer and selector. Only one list includes a separate secure decoder. Both receive the same seven numeric format descriptions. Each run checks a UHD viewport, two explicit limits (bitrate and dimensions) and three smaller viewports (960×540, 1280×720 and 1920×1080). The smaller viewports model what would happen if a caller used those values as pixel dimensions. No application parameters are inferred. An empty DRM descriptor exercises format queries on the host. There is no media, session, network request or device application in this comparison.

The host runs both inventories with and without hardware acceleration, checking all five support fields for every format. The 40 selector checks cover four synthetic environments. No device capabilities are changed.

Cases 6–9 deliberately put a synthetic 720p variant below the 540p variant in average bitrate. With a 2 Mbit/s cap the selector includes this 720p variant when its peak is unknown. A declared 3.2 Mbit/s peak excludes it again. The 960 × 544 size ceiling excludes it in both cases. These fixtures modify only host test data.

Use a JDK with Python 3 and your own local dependencies. The dependency root contains `aar/<artifact>-1.5.1/classes.jar` from extracted Media3 AARs and `deps/*.jar` for their dependencies.

```sh
python3 experimental/c7-playback/media3/run.py "$MEDIA3_DEPS" "$ANDROID_HOME/platforms/android-35/android.jar"
```

The new sources are licensed under GPL-3.0-only. See the [project license](../../LICENSE).
