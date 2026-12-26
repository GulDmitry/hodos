#!/bin/sh
# Reruns the AppWorld pilot: 5 dev tasks x 2 arms (`code`, `app-index`) x 3 seeds on Claude Haiku, resuming a cut run:
# a task, arm and seed already in results.tsv is skipped. AppWorld and its data are third-party and never tracked.
# Usage: APPWORLD_STAND=<folder holding AppWorld's data/ and a .venv with appworld installed> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
W=${APPWORLD_STAND:?set APPWORLD_STAND to the AppWorld folder}
cp "$HERE/runner.py" "$HERE/build_cards.py" "$HERE/tasks-dev.txt" "$W/"
cd "$W"
. .venv/bin/activate
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos} python build_cards.py
python runner.py tasks-dev.txt code,app-index 3 "$HERE/results.tsv"
"${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}" app-index score "$HERE/results.tsv" --ceiling 250000
