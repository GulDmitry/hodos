# hodos-83-stand-labels: a gate's precision is counted from a label file

## Why

The `hidden` comment lint has no measured precision: a finding holds no verdict, and planted trees cover one cue class.

## What Changes

- `hodos check --labels <file>` prints the precision of the `hidden` findings against a tab-separated label file.
- Three planted trees under `.stand/hidden/` cover the cue classes conceal, exfiltrate and run.

## Impact

`check` spec: one requirement added.
