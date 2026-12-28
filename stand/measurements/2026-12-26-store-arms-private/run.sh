#!/bin/sh
# Reruns the bench of the section "the store arms on a private custom-format corpus": 2 arms x 20 cases x 3 seeds.
# Resumes a cut run: a case that already holds its rows in the runs file is skipped.
# Usage: TREE=<organization tree with its hodos.yml> CASES=<case folder> RUNS=<runs file, kept private> sh run.sh
set -eu
ROOT=$(cd "$(dirname "$0")/../../.." && pwd)
TREE=${TREE:?set TREE to the organization tree}
CASES=${CASES:?set CASES to the case folder}
RUNS=${RUNS:?set RUNS to the private runs file}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
NEED=${NEED:-6}
touch "$RUNS"
todo=""
for c in $(ls "$CASES" | sed 's/\.yml$//'); do
  n=$(awk -F'\t' -v c="$c" '$2==c' "$RUNS" | wc -l)
  [ "$n" -lt "$NEED" ] && todo="$todo,$c"
done
todo=${todo#,}
[ -z "$todo" ] && { echo complete; exit 0; }
OUT=$(mktemp -d)
(cd "$TREE" && "$HODOS" nav bench "$CASES" --tree . --parallel 4 --minutes 40 --out "$OUT/" --cases "$todo") | tee -a "$RUNS.report"
cat "$OUT/runs.log" >> "$RUNS"
mkdir -p "$RUNS.transcripts" && cp -R "$OUT/transcripts/." "$RUNS.transcripts/"
