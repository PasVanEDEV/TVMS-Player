#!/usr/bin/env bash
# T-085: the largest methods of the app in the release APK, in 16-bit dex code units.
# Android leaves very large methods uncompiled (they run in the interpreter); the usual threshold is 10,000 code units.
#
# Usage: bash .claude/scripts/method-sizes.sh [APK] [LIMIT] [COUNT]
#   APK    default app/build/outputs/apk/release/app-release.apk
#   LIMIT  exit code 1 when an app method (com.ipvio.stream) is larger (default 10000; 0 = no check)
#   COUNT  how many methods to print (default 10)
set -euo pipefail
cd "$(dirname "$0")/../.."
APK="${1:-app/build/outputs/apk/release/app-release.apk}"
LIMIT="${2:-10000}"
COUNT="${3:-10}"
SDK="${ANDROID_HOME:-${LOCALAPPDATA:-}/Android/Sdk}"
[ -d "$SDK" ] || SDK="$HOME/Library/Android/sdk"
DEXDUMP="$(ls "$SDK"/build-tools/*/dexdump* 2>/dev/null | sort | tail -1)"
[ -n "$DEXDUMP" ] || { echo "method-sizes: dexdump not found under $SDK/build-tools" >&2; exit 2; }
[ -f "$APK" ] || { echo "method-sizes: $APK not found (build it first)" >&2; exit 2; }
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
unzip -q -o "$APK" 'classes*.dex' -d "$TMP"
for d in "$TMP"/classes*.dex; do "$DEXDUMP" -d "$d" 2>/dev/null; done | python -I -c '
import re, sys
limit, count = int(sys.argv[1]), int(sys.argv[2])
cls = meth = None
rows = []
for line in sys.stdin:
    m = re.match(r"\s+Class descriptor\s+:\s+\x27(.*)\x27", line)
    if m: cls = m.group(1); continue
    m = re.match(r"\s+name\s+:\s+\x27(.*)\x27", line)
    if m: meth = m.group(1); continue
    m = re.match(r"\s+insns size\s+:\s+(\d+) 16-bit code units", line)
    if m and cls and cls.startswith("Lcom/ipvio/stream/"):
        rows.append((int(m.group(1)), cls[len("Lcom/ipvio/stream/"):-1].replace("/", ".") + "." + meth))
rows.sort(reverse=True)
for size, name in rows[:count]: print(f"{size:>7}  {name}")
over = [r for r in rows if limit > 0 and r[0] > limit]
if over:
    print(f"method-sizes: {len(over)} app method(s) above {limit} code units")
    sys.exit(1)
print(f"method-sizes: no app method above {limit} code units" if limit > 0 else "method-sizes: no limit checked")
' "$LIMIT" "$COUNT"
