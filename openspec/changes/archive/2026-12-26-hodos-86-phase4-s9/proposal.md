# hodos-86-phase4-s9: a linter stopped at its time limit is not a missing linter

## Why

A timed-out agnix run gave the notice `no agnix on the PATH`, which sent the reader to the PATH instead of the limit.

## What Changes

- A run stopped at its limit gives the notice `the agents gate did not finish: agnix passed its time limit` (`Program`, `AgnixLint`,
  `AgentsGate`).

## Impact

`agent-files` spec: one requirement modified.
