# 0033 — The stand is scored and compared by tasks outside the gate

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build) · relates to [0010](0010-a-model-check-advises-until-its-precision-is-measured.md)

## Status

Accepted 2026-12-28.

## Context

- The gate is deterministic and builds no model (`GateReachTest`); a measurement may call one.
- A score of the planted trees, the ranked retrieval and the ablations needs no model, yet a comparison of arms may.

## Decision

- `standScore` scores with no model and writes four tsv files under `cli/build/stand/`: gates, retrieval, ablations, precision.
  Its code is `StandScore` in the `cli` main source set, as the rule tests allow no program in a test source set;
  no command reaches it, so the native image leaves it out.
- `standCompare -Pstand=<folder>` installs hodos and runs the folder's `run.sh`; the script owns its model calls and its limits.
- Both are group `measurement`, outside `gate`; `GateReachTest` pins that the gate reaches neither.

## Rejected

- A shipped `hodos stand` verb: the planted trees are test resources, so a user's tree has no use for it.
- A task inside `gate`: a measurement run may call a model, and the gate never does.

## Reopen when

- A second project asks for the gate score over its own planted trees: then the scorer moves out of the test source set.
