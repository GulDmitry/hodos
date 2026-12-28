# hodos-83-stand-ablation: a lint is judged on the ranking first, with no model

## Why

An ablation with a model costs calls and minutes; the ranked change of a retrieval metric needs neither and orders the
lints and advice kinds first.

## What Changes

- `nav ablate --ranked` scores each arm's ranking on the clean and the injected tree and prints the paired change of `mrr`
  or `recall-at-10` with its clustered error and the threshold; no model is built (`RankedAblation`).
- A threshold file names `mrr` or `recall-at-10` beside `recall`, `precision` and `f1` (`ThresholdFile`); `stand/thresholds/`
  holds the eight defect classes and the twelve advice kinds, each value an estimate.

## Impact

`nav` spec: one requirement modified. Whether a ranked change predicts a model's change is unmeasured.
