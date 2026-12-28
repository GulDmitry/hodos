# hodos-76: a fix carries its postmortem

## Why

A fix names its case but not why no layer caught it, so the same class of defect returns and is fixed by hand again.

## What Changes

- A commit carrying `Case` also carries `Class`, `Uncaught` (a layer from a fixed list, then why) and `Prevents` (a
  kind, then its name).
- A fix repeating the `Class` of a fix from the 14 days before it is prevented by a rule test, a linter row or a type,
  never a scenario alone.
- `checkFixTrailers` in `./gradlew gate` judges the commits since the merge base with `main` against the whole history.

## Impact

`spec-changes` spec: one requirement added, one line of another; the gate gains `checkFixTrailers`, no git hook.
