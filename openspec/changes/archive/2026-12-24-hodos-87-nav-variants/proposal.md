# hodos-87-nav-variants: nav measures the served tools

## Why

The six experiments of the MCP surface compare tool names, descriptions, caps, a tree argument and raw files beside the
tools ([mcp-surface](../../../../docs/research/mcp-surface.md)). Each needs an arm that serves what the server serves, a
variant of it, and a score for calls that miss.

## What Changes

- Two arms: `tools`, every verb as the server lists it, and `mixed`, the raw-file tools beside them; both start from the
  task alone.
- An arm takes one variant, written `<arm>+<variant>`: `prefixed`, `described-today`, `described-example`, `cap-1000`,
  `cap-4000`, `tree-argument`.
- A run counts its wrong-tool calls; a report gives them and the share of runs calling a verb.

## Impact

`nav` spec: three requirements modified, their first sentences kept. `core/nav`: `Arm`, `ArmSpec`, `Variant`, `Step`,
`Effort`, `Totals`, `Walking`, `Transcript`; `core/config`: `Caps`, `Navigation`; `nav`: `ArmTools`, `VerbTools`,
`Corpus`, `NavRun`, `Scorer`, `Report`, `BenchReport`, `Bench`, `Ablation`, `Injection`; `adapter/config`: `NavKeys`;
`cli`: the nav commands, `NavModels` and `Stand` name an arm by its label.
