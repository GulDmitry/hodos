# hodos-84-phase4-ready: --merge refuses a missing branch and a repeat pick, --ready keeps prose

## Why

`--merge` counted a missing branch as merged, picked commits already landed under other ids and called every pick
failure a conflict. `--ready` deleted free prose that followed a superseded `Next action:`.

## What Changes

- `loop`: `--merge` modified; `--ready` modified.

## Impact

`loop` spec: 2 requirements modified. Tests added for each.
