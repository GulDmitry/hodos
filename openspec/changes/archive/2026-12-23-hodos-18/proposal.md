# hodos-18: hodos check runs every gate and reports for a human or as JSON

## Why

CI needs one command and one machine-readable result, and a gate must run outside the agent it gates.

## What Changes

- `hodos check` with no gate runs every gate; `hodos check <gate>` runs one, each a `GateCommand` registered by its id.
- A gate returns a `GateResult`: its findings and its notices; each notice is printed once on standard error.
- `--format json` prints one JSON document of findings (`FindingsJson`).
- `StructureGate` turns the profile's diagnostics into findings.
- hodos's own gate runs `hodos check` (`checkOwn`) in place of `hodos check links`.

## Impact

`check` spec: four requirements modified, one added; `spec-changes` spec: one requirement modified.
`CheckLinksCommand` is replaced by `GateCommand`.
