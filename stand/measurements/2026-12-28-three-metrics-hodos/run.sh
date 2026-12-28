#!/bin/sh
# C2: the three metrics on hodos at 07bdf78, Claude Haiku through claude-cli. Arm raw alone, the 20 cases, one seed by
# `nav run`, in the background; scored against the stored first seed of the arms flat, search, neighbours and tools of
# stand/measurements/2026-12-26-nav-arms-haiku, whose transcripts sit in M1DIR as <arm>/hodos/<case>.<arm>.json. The ceiling
# nav.ceiling.run is 0.5 USD, three times the estimate of 0.15 USD (90 calls, 1.2 M input tokens, 13 minutes); the run stops at
# 39 minutes. token-limit is 120000: the page list arm raw opens with may pass the default 40000. M1 holds no cache split,
# so the tokens of every arm are compared as input plus output, no cache weight. Every answer is kept by its input hash in
# local/answers: a rerun after a cut makes 0 calls for what ran.
# The tree's line `navigability:` and `hidden:` are dropped too: the CLI built today names those gates by the top-level key `gating`.
# Usage: TREE=<detached checkout at 07bdf78, its folder named hodos: the folder names the corpus a transcript is scored under> M1DIR=<folder of the seed 1 transcripts by arm> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
TREE=${TREE:?set TREE to the checkout}
M1DIR=${M1DIR:?set M1DIR to the folder of the stored runs}
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
OUT=${OUT:-$ROOT/local/out/three-metrics-hodos}
mkdir -p "$ROOT/local/answers" "$OUT"
{ git -C "$TREE" show HEAD:hodos.yml | grep -v -e '^model:' -e '^navigability:' -e '^hidden:' -e '^# hodos.s own model runs'; sed "s|answers: local/answers|answers: $ROOT/local/answers|" "$HERE/hodos.yml"; } > "$OUT/hodos.yml"
cp "$OUT/hodos.yml" "$TREE/hodos.yml"
gtimeout 39m "$HODOS" nav run "$TREE/stand/cases/hodos" --tree "$TREE" --arm raw --out "$OUT/raw/" > "$OUT/raw.txt" 2> "$OUT/raw.err" || echo "raw exit $?" >> "$OUT/failed.txt"
[ ! -f "$OUT/failed.txt" ] || { cat "$OUT/raw.err" >&2; exit 1; }
awk -F' ' '/^hodos-/ { print "raw\t" $0 }' "$OUT/raw.txt" | tr ' ' '\t' > "$HERE/runs.tsv"
for arm in flat search neighbours tools; do
  "$HODOS" nav score "$TREE/stand/cases/hodos" "$M1DIR/$arm" --against "$OUT/raw" > "$HERE/compare-$arm.txt"
done
ls "$ROOT/local/answers" | wc -l
