# hodos-85-sarif: findings are reported as SARIF

## Why

A code host shows a tool's findings on a pull request when they come as SARIF 2.1.0; hodos printed them only for a
human and as its own JSON, so a consumer had to convert them.

## What Changes

- `hodos check --format sarif`, a single gate and `hodos check meaning` included, print one SARIF 2.1.0 log: one rule
  per gate, one result per finding with its level, message, relative location and a fingerprint of gate, path and
  message; no time and no absolute path, so the same findings give the same bytes.
- `hodos advise`, `hodos review` and `hodos nav run` report no findings and refuse `--format sarif`, exiting 2.

## Impact

`check` spec: one requirement added; five first sentences of other requirements split, so the flat index stays
under its cap. New package `adapter/sarif`; `cli`: `ReportFormat`, `CheckRun`, `CheckOptions`.
