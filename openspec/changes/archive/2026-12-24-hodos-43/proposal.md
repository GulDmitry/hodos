# hodos-43: a nav run is scored on recall, precision, tokens, hops and abstention

## Why

A run is only useful as numbers that compare two specifications, two arms or two models.

## What Changes

- A scorer over a finished run and its case; a report with one row per case and the totals, for a human and as JSON.
- `hodos nav run <cases>` with `--cases`, `--arm` and `--format json`.

## Impact

`nav` spec: one requirement modified.
