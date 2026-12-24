# hodos-41: a nav case is a YAML file with its class, what it owes and its gold

## Why

Navigation can only be scored against cases a human can read and correct, and a case must say what it tests.

## What Changes

- A case holds its class, `owes` or `gap`, and may name its corpus, commit and draft mark.
- A case with no gold is a control and says so; a case naming a requirement the tree lacks stops the run.

## Impact

`nav` spec: one requirement modified, one added.
