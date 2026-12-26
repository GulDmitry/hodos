# hodos-84-specs-from-code: what hodos's work loop does, read off its code

## Why

HODOS-84 built hodos's own work loop under `harness/`: its launcher, its hooks, its modes and its verbs, each pinned by a
test on fakes, and no requirement states any of it. A spec an agent works from says what the code does.

## What Changes

- New capability `loop`: the command line and its help, the launcher and its restarts, the two hooks, a mode's start,
  sessions, refusal and end, the budget, the launch room, the session's transcript and hand-off, closing Done tasks, the
  gates, the running work, the agents, `--merge`, `--brief` and `--ready`.
- `hodos.yml`: `harness/` sources join `code.sources`, and `code.governs` gives `loop` the glob `harness/**`, so the
  `symbols` gate resolves the spec's anchors.

## Impact

`loop` spec: new, 35 requirements; `openspec/specs/README.md` and `ARCHITECTURE.md` link it. No code changes.
