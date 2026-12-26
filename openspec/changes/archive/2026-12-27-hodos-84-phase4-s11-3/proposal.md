# hodos-84-phase4-s11-3: the commit guard reads what a commit adds, a spawned agent is guarded, both loops colour alike

## Why

`commit-guard` read only the staged diff, so `-a`, a pathspec and the message passed; `--spawn` ran an agent without
the loop's settings, so neither guard applied; `hodos-loop` read `FORCE_COLOR=0` and `CLICOLOR_FORCE` unlike `hodos`.

## What Changes

- `commit-guard` also scans every tracked change under `-a`, `--all` or a pathspec, and the `-m` or `-F` message.
- `--spawn` passes `--settings <state>/settings.json`.
- `Colour` follows `ColourPolicy`.

## Impact

`loop` spec: two requirements changed, one added.
