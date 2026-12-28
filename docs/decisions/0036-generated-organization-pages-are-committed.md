# 0036 — Generated organization pages are committed

[← decisions](README.md) · rule: [`org`](../../openspec/specs/org/spec.md#requirement-a-committed-generated-page-equals-its-render) · evidence: [organization spec](../research/organization-spec.md#5-one-source-of-truth), [what a gate reads](../research/what-a-gate-reads.md#generated-files)

## Status

Accepted 2026-12-26.

## Context

- A fact page is rendered from code; a review must see when a fact changes.
- A file marked `linguist-generated` is hidden in a diff and left out by hodos's tree (Linguist overrides, confirmed
  2026-12-25 in the evidence note).
- `examples/org/organization` is committed; `:cli:orgExampleBuild` fails on a difference from its render.

## Decision

- `hodos org generate` writes the pages into the tree, under `org.out`, and they are committed.
- A page carries the generator's header with its sources' fingerprint and is not marked `linguist-generated`, so every
  gate reads it.
- The `generated` gate renders the tree again (`GeneratedGate`): a page whose sources changed is stale; one whose
  sources match but text does not was edited by hand. A page without the header is a person's and is never compared.
- Written intent sits in its own files beside the generated ones and is never overwritten.

## Rejected

- Pages built on demand: a fact change would reach no review, and a gate would check a tree no one reads.
- Marking the pages generated: every gate would skip them.

## Reopen when

- A committed organization tree is measured to cost a review more than it shows, by diff size against facts changed.
