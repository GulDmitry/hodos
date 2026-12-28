# hodos-84: the launcher rebuilds a stale distribution

## Why

The launcher built the distribution only when it was missing, so a verb kept running a fixed bug's old code.

## What Changes

- `harness/bin/hodos-loop` rebuilds when a harness source is newer than its last build.

## Impact

`loop` spec: one requirement added, one modified.
