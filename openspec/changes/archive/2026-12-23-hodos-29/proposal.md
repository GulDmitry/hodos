# hodos-29: hodos check symbols reports a code symbol the sources lack and a governs glob matching no file

## Why

A requirement naming a renamed class sends an agent to code that is not there, and routing by path needs globs that match.

## What Changes

- The port `Symbols` in `core` says which backticked words are symbols, which a source root declares, and whether a glob
  matches a file; `JavaSymbols` in `adapter/java` answers it, JavaParser listing the declared types.
- `SymbolsGate` reports a symbol of a requirement no source root declares, and a `governs` glob matching no file.
- `hodos.yml` gains the key `code`: `sources`, `governs` per capability, and `symbols` exempt by word with a reason.

## Impact

`check` spec: one requirement modified. `Configuration` gains `code`. A new library, JavaParser, in `adapter`.
The plan's code-symbol nodes and `governs` edges are not built: no verb reads them yet, and the gate reads the
configured globs and the source roots directly.
