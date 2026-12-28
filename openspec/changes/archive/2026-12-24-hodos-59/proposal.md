# hodos-59: ten thousand mentions resolve within a recorded budget

## Why

A real custom-format tree holds mentions in the ten thousands, and a gate that takes minutes is not run. Each lookup
walked every declaration ([measured](../../../../docs/measurements.md)).

## What Changes

- A lookup is one hash access by namespace and name, then the scope chain.
- A generated fixture of ten thousand mentions is read in a test; the task `mentionBudget` records its wall time against a
  budget, outside `gate`.

## Impact

`profile` spec: one requirement modified.
