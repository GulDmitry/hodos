# 0005 — Static ID checks go upstream first

[← decisions](README.md) · rule: [`check`](../../openspec/specs/check/spec.md#requirement-static-identifiers-use-the-formats-own-syntax)

## Status

Accepted 2026-12-23.

## Context

- Stable requirement identifiers and test tags that name them are being settled in OpenSpec itself
  (pull request 1979 and issue 2446 of `Fission-AI/OpenSpec`).
- A second syntax invented here would split every repository that uses both tools.

## Decision

- hodos defines no identifier or tag syntax of its own.
- Checks that only need that syntax (an identifier is unique, a tag names an existing requirement) are proposed upstream first.
- hodos reads the upstream syntax once it is released and builds on it what upstream does not do: navigation and proof.
- Until then a requirement is named `<capability>#<Requirement title>`.

## Rejected

- A hodos comment or front-matter syntax now: it would have to be migrated the day upstream lands.
- Waiting for upstream before any gate: links, reachability, the index, size and symbols need no identifier.

## Reopen when

- The upstream proposal is closed unmerged, or six months pass with no release carrying it.
