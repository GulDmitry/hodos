# hodos-87-serve-and-sources: hodos serves trees over HTTP and from git

## Why

An agent on another machine or in a container reaches a spec over HTTP, and a team serves the spec of a branch it does
not check out ([0023](../../../../docs/decisions/0023-the-mcp-server-speaks-http-and-both-eras.md)).

## What Changes

- `hodos serve` serves each named tree at `/<name>/mcp`, both protocol eras on one path, behind the origin and token guards.
- `hodos mcp --tree` and `hodos serve --tree` take a git URL at `--ref`; `hodos source refresh` moves it to the new commit.
- `./gradlew gate` serves hodos's own tree with `check` on (`mcpOwn`).

## Impact

`mcp` spec: four planned requirements gain their anchors; the gate's names what it checks. `adapter/mcp`: `ToolServer`,
`LegacyServer`, `HttpEndpoints`, `EraSwitch`; `cli`: `ServeCommand`, `SourceCommand`, `SourceRefreshCommand`,
`SourceOptions`, `Serving`, `McpCommand`, `McpJudging`; `cli/build.gradle`: `mcpOwn`.
