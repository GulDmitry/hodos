# hodos-87-specs-from-code: the MCP server's specs say what its code and tests already do

## Why

The `mcp` spec left out behaviours the server's code builds and its tests pin: how instructions that do not fit end,
what `check` answers over a clean or an unknown scope, which name a served tree may take, how a location becomes a git
source, and the scenarios of the 403, 405 and loopback guards.

## What Changes

- Instructions that do not fit count the capabilities left out and name `route`.
- `check` answers `No finding.` over a clean scope and refuses a scope that is no file, folder or node id.
- `hodos serve` refuses a tree name outside letters, digits, `.`, `_` and `-`.
- A location holding `://` is a git URL, any other a folder.
- The origin, method and loopback guards gain their scenarios.

## Impact

`mcp` spec: five requirements modified, their first sentences kept. Tests: `McpCommandTest` and `ServeCommandTest`
gain the three cases no test pinned. No code changes.
