# hodos-83-stand-gates: the stand's gates are scored by a task, with no model

## Why

The planted trees of `.stand/` pin each gate in a test, but no table says per gate and class what was found and what a clean
tree still reports, and a measurement run had no task of its own.

## What Changes

- `./gradlew standScore` writes `gates.tsv`, `retrieval.tsv`, `ablations.tsv` and `precision.tsv` under `cli/build/stand/`.
- `./gradlew standCompare -Pstand=<folder>` installs hodos and runs the folder's `run.sh`.
- Both sit outside `gate` (decision 0033).

## Impact

`check` spec: one requirement added.
