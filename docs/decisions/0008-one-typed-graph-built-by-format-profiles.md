# 0008 — One typed graph, built by format profiles

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-kinds) · evidence: [`format-profiles`](../research/format-profiles.md), [`consistency`](../research/consistency.md)

## Status

Accepted 2026-12-23. Supersedes the adapter-per-format part of [0003](0003-openspec-first-every-format-an-adapter.md).

## Context

- A second format is known: custom spec trees with manifests, table-row requirements, `§` sections and thousands of bare id mentions.
- Every gate and every retrieval verb reads the same facts: nodes, typed edges, scopes, source spans.
- Hand-kept trace links do not exist in practice (arXiv 2206.04462): every edge must be derived from an artefact.

## Decision

- `core` holds one typed graph: closed node kinds, closed edge kinds, a canonical id per node, a source span per fact.
- A format is a **profile**: YAML data selecting files, node rules, scopes, namespaces and mention patterns (`format-profiles.md`).
- What a profile cannot express is a named Java hook, listed in the profile; OpenSpec is a built-in profile plus its hooks.
- Names resolve on a scope graph (Néron et al., ESOP 2015): more than one visible declaration is an `ambiguous-reference` finding,
  none a `dangling-reference`; hodos never picks.
- A layer beyond specs (OpenAPI, SQL, entities, i18n) is a Java adapter emitting facts into the same graph, never a judgement.
- Every user regex runs on RE2/J.

## Rejected

- A Java adapter per format: every custom format would need a release of hodos.
- A general scripting language in profiles: a profile would become a program no gate can reason about.
- An LLM-built graph (GraphRAG, RAPTOR): specs are already a linked graph; parsing is free and deterministic.

## Reopen when

- A real format needs more than three hooks, or `unmatched-structure` stays above zero after its profile is tuned.
