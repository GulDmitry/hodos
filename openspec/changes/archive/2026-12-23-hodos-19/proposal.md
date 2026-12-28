# hodos-19: a frozen violation is left out and a new one fails the run

## Why

A tree with four hundred old findings adopts no gate that is red on day one.

## What Changes

- `hodos check --freeze` writes every finding to `hodos-baseline.json` beside `hodos.yml`, sorted, without its line (`BaselineFile`).
- A run leaves out each finding the baseline holds, matched by gate, path and message, and reports each stored entry no
  finding matches as a `baseline` finding (`Baseline`).

## Impact

`check` spec: one requirement modified. `core` gains the port `BaselineStore` and the value `FrozenFinding`.
