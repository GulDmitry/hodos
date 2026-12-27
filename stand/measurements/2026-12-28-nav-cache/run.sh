#!/bin/sh
# Runs the smallest hodos nav case twice in a row, within the CLI's five-minute cache, and prints each run's usage.
# `nav bench` needs 3 seeds or more, so the pair is `nav run`, one seed by construction.
# Usage: TREE=<checkout at the commit, hodos.yml here appended to its own> sh run.sh
set -eu
TREE=${TREE:?set TREE to the checkout}
HODOS=${HODOS:?set HODOS to the built binary}
cd "$TREE"
for n in 1 2; do
  "$HODOS" nav run stand/cases/hodos --cases hodos-control-graph-diagram --tree . --format json | sed -n '/"usage"/,$p'
done
