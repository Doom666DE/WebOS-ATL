#!/bin/sh
# Reconstruct and compare the selected Java source from the supplied official ATL source (tested v0.2.267) and PR #80.
set -eu
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
BASE=${1:?usage: reproduce-current.sh /path/to/official-ATL-source}
TMP=$(mktemp -d)
trap 'rm -rf -- "$TMP"' EXIT HUP INT TERM
cp -r "$HERE/stubs" "$TMP/stubs"
cp "$HERE/run.sh" "$HERE/PR80DispatchTest.java" "$TMP/"
mkdir -p "$TMP/tree/src/api-impl/android/media" "$TMP/out"
cd "$TMP/tree"
printf 'package android.media;\n\npublic class MediaCrypto {\n}\n' > src/api-impl/android/media/MediaCrypto.java
for p in "$BASE"/runtime-build/patchset/atl/*.patch; do
  case $(basename "$p") in 1930-*|1940-*|1950-*) continue;; esac
  grep -Eq '^\+\+\+ b/src/api-impl/android/media/(AtlAes|AtlClearKey|AtlHwCaps|MediaCrypto|MediaCryptoException|MediaDrm|MediaDrmException|UnsupportedSchemeException)\.java$' "$p" || continue
  git apply --include='src/api-impl/android/media/AtlAes.java' --include='src/api-impl/android/media/AtlClearKey.java' --include='src/api-impl/android/media/AtlHwCaps.java' --include='src/api-impl/android/media/MediaCrypto.java' --include='src/api-impl/android/media/MediaCryptoException.java' --include='src/api-impl/android/media/MediaDrm.java' --include='src/api-impl/android/media/MediaDrmException.java' --include='src/api-impl/android/media/UnsupportedSchemeException.java' "$p"
done
git apply "$HERE/pr80-selected-java.patch"
cd "$TMP"
status=0; sh run.sh > "$TMP/upstream.log" 2>&1 || status=$?
cat "$TMP/upstream.log"
grep -q 'checks=16 failures=8' "$TMP/upstream.log" || { echo 'Unexpected baseline/compile failure'; exit 1; }
[ "$status" -ne 0 ]
git -C tree apply "$HERE/session-ownership-f066240.patch"
sh run.sh > "$TMP/candidate.log" 2>&1
cat "$TMP/candidate.log"
grep -q 'checks=16 failures=0' "$TMP/candidate.log"
