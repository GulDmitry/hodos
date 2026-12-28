# 0018 — A layer adds its facts after the specs are resolved

[← decisions](README.md) · rule: [`graph`](../../openspec/specs/graph/spec.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · on [0008](0008-one-typed-graph-built-by-format-profiles.md)

## Status

Accepted 2026-12-24.

## Context

- A gate comparing the specs with an API, schema or copy layer needs that layer's facts in the one graph of 0008.
- A profile's mention rule scans text outside code and resolves while the specs are read, before any layer exists:
  a requirement naming `GET /orders` that way would be a `dangling-reference` and a second finding beside the gate's.
- swagger-parser reads OpenAPI 3.0 and 3.1; no line of an operation was found in its model (unverified in its docs).

## Decision

- The port `core/port/LayerSource` gives one layer's nodes and `parse-error` diagnostics; `core/layer/LayerTree`
  wraps a tree, as `CodeTree` does, and adds them to its graph.
- `LayerTree` links a requirement to a layer node by a code span of its own lines that the layer's notation names, as a
  `specifies` edge, resolved when an artefact holds the node; the profile's resolver never sees a layer.
- A `parse-error` stops the run with exit 2 naming the file: a gate over a half-read contract would report noise.
- OpenAPI is read by `swagger-parser-v3` with references left unresolved, so no run fetches a URL; an operation's span
  comes from a second pass over the file's keys with Jackson 3 YAML.
- A path item that is a `$ref` to `#/components/pathItems/` of its own file gives that item's operations, looked up in
  the parsed model. A `$ref` to another file or a URL gives none: a requirement naming one is held by no contract.

## Rejected

- A mention rule of the built-in profile for a backticked method and path: it scans outside code and resolves too early.
- The whole `swagger-parser`: it adds Swagger 2.0 conversion and that format's older libraries; 2.0 is not read.
- Own OpenAPI reading over Jackson: a reimplementation of the layer's parser, against the `graph` spec.

## Reopen when

- A layer's notation cannot be told from one code span, or a team asks for Swagger 2.0 descriptions.
- A description splits its path items across files by `$ref`: then files inside the tree are read, URLs still never.
