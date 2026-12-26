# hodos-92-specs-from-code: what the command line owes its user, read off its code

## Why

HODOS-92 made `hodos` easy to use: grouped help, errors that name their fix, colour, a progress line, shell completion
and a README row and usage section per command, each pinned by a test, and no requirement states any of it.
`hodos-loop`'s share is already in the `loop` spec.

## What Changes

- New capability `cli`: the root help and its groups, its footer and the bare `hodos`, usage errors, colour, the progress
  line, shell completion, and the pages every command owes.
- `hodos.yml`: `code.governs` gives `cli` the classes it names, so the `symbols` gate checks its globs.

## Impact

`cli` spec: new, 7 requirements; `openspec/specs/README.md` and `ARCHITECTURE.md` link it. No code changes.
