#!/bin/sh
# Reruns the organization task-success pilot: 5 tasks x 2 arms (`code`, `stores`) x 3 seeds on Claude Haiku over
# examples/org, resuming a cut run: a task, arm and seed already in results.tsv is skipped.
# Usage: sh run.sh   (needs ./gradlew :cli:installDist and the claude CLI)
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
python3 "$HERE/runner_org.py" code,stores 3 "$HERE/results.tsv"
"${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}" app-index score "$HERE/results.tsv" --ceiling 60000
