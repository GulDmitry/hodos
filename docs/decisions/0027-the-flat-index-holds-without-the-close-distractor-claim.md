# 0027 — The flat index holds without the close-distractor claim

[← decisions](README.md) · rule: [`index`](../../openspec/specs/index/spec.md) · evidence: [`retrieval`](../research/retrieval.md) · reopens [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md), which holds

## Status

Accepted 2026-12-25, by the refresh's gate 13.

## Context

- 0009 cites Chroma's context-rot report (2025-07-14) for "close distractors hurt most". The page does not state it: it
  finds that reliability falls with length, that one distractor already hurts, unevenly, and that a needle less similar
  to its question hurts more (the page, read 2026-12-25; [`retrieval`](../research/retrieval.md#evidence)).
- That line was the last of three reasons for "precision is agents' weak axis".
- The other evidence of 0009 stands as read. A flat index beat a hierarchical router at half the tokens
  (arXiv 2607.17598). References stay one level deep (Anthropic's skill guidance). Line precision is 0.20 to 0.32
  (ContextBench, arXiv 2602.05892). A vector index goes stale and needs a model at build time.

## Decision

- 0009 holds: one flat index at requirement grain, BM25 search, typed-edge neighbours, a byte-identical rebuild, every
  open choice a `nav` experiment.
- Its Context line on close distractors is read as unsupported; Chroma is cited only for what its page states.

## Rejected

- Superseding 0009 whole: its decision does not change, and every record and spec citing it would then cite a
  superseded record.
- Dropping Chroma: its length and single-distractor findings still support small, precise answers.

## Reopen when

- A `nav` arm with dense search beats lexical search by more than its clustered standard error, as 0009 names.
- A primary source measures distractor similarity against agent precision on spec corpora.
