# hodos-84-phase4-s10: a tick reuses a young usage reading, a red gate's read-only tree goes

## Why

`--tick` took 16 s because every call ran `codexbar`, about 10 s, and a red end gate could leave a read-only build folder
that no later run could remove.

## What Changes

- A budget check reuses a usage reading at most 90 s old (`UsageCache`); a mode that opens a budget reads anew.
- `Worktrees` removes a tree holding a read-only folder.

## Impact

`loop` spec: one requirement changed twice.
