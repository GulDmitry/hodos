# hodos-83-stand-comparison: a comparison reports three metrics

## Why

A hodos arm and the plain baseline were compared by eye over two reports. The go rule of `nav` had no code: precision,
tokens and the weaker model were read by hand, and no run stored a transcript to compare later.

## What Changes

- `hodos nav score --against <runs>` pairs the arm's runs with the baseline's by case and prints three metrics (`Comparison`).
- `--stronger <runs>` gives the stronger-model baseline of the third; without it the row reads `unmeasured`.
- `hodos nav run --out <folder>` stores each run's transcript, as the bench does.

## Impact

`nav` spec: one requirement added.
