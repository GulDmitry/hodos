# hodos-90-app-index: an application gets an app index

## Why

The spec index says how an application is built; an agent that uses or tests the application needs what a user can do
in it: task cards whose steps name its real API operations, a UI route only where no operation covers a step, each step
with its effect, checked against drift and measured on task success ([agent packs](../../../docs/research/agent-packs.md)).

## What Changes

- `hodos app-index` compiles a card per requirement that specifies an operation or a UI state, writes the task lines,
  one file per card and `app-index.json`; each step carries an effect class, an outward or irreversible one marked for
  human confirmation.
- A requirement names an operation or a UI state by a code span of its own lines or of its scenarios'.
- `hodos check app-index` reports a stored step naming a node the tree no longer holds and a card gone stale.
- `hodos mcp --app-index` and `hodos serve --app-index` add the tools `tasks` and `task` after the spec index's.
- `hodos app-index score` scores a results table of runs with the app index against runs without it.

## Impact

New `app-index` spec; `mcp` and `consistency` specs modified. `core/appindex`, `core/config/AppIndexSettings`,
`adapter/appindex`, `adapter/config`, `check/AppIndexGate`, `adapter/mcp`, `cli`: `AppIndexCommand`, `Gates`,
`McpCommand`, `ServeCommand`; `examples/app-index/shop`.
