# 0022 — An external linter is a program behind a port

[← decisions](README.md) · rule: [`agent-files`](../../openspec/specs/agent-files/spec.md) · evidence: [agent files](../research/agent-files.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · on [0004](0004-model-calls-go-through-a-port.md), [0012](0012-the-configuration-is-one-file-at-the-root-of-the-tree.md)

## Status

Accepted 2026-12-25.

## Context

- The files an agent loads first, entry files, rules and skills, have load limits, imports and front matter that agnix
  already checks with hundreds of rules per tool; hodos's own code for it would trail each tool's release.
- A gate is deterministic, and a test must not depend on a program it did not bring.

## Decision

- The `agents` gate reads an `AgentLint` port in `core`; its driver in `adapter` runs agnix as a program in the tree's
  root, with no shell, and reads its JSON report. Which rules run is agnix's `.agnix.toml`, never a hodos key.
- `agents.version` pins the release: another or none is a gating finding, so a pinned tree gives the same findings on
  every machine. Without a pin, no agnix gives one notice and the other gates run.
- `agents.report` reads a recorded report in place of a run; the stand and the command tests use it.
- The program's name is fixed in `cli`, never read from the checked tree.

## Rejected

- agnix's rules mirrored in hodos: a second source of truth for each tool's limits.
- agnix's WebAssembly build embedded: a new runtime in the binary, for a program its users install anyway.

## Reopen when

- agnix's JSON changes shape without a schema, or a second linter of agent files is wanted beside it.
