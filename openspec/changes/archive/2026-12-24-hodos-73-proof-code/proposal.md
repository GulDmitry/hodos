# hodos-73-proof-code: hodos proof is built

## Why

The `proof` capability was specified with three planned requirements; its code now enforces them, so each names its
code anchor.

## What Changes

- `hodos proof` writes a mutant per anchored scenario through the model port, runs `proof.command` on a temporary copy
  of the tree through the port `TestRun`, and prints a verdict per scenario; `hodos proof accept` stores a mutant.
- A mutant is a unified diff in git's format, read and applied by JGit; a test is named `Class#method` as its JUnit
  XML report names it.

## Impact

`proof` spec: three requirements modified, each naming its code anchor.
