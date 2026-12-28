# hodos-86-phase4-check-split: the gates over the files an agent loads first get their own capability

## Why

The `check` spec stands at its page budget of 500 lines, so any requirement added to it is a `size` finding.
Its eight requirements of the `hidden` and `agents` gates read files an agent loads first, a concern of their own.

## What Changes

- The `hidden` and `agents` requirements move, unchanged, from `check` to the new capability `agent-files`.
- `check` keeps how a gate runs, how findings are told and frozen, and the gates over a tree's structure.

## Impact

`check` spec: eight requirements removed. `agent-files` spec: the same eight added. No code changes.
