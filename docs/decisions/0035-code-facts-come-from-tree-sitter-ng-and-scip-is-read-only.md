# 0035 — Code facts come from tree-sitter-ng; SCIP is read, never run

[← decisions](README.md) · rule: [`org`](../../openspec/specs/org/spec.md#requirement-code-facts-come-from-tree-sitter-queries-kept-as-data) · evidence: [organization spec](../research/organization-spec.md#3-code-map-tools) · on [0022](0022-an-external-linter-is-a-program-behind-a-port.md)

## Status

Accepted 2026-12-26.

## Context

- A gate over many repositories cannot boot an application or run its build; it reads what a repository commits.
- No permissive tool emits routes, entities, value sets and states for Java, PHP and TypeScript together
  (code-map survey, checked 2026-12-25).
- `jtreesitter` (FFM) ships no natives; `tree-sitter-ng` (JNI, MIT) bundles them for five platforms in each grammar jar
  (Maven Central, checked 2026-12-25).
- Two reads of one fixture give byte-equal captures on macOS aarch64 and on Linux x86-64 under emulation
  ([measurement](../measurements/runtime.md#2026-12-25-tree-sitter-binding-on-linux-x86-64-under-emulation), 2026-12-25).
- The native binary loads the four jars; `check` and `org generate` over `examples/org` equal the JVM's output
  ([measurement](../measurements/runtime.md#2026-12-25-native-binary-with-the-four-tree-sitter-jars), 2026-12-25).

## Decision

- Contracts first: the architecture model's export, OpenAPI, AsyncAPI, GraphQL SDL, SQL and process models, each by its
  own parser as a layer.
- Source next: `tree-sitter-ng` with the Java, PHP and TypeScript grammars, in `adapter/treesitter`. A query is a `.scm`
  file under `adapter/src/main/resources/queries/<stack>/`; the joins over its captures are Java.
- SCIP is an optional input: `ScipIndex` reads an `index.scip` a pipeline wrote, by protobuf field number, no generated
  classes; hodos runs no indexer. An index written for another commit than the checkout is refused, naming both.

## Rejected

- GitNexus: PolyForm Noncommercial 1.0.0. CodeQL: its terms exclude private code. Codebase-Memory MCP: an undocumented
  schema and no determinism claim; watched in [sources](../sources.md).
- `jtreesitter`: hodos would build and ship the natives itself.
- Running scip-java: it runs the project's build, which no gate may do.

## Reopen when

- Captures differ between runs or platforms: the extractor becomes a program behind a port, as 0022.
- `tree-sitter-ng` stops tracking the grammars hodos needs, or `jtreesitter` ships natives.
