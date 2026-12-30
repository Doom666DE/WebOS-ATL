# PR #80: C7 compatibility regression review

PR head: d567882154097037fcf17362e6d00b2f39b63d81 (30 Dec 2026). The isolated tests were run on f28f50d0f6be6bb71a6a1c8b250ef430e56d717e; we verified identical blob IDs and paths across both complete recursive source trees after the squash. Official base: ATL v0.2.267, target 3766b89de6c308915cf3f40479bf44a9eae49734. Prior 0.2.266 reproductions remain valid as historical evidence. The latest official base was tested separately.

| Isolated host tests | Current PR | Candidate |
|---|---:|---:|
| Native capability advertisement (stubbed probe) | 9/9 | No extra patch needed |
| ClearKey session ownership/lifecycle | 8/16 | 16/16 |
| Provider manifest validation (mocked subprocess) | 3/5 | 5/5 |

The PR now conservatively advertises only the verified platform capability, so our former C7 guard patch is superseded. The session patch preserves upstream session event routing and release behavior while checking ownership before operating on sessions; the strict ABI type patch prevents a boolean/float manifest field from comparing equal to a supported integer ABI. These are isolated synthetic tests, not a complete runtime build and not evidence of working C7 Widevine or Paramount+ playback. The session test uses owned synthetic ClearKey fixtures; native capability and discovery use mocks. No proprietary provider, protected content, login data, or device access is required.

## Reproduction on a Linux host
Dependencies: Python 3, JDK (javac/java), git, C compiler, libc development headers. Obtain the official unmodified source from https://github.com/sarahahzub/WebOS-ATL/releases/tag/v0.2.267 and unpack. Run:

```
sh reproduce-all.sh /absolute/path/to/WebOS-ATL-0.2.267
```

Expected baseline failures are intentional. The summary records only the three isolated test sets. For sources, see https://github.com/sarahahzub/WebOS-ATL/pull/80 and https://github.com/Lauri-Nomme/WebOS-ATL/commit/f28f50d0f6be6bb71a6a1c8b250ef430e56d717e . Upstream ATL source is GPL-3.0; LICENSE included. Regression harness and proposed changes can be reviewed alongside the upstream source; do not treat this packet as a distributable TV binary.
