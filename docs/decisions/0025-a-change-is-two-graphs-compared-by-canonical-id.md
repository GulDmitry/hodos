# 0025 — A change is two graphs compared by canonical id

[← decisions](README.md) · rule: [`change`](../../openspec/specs/change/spec.md) · evidence: [change detection](../research/change-detection.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · on [0008](0008-one-typed-graph-built-by-format-profiles.md), [0010](0010-a-model-check-advises-until-its-precision-is-measured.md), [0021](0021-hodos-keeps-pure-results-between-runs.md)

## Status

Proposed 2026-12-25; its acceptance is the owner's.

## Context

- hodos read one revision only, so it could not say what a change did to a requirement or to the code it names.
- Every layer and the code symbols read files, not git objects.

## Decision

- A revision is written once to `.hodos/revisions/<commit>/` and read by the assembly reading the working tree.
- Two revisions are matched by canonical id only; a rename counts where the format records it, never guessed.
- A fingerprint is SHA-256 over a node's text, white space collapsed; a code symbol's text comes from `Symbols`.
- Drift is advisory until `gating` names `drift`: its precision is unmeasured, and a refactoring that keeps behaviour still
  changes a declaration.
- Review stamps are opt-in, in one sorted `hodos-stamps.json`, written by `--stamp` as `--freeze` writes the baseline.
- The earlier commit is part of the run key, so a kept run never answers for another base.

## Rejected

- Reading a revision from git objects in memory: every layer and the symbols would need a second reader.
- Matching a retitled requirement by similarity: a guessed match is a choice, which the graph spec forbids.

## Reopen when

- Drift's precision is measured at or above decision 0010's floor, or a tree is too large to write out per revision.
