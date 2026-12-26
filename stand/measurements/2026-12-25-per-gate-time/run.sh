#!/bin/sh
# Times `hodos check` over hodos and jagt: one full run and each gate, 5 runs each. The gate `meaning` is not timed (it
# asks the model; `patterns` is not timed on jagt, it ran past 900 s). Appends a row per run to runs.tsv: tree, gate, run, exit code, seconds. Resumes a cut run: a run
# whose rows are already in runs.tsv is skipped.
# Usage: HODOS=<hodos binary> JAGT=<jagt checkout, read-only> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
HODOS=${HODOS:?set HODOS to the built binary}
JAGT=${JAGT:?set JAGT to the jagt checkout}
RUNS=$HERE/runs.tsv
now() { perl -MTime::HiRes=time -e 'printf "%.3f", time'; }
timed() {
  tree=$1; gate=$2; run=$3; dir=$4
  if awk -F'\t' -v t="$tree" -v g="$gate" -v r="$run" '$1==t && $2==g && $3==r {f=1} END{exit !f}' "$RUNS"; then return; fi
  s=$(now); rc=0
  if [ "$gate" = full ]; then "$HODOS" check "$dir" --no-cache >/dev/null 2>&1 || rc=$?
  else "$HODOS" check "$gate" --no-cache "$dir" >/dev/null 2>&1 || rc=$?; fi
  e=$(now)
  printf '%s\t%s\t%s\t%s\t%s\n' "$tree" "$gate" "$run" "$rc" "$(perl -e "printf '%.3f', $e-$s")" >> "$RUNS"
}
for run in 1 2 3 4 5; do
  timed hodos full "$run" "$ROOT"
  for g in $(grep -v -e '^meaning$' "$HERE/gates.txt"); do timed hodos "$g" "$run" "$ROOT"; done
  timed jagt full "$run" "$JAGT"
  for g in $(grep -v -e '^meaning$' -e '^patterns$' "$HERE/gates.txt"); do timed jagt "$g" "$run" "$JAGT"; done
done
