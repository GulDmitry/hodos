# 0015 — The MCP server is the protocol's Java SDK in adapter

[← decisions](README.md) · rule: [`index`](../../openspec/specs/index/spec.md) · evidence: [`sources`](../sources.md)

## Status

Accepted 2026-12-24. The standard-input-only and modern-only parts are superseded by
[0023](0023-the-mcp-server-speaks-http-and-both-eras.md).

## Context

- `hodos mcp` serves the four verbs as tools of the MCP revision 2026-07-28, stateless
  ([0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)).
- `io.modelcontextprotocol.sdk:mcp` 2.2.0 adds that revision; 2.2.1 is of 2026-12-10 (read 2026-12-23).
- Its sources (read 2026-12-24): the modern server answers `server/discover`; `tools/list` lists the tools.
- The SDK brings Reactor and Reactive Streams, the latter under MIT-0; its modern API "may change in minor releases until 3.0".
- These pages were read for HODOS-82's plan; no note in `docs/research/` holds them yet.

## Decision

- The server is the SDK's modern `McpServer`, wrapped by `adapter/mcp/ToolServer`; no SDK type leaves `adapter`.
- `ToolServer` reads standard input line by line with the SDK's framing and hands each request on in order, because the
  SDK's own stdio transport cancels requests in flight at end of input.
- The tools are `core/index/Verb` and answer through `core/index/Verbs`, the code the commands call.

## Rejected

- Own JSON-RPC over Jackson: the protocol's lifecycle and errors written twice; kept as the fallback.
- The SDK's stdio transport as is: nondeterministic at end of input, so a test could not read every answer.

## Reopen when

- The SDK's 3.0 changes the modern server's API, or its stdio transport answers every request before end of input.
