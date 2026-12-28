# hodos-87-described-tools: the server describes its tools, instructs its client and serves both eras

## Why

An agent picks a tool by its description and its parameters, and reads the server's instructions before its first
call ([mcp-surface](../../../../docs/research/mcp-surface.md)). A client of the older protocol era got an error, and an
agent writing a change had no way to judge it before handing it over.

## What Changes

- Each tool and parameter carries a description; required parameters are marked; `open`'s `id` is an array of one to
  five; `kind` and `edge` are enums of the tree's kinds.
- Discovery returns instructions generated from the tree; a cut or empty answer ends with a steering line.
- `hodos mcp --check` serves a sixth tool, `check`, over a file, a node or a folder; no tool writes a file.
- An `initialize` of the older era over standard input is served by the SDK's legacy stateless server, same tools.

## Impact

`mcp` spec: five requirements modified, their first sentences kept. `core/index`: `Verb`, `Parameter`, `Instructions`,
`Steering`, `Capped`; `adapter/mcp`: `Catalog`, `Definition`, `Surface`, `Judging`, `Tools`, `LegacyServer`,
`ToolServer`; `cli`: `McpCommand`, `McpJudging`.
