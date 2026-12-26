# hodos-91-phase4-s7: PHP and TypeScript names resolve, an unparsed code file is a notice

## Why

The `symbols` gate resolved a spec's mention of a PHP or TypeScript class only through `DeclaredSymbols`, with no scenario
pinning it, and a code file that does not parse was skipped without a word, so its classes looked undeclared.

## What Changes

- A requirement names PHP and TypeScript class resolution, a scenario for each outcome (`DeclaredSymbols`).
- A code file that does not parse gives one `unparsed-source` notice from `symbols`, the exit code unchanged (`SymbolsGate`).

## Impact

`check` spec: two requirements added.
