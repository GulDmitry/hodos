# 0014 — Ranking and token counting are hodos's own code in core

[← decisions](README.md) · rule: [`index`](../../openspec/specs/index/spec.md) · evidence: [`retrieval`](../research/retrieval.md)

## Status

Accepted 2026-12-24.

## Context

- The index must be byte-identical on rebuild ([0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)).
- Lucene's `SegmentInfos.write` gives every commit `StringHelper.randomId()`, so two builds of one tree differ (read 2026-12-23).
- `core` sees the JDK and JSpecify alone ([0001](0001-the-rings-are-modules.md)); a cap is checked inside `core`.
- A vendor's token count is an API call and "an estimate"; jtokkit 1.1.0 (2024-07-19) holds one vendor's encodings.
- A gate calls no network.
- These pages were read for HODOS-82's plan; no note in `docs/research/` holds them yet.

## Decision

- BM25 is hodos's own code in `core/index` (`Bm25`), Lucene's defaults k1 1.2 and b 0.75, postings stored in the one JSON index.
- A token is counted in `core` as characters divided by four, rounded up (`Tokens`); the divisor is unmeasured.
- Field weights (title 3, summary 2, code anchors 2, body 1) are unmeasured defaults.

## Rejected

- Lucene: a random id per commit breaks the byte-identical index, and a second store beside the JSON file.
- A tokenizer library: one vendor's encoding, no network-free count for the others, and a dependency `core` may not see.

## Reopen when

- A `nav` experiment shows a library ranker beating `Bm25` by more than its clustered standard error.
- A measured token count differs from characters divided by four by more than a cap's margin on the benchmark corpora.
