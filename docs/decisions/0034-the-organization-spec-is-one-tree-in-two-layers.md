# 0034 — The organization spec is one tree in two layers

[← decisions](README.md) · rule: [`org`](../../openspec/specs/org/spec.md#requirement-generate-writes-one-store-a-context-and-a-system) · evidence: [organization spec](../research/organization-spec.md#1-one-specification-or-two) · on [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)

## Status

Accepted 2026-12-26.

## Context

- An organization holds many repositories and an architecture model; its specification passes one flat index's cap.
- C4, arc42 and ISO/IEC/IEEE 42010 keep behaviour and infrastructure as views of one description, the mapping between
  them required content; DDD cuts behaviour by bounded context (sources checked 2026-12-25 in the evidence note).
- No source keeps business and infrastructure as two unrelated documents.
- Store arms on a private custom-format corpus, 168 runs on Claude Haiku, 2026-12-26: `two-layers` against `one-index`
  f1 +0.01 (SE 0.01), recall 1.00 both ([measurement](../measurements/organization.md#2026-12-26-the-store-arms-on-a-private-custom-format-corpus-s9)).
  One index over both layers serves as well; the store folders stay for the caps and the edges.

## Decision

- One tree, one graph: the store folder `business/<context>/` holds behaviour, `infrastructure/<system>/` holds systems
  and containers (`Store`, `StoreFolders`). Each store is a set of capabilities with its own flat index.
- The layers join by `owns`, `part-of`, `depends-on` and `realizes` edges. The `correspondence` gate checks that every
  container holding code has a mount, every mount an owner, every instance a container.
- A store past the flat index cap or the fan-out budget becomes two stores, never a second index level (0009).
- A context comes from the model's groups, else one a component, else a written `org.contexts` glob (`Ownership`).

## Rejected

- Two unrelated specifications: they lose the cross-layer edges every source demands.
- One mixed capability: it breaks OpenSpec's behaviour rule and hodos's caps.

## Reopen when

- A `nav` bench separates the store arms past 2 SE on a corpus where recall is below its ceiling.
- A `per-context` arm, not run yet, beats `one-index` past its error.
