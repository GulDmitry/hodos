# hodos-40: hodos mcp serves route, search, open and neighbours as read-only tools

## Why

An agent reaches a specification through its tools, and a second implementation of the verbs would drift from the first.

## What Changes

- `Verbs` answers the four verbs once; the commands and the tools both call it.
- `hodos mcp`: a stateless server of revision 2026-07-28 over standard input and output, the protocol's Java SDK dispatching.
- The discovery scenario is corrected: `server/discover` answers versions and capabilities, `tools/list` the tools.

## Impact

`index` spec: two requirements modified; `adapter` gains `mcp` and the SDK; `cli` gains `mcp`.
