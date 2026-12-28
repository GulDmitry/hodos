#!/bin/sh
# The stand over a private custom-format corpus: arms raw and flat on the cases of CASES, one seed, Claude Haiku through
# claude-cli (corpus.private admits no hosted driver). The two arms run at once; each stops at 30 minutes. Every answer is
# kept by its input hash in local/answers; every transcript, row and score stays under OUT, git-ignored and private.
# hodos.yml here is the shape of the keys TREE/hodos.yml carries beside its own profile and roots; its answers path is made absolute.
# Usage: TREE=<private tree with its hodos.yml> CASES=<private case folder> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the private tree}
CASES=${CASES:?set CASES to the private case folder}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
OUT=${OUT:-$ROOT/local/out/stand-private}
mkdir -p "$ROOT/local/answers" "$OUT"
for arm in raw flat; do
  gtimeout 30m "$HODOS" nav run "$CASES" --tree "$TREE" --arm "$arm" --out "$OUT/$arm/" \
    > "$OUT/$arm.txt" 2> "$OUT/$arm.err" || echo "$arm exit $?" >> "$OUT/failed.txt" &
done
wait
[ -d "$OUT/flat" ] && [ -d "$OUT/raw" ] && "$HODOS" nav score "$CASES" "$OUT/flat" --model "$TREE" --against "$OUT/raw" > "$OUT/compare-flat.txt"
cat "$OUT/failed.txt" 2>/dev/null || true
