#!/bin/sh
# C1: the three metrics on jagt at its pin, Claude Haiku through claude-cli. 6 cases, two each of the classes single, several
# and distractor (the two trial 1 questions are not held here; control cases carry no gold). One seed by `nav run`, one process
# a hodos arm at once in the background. The ceiling nav.ceiling.run is 0.6 USD, three times the estimate of 0.2 USD
# token-limit is 120000 for every arm: the page list that arm raw opens with is 41431 tokens, past the default 40000.
# (104 calls, 1.6 M input tokens, 10 minutes); each process stops at 30 minutes. Every answer is kept by its input hash in
# local/answers, so a rerun after a cut makes 0 calls for what ran.
# Usage: TREE=<clone of jagt at 204f63ca, its hodos.yml replaced by hodos.yml here> sh run.sh [raw|arms]
#   raw: the arm raw alone first. arms: flat, search, neighbours, tools. No argument: both in turn.
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
CASES=jagt-cap-button-press-file,jagt-model-without-tariff,jagt-identity-provider-login,jagt-self-deploy-once,jagt-cog-modal-new-heading,jagt-key-for-self-hosted-completions
OUT=${OUT:-$ROOT/local/out/three-metrics-jagt}
mkdir -p "$ROOT/local/answers" "$OUT"
sed "s|answers: local/answers|answers: $ROOT/local/answers|" "$HERE/hodos.yml" > "$TREE/hodos.yml"
armed() {
  arm=$1
  gtimeout 30m "$HODOS" nav run "$ROOT/stand/cases/jagt" --tree "$TREE" --cases "$CASES" --arm "$arm" --out "$OUT/$arm/" \
    > "$OUT/$arm.txt" 2> "$OUT/$arm.err" || echo "$arm exit $?" >> "$OUT/failed.txt"
}
case ${1:-all} in
  raw) armed raw ;;
  arms) for a in flat search neighbours tools; do armed "$a" & done; wait ;;
  all) armed raw; for a in flat search neighbours tools; do armed "$a" & done; wait ;;
  *) echo "usage: run.sh [raw|arms]" >&2; exit 2 ;;
esac
rm -f "$HERE/runs.tsv"
for f in "$OUT"/*.txt; do
  arm=$(basename "$f" .txt)
  awk -v a="$arm" -F' ' '/^jagt-/ { print a "\t" $0 }' "$f" | tr ' ' '\t' >> "$HERE/runs.tsv"
done
for arm in flat search neighbours tools; do
  [ -d "$OUT/$arm" ] && [ -d "$OUT/raw" ] && "$HODOS" nav score "$ROOT/stand/cases/jagt" "$OUT/$arm" --model "$TREE" --against "$OUT/raw" > "$HERE/compare-$arm.txt"
done
ls "$ROOT/local/answers" | wc -l
