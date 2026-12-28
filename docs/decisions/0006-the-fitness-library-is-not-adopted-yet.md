# 0006 — The fitness library is not adopted yet

[← decisions](README.md) · rule: [`AGENTS.md`](../../AGENTS.md#code)

## Status

Accepted 2026-12-23.

## Context

- The rules about hodos's own code (rings, static state, collaborators, check scope) are fitness functions.
- A fitness-function library that reads such rules from one YAML file exists inside another project and is not yet published.
- A dependency on an unpublished library would be a path into another repository.

## Decision

- hodos writes its rule tests directly on ArchUnit and JUnit, in `rules/src/test/java/dev/hodos/rules/`.
- Each rule is one small test named in `AGENTS.md`; its limit is a literal in that test, its one home.
- No cross-repository path and no copied source.

## Rejected

- Copying the library's source: two homes for one engine.
- A composite build over a sibling checkout: the build would then depend on a developer's disk layout.

## Reopen when

- The library is published to a public repository: then the rule tests move to its rows, if that is fewer lines.
