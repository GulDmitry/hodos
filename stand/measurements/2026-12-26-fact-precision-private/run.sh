#!/bin/sh
# Private corpus, commands only: the generated facts and the architecture and layers gates of "fact precision and
# recall, client-call false positives, layers and architecture precision, organization coverage". The config is the
# one beside the organization-generate folder; the corpus is read in place from $CORPUS. The labels, samples and gold
# rows were made by hand and are not tracked. Outputs stay in $WORK.
# Usage: CORPUS=<corpus folder> WORK=<empty folder> HODOS=<hodos binary> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
CONFIG=$HERE/../2026-12-26-org-generate-private/hodos.yml
CORPUS=${CORPUS:?set CORPUS to the corpus folder}
WORK=${WORK:?set WORK to an empty folder}
HODOS=${HODOS:?set HODOS to the built binary}
mkdir -p "$WORK"
sed "s|\${CORPUS}|$CORPUS|g" "$CONFIG" > "$WORK/hodos.yml"
cd "$WORK"
"$HODOS" org generate
"$HODOS" check architecture || true
"$HODOS" check layers || true
