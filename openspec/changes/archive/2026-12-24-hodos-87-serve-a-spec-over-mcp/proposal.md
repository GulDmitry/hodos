# hodos-87-serve-a-spec-over-mcp: a spec is served over MCP

## Why

An agent working on code reaches the spec it implements through one server, with the fewest tokens and hops
([mcp-surface](../../../../docs/research/mcp-surface.md)). The flat index was on no tool, `open` took one id per hop and
`route` named capabilities an agent then had to search again.

## What Changes

- A fifth verb, `index`: the flat index cut at `caps.index-tokens`, 2000 by default, with a continuation.
- `open` takes one to five ids and answers them in the order asked; six are refused naming the limit.
- `route` ends each line with the capability's best requirement ids, at most `caps.route-requirements`, 3 by default.
- A new capability, `mcp`, holds the server: the five verbs as tools, moved from `index`, and the planned surface:
  described tools, instructions, an opt-in `check` tool, both protocol eras, HTTP with its guards, git sources,
  `hodos serve` and the gate's own served tree.

## Impact

`index` spec: two requirements added, one renamed and modified, one moved to `mcp`; the first sentences of thirteen
other requirements split, so the flat index stays under its cap. `core/index`: `Verb`, `Verbs`, `Routes`,
`Continuation`; `core/config`: `Caps`, `TokenCaps`; `adapter/config`: `CapsKey`; `cli`: `OpenCommand`, `Hodos`.
