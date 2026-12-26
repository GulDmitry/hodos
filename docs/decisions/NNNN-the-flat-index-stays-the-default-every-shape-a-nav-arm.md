# NNNN — The flat index stays the default; every shape is a nav arm

[← decisions](README.md) · rule: [`index`](../../openspec/specs/index/spec.md) · evidence: [`index-cost`](../research/index-cost.md#verdict) · keeps [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md) and [0027](0027-the-flat-index-holds-without-the-close-distractor-claim.md)

## Status

Accepted 2026-12-26, on stages 0, A and B of the index cost note.

## Context

- Every agent reads the index first, so its tokens are paid on every question.
- Seven deterministic shapes and two uses of kept generated text ran as `nav` arms against `flat` on Claude Haiku, judged
  by the note's [go rule](../research/index-cost.md#the-experiments-that-settle-it).
- None passed ([`index-cost`](../research/index-cost.md#verdict)). Stage D confirms only a shape that passed, so it did not run.

## Decision

- 0009 and 0027 hold: `hodos index` ships the flat index of extracted lines under its cap; no kept
  generated text enters it.
- Every shape and the written concern filter stay a `Variant` of a `nav` arm: no configuration key, no openspec change.

## Rejected

- `flat+shortlist` as the default: the largest bill cut, at a recall loss of 3 SE.
- `flat+shortlist-expanded` as the default: a bill cut past 2 SE, recall below the -0.05 margin, and a model in the build.
- `flat+generated`: no bill or recall gain for a model in the build.
- `flat+ids`: its bill cut lies within its error, its recall loss does not.
- Removing the losing arms: the reopen conditions below run them again.

## Reopen when

- Stage C, once two labellers have labelled concerns on hodos's tree: `flat+concern` or `flat+concern-rule` passes the go rule.
- Stage E, once an unshared local model server is available: a shape passes there. A local result makes the shape a
  configuration key, never the default.
- A shape, or a better ranking under the shortlist, passes the go rule in stage A and in stage D.
- A condition of the note's [What reopens it](../research/index-cost.md#what-reopens-it).
