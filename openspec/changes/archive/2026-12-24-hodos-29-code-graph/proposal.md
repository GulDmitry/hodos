# hodos-29-code-graph: code symbols and governs globs are nodes and edges of the graph

## Why

The plan put code-symbol nodes and `governs` edges in the graph; the gate read the configuration beside it instead, so no
verb could follow a requirement to its code or a capability to its globs, and a `governs` key naming no capability passed.

## What Changes

- `CodeFacts` adds to the graph a `mentions` edge from a requirement to each symbol of its own text, resolved when a source
  root declares it, a code-symbol node at each declaration, and a `governs` edge per glob, resolved when a file matches.
- `CodeTree` gives a run's tree these facts; `Symbols.declaration` names the span of the declaring type.
- `SymbolsGate` reports the unresolved `mentions` and `governs` edges of the graph.
- A `governs` key naming no capability exits 2 naming the key and the capabilities.

## Impact

`check` spec: three requirements modified, the size budget leaving code symbols out; `graph` spec: the layer adapter
requirement names the code layer.
The index keeps the profile's graph alone until a verb reads the code facts.
