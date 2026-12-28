#!/bin/sh
# Reruns the nav arms of the section "the nav arms rerun on Claude Haiku". Stage a: 4 arms x 20 cases x 3 seeds.
# Stage c: the flat arm over the old index. Resumes a cut run: a case that already holds its rows in the runs file is skipped.
# Usage: TREE=<checkout at the commit, its hodos.yml replaced by hodos.yml or hodos-stage-c.yml here> sh run.sh [a|c]
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
case ${1:-a} in
  a) RUNS=$HERE/runs.tsv; NEED=12 ;;
  c) RUNS=$HERE/runs-stage-c.tsv; NEED=3 ;;
  *) echo "usage: run.sh [a|c]" >&2; exit 2 ;;
esac
todo=""
for c in $(ls "$TREE/stand/cases/hodos" | sed 's/\.yml$//'); do
  n=$(awk -F'\t' -v c="$c" '$2==c' "$RUNS" | wc -l)
  [ "$n" -lt "$NEED" ] && todo="$todo,$c"
done
todo=${todo#,}
[ -z "$todo" ] && { echo complete; exit 0; }
OUT=$(mktemp -d)
(cd "$TREE" && "$HODOS" nav bench stand/cases/hodos --tree . --parallel 4 --minutes 40 --out "$OUT/" --cases "$todo")
cat "$OUT/runs.log" >> "$RUNS"
