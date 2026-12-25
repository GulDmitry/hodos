# hodos-87-hop-variants: nav measures the hop savers and the hints

## Why

Experiments 4 and 5 of the MCP surface ([mcp-surface](../../../../docs/research/mcp-surface.md)) ask whether instructions or
an entry-file line get the tools called, and whether route ids, several ids in one `open`, or the `index` tool save hops.
Each needs a variant of the `tools` arm.

## What Changes

- Variant `plain` serves no hop saver: route without ids, `open` with one id, no `index` tool.
- Variants `route-ids`, `open-many` and `with-index` each serve one hop saver alone over `plain`.
- Variants `instructed` and `entry-line` give the server's instructions or the generated entry-file line before the task.

## Impact

`nav` spec: one requirement modified, its first sentence kept. `core/nav`: `Variant`, `ArmSpec`; `core/config`: `Caps`;
`core/index`: `Instructions`; `nav`: `ArmTools`, `VerbTools`.
