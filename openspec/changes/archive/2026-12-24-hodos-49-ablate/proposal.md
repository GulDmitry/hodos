# hodos-49: a lint is judged by what its injected defect costs a model

## Why

A navigability lint earns a red build only if breaking its rule measurably hurts a model; the threshold must be
written before the run, or the result picks it.

## What Changes

- `hodos nav ablate` injects one of eight defect classes into each clean corpus at the rate its threshold file names,
  seeded and in memory, runs the bench on both and reports each arm's paired change with its clustered error and cost.
- A threshold file per defect class under `stand/thresholds/` names the metric, the rate and the change that gates.

## Impact

`nav` spec: one requirement modified.
