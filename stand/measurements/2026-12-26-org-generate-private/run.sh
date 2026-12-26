#!/bin/sh
# Private corpus, configuration shape and commands only: the organization generate, check, advise and index of
# "hodos org generate, the gates and advise over a private custom-format corpus". The corpus is read in place from
# $CORPUS and never copied here; every output lives in $WORK, and the architecture-model export (model.json) is copied
# into $WORK by hand, as it is not tracked. Times on a shared machine are single runs and are not reproducible.
# Usage: CORPUS=<corpus folder> WORK=<empty folder> HODOS=<hodos binary> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
CORPUS=${CORPUS:?set CORPUS to the corpus folder}
WORK=${WORK:?set WORK to an empty folder}
HODOS=${HODOS:?set HODOS to the built binary}
mkdir -p "$WORK"
sed "s|\${CORPUS}|$CORPUS|g" "$HERE/hodos.yml" > "$WORK/hodos.yml"
cd "$WORK"
time "$HODOS" org generate
"$HODOS" check || true
"$HODOS" advise || true
"$HODOS" index
