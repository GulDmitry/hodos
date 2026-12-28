#!/bin/sh
# Runs the EARS pattern lint over the stand corpora: hodos at the tree under test, each other corpus at its commit in
# stand/corpora.yml, read from a clone under $CORPORA. Each run is capped at 900 s; a run that times out appends exit 124.
# Usage: HODOS=<hodos binary built at the tree under test> CORPORA=<folder of clones> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
HODOS=${HODOS:?set HODOS to the built binary}
CORPORA=${CORPORA:?set CORPORA to the folder of corpus clones}
TO=$(command -v gtimeout || command -v timeout)
WORK=$(mktemp -d)
run() {
  name=$1; tree=$2
  s=$(date +%s); rc=0
  "$TO" 900 "$HODOS" check patterns --no-cache --format=json "$tree" > "$WORK/out-$name.json" || rc=$?
  e=$(date +%s)
  printf '%s\t%s\t%s\n' "$name" "$rc" "$((e - s))" >> "$HERE/runs.tsv"
}
run hodos "$ROOT"
for name in jagt OpenSpec nita-webapp undatum; do
  commit=$(sed -n "s/^$name: {commit: \([0-9a-f]*\)}.*/\1/p" "$ROOT/stand/corpora.yml")
  dir=$WORK/$name; mkdir -p "$dir"
  git -C "$CORPORA/$name" archive "$commit" | tar -x -C "$dir"
  run "$name" "$dir"
done
