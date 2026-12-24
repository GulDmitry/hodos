# hodos-83-review: one command prints each finding with the advice that clears it

## Why

`hodos check` and `hodos advise` answer one question in two runs: a reader pairs a finding with its recommendation by hand.

## What Changes

- `hodos review` runs every gate and advise over a tree, as `check` and `advise` run them, and analyses nothing of its own.
- Each finding `check` reports is printed with the recommendations whose `clears` name it beside it; the other
  recommendations follow, as `advise` prints them. `--format json` prints the same as one JSON document.
- It exits as `check` does.

## Impact

`advise` spec: one requirement modified to name the command and its code anchors.
