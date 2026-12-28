#!/bin/sh
# Reruns the nav bench of the section "the MCP surface's experiments on a local model, too small to decide".
# BASE: the commit whose hodos.yml is the base of this folder's hodos.yml overlay; empty when the section names none.
# TREE: a checkout at the tested commit. HODOS: the binary built there. CASES: a comma list, default all cases of stand/cases/hodos.
# NEED: rows a case must hold in runs.tsv to be skipped (rows per case: arms x seeds). Resumes a cut run: a case already holding NEED rows is skipped.
# Usage: BASE=<commit> TREE=<checkout> HODOS=<binary> NEED=<n> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:?set HODOS to the binary built at TREE}
NEED=${NEED:?set NEED to the rows a case needs}
BASE=${BASE:-}
RUNS=$HERE/runs.tsv
if [ -n "$BASE" ]; then
  git -C "$ROOT" show "${BASE}:hodos.yml" > "$TREE/hodos.yml"
  cat "$HERE/hodos.yml" >> "$TREE/hodos.yml"
fi
todo=""
for c in $(ls "$TREE/stand/cases/hodos" | sed 's/\.yml$//'); do
  case ",${CASES:-$c}," in *",$c,"*) ;; *) continue ;; esac
  n=$(awk -F'\t' -v c="$c" '$2==c' "$RUNS" 2>/dev/null | wc -l)
  [ "$n" -lt "$NEED" ] && todo="$todo,$c"
done
todo=${todo#,}
[ -z "$todo" ] && { echo complete; exit 0; }
OUT=$(mktemp -d)
(cd "$TREE" && "$HODOS" nav bench stand/cases/hodos --tree . --parallel 4 --out "$OUT/" --cases "$todo")
cat "$OUT/runs.log" >> "$RUNS"
