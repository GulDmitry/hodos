# 0012 — The configuration is one file at the root of the tree

[← decisions](README.md) · rule: [`profile`](../../openspec/specs/profile/spec.md#requirement-the-configuration-is-one-file-at-the-root-of-the-tree) · on [0008](0008-one-typed-graph-built-by-format-profiles.md)

## Status

Accepted 2026-12-23.

## Context

- The profile, the reachability roots, the budgets and the model are values a user sets; a flag per value does not survive
  ten gates, and a Gradle plugin must find the same values a command line finds.
- 0008 says the format is chosen, never guessed; something must name it.

## Decision

- `hodos.yml` at the root of the tree a run reads is its one configuration; no parent is searched and no flag names another file.
- A missing or empty file means every default; the profile defaults to `openspec`.
- Keys are strict: an unknown key, a repeated key, a key without a value and a value of the wrong shape exit 2 naming
  the key and the file.
- A key lands with the unit that reads it, its default in that unit's requirement; this record ships `profile` alone.
- YAML is read by Jackson 3 in `adapter` into a record of `core`; `core` names no format and no default.

## Rejected

- `.hodos/config.yml`: `.hodos/` is the folder of the generated index, not of a hand-written file.
- A section of `openspec/config.yaml`: that file is OpenSpec's, and hodos reads formats other than OpenSpec.
- TOML: the profiles hodos reads are YAML, and one tree should not ask for two notations.
- A search upward through parent directories: which file applies would depend on where the tree is checked out.

## Reopen when

- A user needs two configurations for one tree, or a second tool claims the name `hodos.yml`.
