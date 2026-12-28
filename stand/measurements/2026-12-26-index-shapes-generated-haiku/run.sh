#!/bin/sh
# Reruns the nav arms of the section "the generated lines on Claude Haiku". Stage B: 2 arms x 20 cases x 3 seeds = 120 runs.
# Resumes a cut run: a case that already holds its rows of the arms in runs.tsv is skipped.
# summaries.json is the file `hodos index --write` kept at the commit; copy it to <tree>/.hodos/summaries.json first.
# Usage: TREE=<checkout at the commit, in a folder named hodos, its hodos.yml the tree's own plus the nav block of hodos.yml here> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
RUNS=$HERE/runs.tsv
touch "$RUNS"
ARMS=${ARMS:-flat+generated,flat+shortlist-expanded}
if [ -n "$ARMS" ]; then
  sed -i.bak "s|^  arms: .*|  arms: [$ARMS]|" "$TREE/hodos.yml"
  NEED=$(( 3 * $(echo "$ARMS" | tr ',' '\n' | wc -l) ))
else
  NEED=24
fi
todo=""
for c in $(ls "$TREE/stand/cases/hodos" | sed 's/\.yml$//'); do
  n=$(awk -F'\t' -v c="$c" -v arms="${ARMS:-}" 'BEGIN{n=split(arms,a,",");for(i=1;i<=n;i++)w[a[i]]=1} $2==c && (arms=="" || ($3 in w))' "$RUNS" | wc -l)
  [ "$n" -lt "$NEED" ] && todo="$todo,$c"
done
todo=${todo#,}
[ -z "$todo" ] && { echo complete; exit 0; }
OUT=$(mktemp -d)
(cd "$TREE" && "$HODOS" nav bench stand/cases/hodos --tree . --parallel 4 --minutes 40 --out "$OUT/" --cases "$todo")
cat "$OUT/runs.log" >> "$RUNS"
