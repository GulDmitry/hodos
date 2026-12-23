# hodos-21: hodos check reachable reports every document and requirement nothing reaches

## Why

A page nothing links is a page no agent finds; the links gate proves links work, not that they lead everywhere.

## What Changes

- `ReachableGate` walks links and mentions from the roots `hodos.yml` names, `README.md` by default; a link to a folder
  reaches its `README.md`.
- A document no walk reaches is one finding; so is each requirement inside it.
- `exempt` in `hodos.yml` names a path glob, the gates it holds for (every gate when none) and its reason; an exemption
  without a reason exits 2 (`ConfigurationReader`, `Exemptions`).
- hodos's own `hodos.yml` names its roots and exempts the backlog, the archived changes and `CLAUDE.md`, each with its reason.

## Impact

`check` spec: one requirement modified. `Configuration` gains `roots` and `exempt`.
