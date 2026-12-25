# hodos-86-wiring: the agents gate runs inside `hodos check`, from a recorded report or the installed linter

## Why

The `agents` gate and its driver exist but no command builds them. A test must not depend on a program it did not
bring, and a cached run must not hide a changed entry file or a changed linter result.

## What Changes

- `hodos check` builds the `agents` gate: over the report `agents.report` names when set, else over the program
  `agnix` found on the PATH; the program's name is never read from the tree.
- The key `agents` holds `version` (the pin) and `report`, neither set by default.
- `hidden` and `agents` read files outside the tree's sources, so each runs on every run and is never kept.

## Impact

`check` spec: one requirement added. `cache` spec: "Whole runs are kept" modified. New: `core/config/AgentFiles`,
`adapter/config/AgentsKey`, `cli/AgentsAssembly`; `CachedGates`, `Gates`, `ConfigurationReader` changed.
