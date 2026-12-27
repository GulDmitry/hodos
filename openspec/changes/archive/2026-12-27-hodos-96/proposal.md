# hodos-96: the loop guards its own merges, runs git through one port and spends fewer tokens

## Why

`release` held red rule tests after merged streams, and the loop still asks a model for steps a program does alone:
the squash, the measurement run, the agent's report.

## What Changes

- `--merge` runs the configured suites, the rule package among them, after the last pick and names each red test.
- Every git call of the Java harness goes through `Repo.git`; no private `Git` class is left.
- `--squash` folds a task's fixups into its commit and proves the tree equal.
- `--measure` runs a task's `Measure later:` lines and writes each result to its page.
- The harness writes the spawn report from the agent's commits and its done command.

## Impact

`loop` spec: two requirements modified, three added.
