#!/bin/sh
# Reruns the arms of the section "the MCP surface's experiment 5, fewer hops, on Claude Haiku". 4 arms x 20 cases x 3 seeds.
# Resumes a cut run: a case that already holds its 12 rows in the runs file is skipped.
# Usage: TREE=<checkout at the commit, its hodos.yml replaced by hodos.yml here> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
RUNS=$HERE/runs.tsv
todo=""
for c in $(ls "$TREE/stand/cases/hodos" | sed 's/\.yml$//'); do
  n=$(awk -F'\t' -v c="$c" '$2==c' "$RUNS" | wc -l)
  [ "$n" -lt 12 ] && todo="$todo,$c"
done
todo=${todo#,}
[ -z "$todo" ] && { echo complete; exit 0; }
OUT=$(mktemp -d)
(cd "$TREE" && "$HODOS" nav bench stand/cases/hodos --tree . --parallel 4 --minutes 30 --out "$OUT/" --cases "$todo")
cat "$OUT/runs.log" >> "$RUNS"
