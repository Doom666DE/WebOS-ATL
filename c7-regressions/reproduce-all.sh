#!/bin/sh
set -eu
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
BASE=$(realpath "$1")
TMP=$(mktemp -d)
trap 'rm -rf -- "$TMP"' EXIT HUP INT TERM
sh "$HERE/session/reproduce-current.sh" "$BASE"
cc -O2 -I "$BASE/native/atlvdec" "$HERE/caps/cap_probe.c" "$HERE/caps/caps.pr80.c" -lpthread -ldl -o "$TMP/caps-probe"
python3 "$HERE/caps/test_caps.py" "$TMP/caps-probe"
status=0
python3 "$HERE/discovery/test_discovery.py" "$HERE/discovery/drm_plugins.pr80.py" > "$TMP/discovery-baseline.log" 2>&1 || status=$?
cat "$TMP/discovery-baseline.log"
[ "$status" -ne 0 ]
grep -q '^3/5 passed$' "$TMP/discovery-baseline.log"
python3 "$HERE/discovery/test_discovery.py" "$HERE/discovery/drm_plugins.candidate.py"
