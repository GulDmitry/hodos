# 0009 — Retrieval is a flat index, lexical search and graph hops

[← decisions](README.md) · rule: [`nav`](../../openspec/specs/nav/spec.md) · evidence: [`retrieval`](../research/retrieval.md)

## Status

Accepted 2026-12-23. The "same four" verbs of the MCP server are superseded by
[0023](0023-the-mcp-server-speaks-http-and-both-eras.md).

## Context

- A flat one-level index beat a hierarchical router and hybrid RAG on long documents, at half the tokens (arXiv 2607.17598).
- Anthropic's skill guidance keeps references one level deep: nested files get partial reads.
- Precision is agents' weak axis (ContextBench, arXiv 2602.05892); one distractor already hurts, unevenly (Chroma, 2025-07-14, page re-read 2026-12-26; it does not say close distractors hurt most).
- A vector index goes stale and needs a model at build time.

## Decision

- One flat index at requirement grain, each line an id and an extractive summary under a token cap.
- Search is BM25 over title, summary, body and code anchors; neighbours follow typed edges.
- Four read-only verbs, each under a token cap with a continuation id: `route`, `search`, `open`, `neighbours`; the CLI and an MCP
  server (2026-07-28 revision, tools, deterministic order) serve the same four.
- The compiled index is byte-identical on rebuild.
- Every choice the evidence does not settle is a `nav` experiment, never a default argued in prose.

## Rejected

- Embeddings in v1: unmeasured gain on spec corpora, staleness, an extra model at build time; kept as an off-by-default seam.
- A hierarchical router: worse in the one controlled study.
- MCP resources as the main surface: application-driven, no search.

## Reopen when

- A `nav` arm with dense search beats lexical search by more than its clustered standard error on the benchmark corpora.
