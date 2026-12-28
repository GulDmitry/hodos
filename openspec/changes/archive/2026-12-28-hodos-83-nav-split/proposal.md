# hodos-83-nav-split: the stand that judges hodos's lints and advice gets its own capability

## Why

The `nav` spec stood at 596 lines, over its page budget of 500, and `advise` recommended a split.
Eleven of its requirements judge hodos's own lints and recommendations and rank without a model, a concern of their own.

## What Changes

- The ablation, defect injection, ceiling, comparison and threshold requirements move, unchanged, from `nav` to the new
  capability `stand`.
- `nav` keeps runs, cases, arms, models and benches.

## Impact

`nav` spec: eleven requirements removed. `stand` spec: the same eleven added. No code changes.
