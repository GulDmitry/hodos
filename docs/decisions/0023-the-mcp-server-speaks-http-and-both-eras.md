# 0023 — The MCP server speaks HTTP and both eras

[← decisions](README.md) · evidence: [`mcp-surface`](../research/mcp-surface.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-kinds) · supersedes part of [0015](0015-the-mcp-server-is-the-protocol-s-java-sdk-in-adapter.md) and [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)

## Status

Accepted 2026-12-24. Supersedes the standard-input-only and modern-only parts of
[0015](0015-the-mcp-server-is-the-protocol-s-java-sdk-in-adapter.md), and the "same four" verbs of
[0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md).

## Context

- One tree shared by many sessions needs a network transport; the protocol's is Streamable HTTP
  ([mcp-surface](../research/mcp-surface.md#a-spec-source-anywhere)).
- The SDK 2.2.1 ships both eras as servlets: `HttpServletMcpTransport` and `HttpServletStatelessServerTransport`
  (sources, read 2026-12-24); a legacy client meeting a modern-only server fails.
- Authorization is OPTIONAL; a protected server is an OAuth 2.1 resource server (authorization page, read 2026-12-24).
- Jetty 12.1.16 runs servlet 6.1 embedded, on Java 17 and later, under EPL-2.0 or Apache-2.0.

## Decision

- HTTP is the SDK's servlets in embedded Jetty, `adapter/mcp/HttpEndpoints`: one path `/<tree>/mcp` per tree, bound to
  the host given; no HTTP code of our own.
- Guards are servlet filters before every tree: an `Origin` naming another host gets 403; with a token set, a request
  without `Authorization: Bearer <token>` gets 401 and `WWW-Authenticate: Bearer`.
- A static token, no OAuth: no RFC 9728 metadata is served; OAuth is a gateway's in front.
- `EraSwitch` sends a request naming `MCP-Protocol-Version: 2026-07-28` to the modern servlet, any other to the legacy one.
- The verbs the server serves are the CLI's, however many; the index spec lists them.
- A git source is a JGit checkout per commit under a cache, the served one named by a pointer file moved atomically.

## Rejected

- The JDK's `com.sun.net.httpserver`: no servlet API, so the SDK's transports would be written again.
- Our own OAuth resource server: no user runs an authorization server for hodos; a gateway does it once for all.
- Two paths per tree, one per era: a client configured once cannot know its era's path.

## Reopen when

- The SDK ships an HTTP transport without servlets, or a user needs OAuth without a gateway.
