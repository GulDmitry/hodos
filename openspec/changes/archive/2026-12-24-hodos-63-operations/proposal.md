# hodos-63-operations: an API description is read into the graph and compared with the requirements

## Why

A specification and its API contract are written by different hands and drift without either file changing; a
single-layer linter reads one of them, never the requirement text beside the contract.

## What Changes

- The layer-adapter kind: `LayerSource` gives one layer's nodes and parse diagnostics, `LayerTree` adds them to the graph.
- An OpenAPI layer reads each description of the key `layers.openapi` into operation nodes with their spans.
- A requirement naming a method and a path in a code span specifies that operation.
- `hodos check operations` reports an operation no requirement specifies and a named operation no description holds.

## Impact

`consistency` and `graph` specs: one requirement modified in each.
