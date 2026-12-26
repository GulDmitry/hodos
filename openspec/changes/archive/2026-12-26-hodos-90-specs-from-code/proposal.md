# hodos-90-specs-from-code: an application gets an app index, its spec read off the code

## Why

The spec index says how an application is built; an agent that uses or tests the application needs what a user can do
in it: task cards whose steps name its real API operations, a UI route only where no operation covers a step, each step
with its effect, checked against drift and measured on task success ([agent packs](../../../../docs/research/agent-packs.md)).
The code and tests of the task pin more than its first draft of these requirements stated.

## What Changes

- `hodos app-index` compiles a card per requirement that specifies an operation or a UI state, writes the task lines,
  one file per card and `app-index.json`; each step carries an effect class, an outward or irreversible one marked for
  human confirmation.
- A requirement names an operation or a UI state by a code span of its own lines or of its scenarios'.
- `hodos check app-index` reports a stored step naming a node the tree no longer holds, a card gone stale, gone or added.
- `hodos mcp --app-index` and `hodos serve --app-index` add the tools `tasks` and `task` after the spec index's, and
  refuse an unknown card or a stale continuation.
- `hodos app-index score` scores a strictly read results table of runs with the app index against runs without it.
- Read off the code: `--out`, a rebuild dropping old card files, the 100-token task line, the `Expected:` line, the
  unresolved operation, the screen of another scenario, the irreversible glob, the per-task score line.

## Impact

New `app-index` spec; `mcp` and `consistency` specs modified. `core/appindex`, `core/config/AppIndexSettings`,
`adapter/appindex`, `adapter/config`, `adapter/nav/AppIndexResults`, `nav/AppIndexScore`, `check/AppIndexGate`,
`adapter/mcp`, `cli`: `AppIndexCommand`, `AppIndexScoreCommand`, `AppIndexTasks`, `Gates`, `McpCommand`,
`ServeCommand`. Tests added: `AppIndexTasksTest`, an `--out` case in `AppIndexCommandTest`, a blank `app-index.path` row
in `ConfigurationReaderTest`. No code changes.
