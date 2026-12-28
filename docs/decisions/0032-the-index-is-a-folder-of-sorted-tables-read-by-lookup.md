# 0032 — The index is a folder of sorted tables read by lookup

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · evidence: [any size](../research/any-size.md) · supersedes the one JSON file of [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md) and "postings stored in the one JSON index" of [0014](0014-ranking-and-token-counting-are-hodos-own-code-in-core.md)

## Status

Accepted 2026-12-27.

## Context

- `.hodos/index.json` was read whole by every verb and rebuilt whole by any change; the flat index was refused past
  `caps.flat-index-tokens`. A specification may be larger than any context and any one process's memory (AGENTS.md "Any size
  by design").
- Lucene writes a random id per commit, so its bytes follow no content (0014).
- SQLite FTS5 writes one b-tree per transaction and merges them later, so its bytes follow its history (an inference from
  sqlite.org/fts5.html §6.1, not stated there), and it needs a native library.
- No JVM library gives a tree whose bytes are the same whatever the order of writes; Dolt's prolly tree is Go.

## Decision

- The index is the folder `.hodos/index/`: key-sorted tables, each with a fixed-width offsets file, read by binary search with
  positional reads. The code is `adapter/index`; a verb holds `IndexReads`, a `core` port of JDK types alone.
- A change reads, resolves and compiles only its pages, one segment a page kept by hash in `.hodos/cache/`; the tables are then
  re-merged in one streamed pass that parses nothing. A sorted merge of unique keys is the same bytes whatever the history, so a
  rebuild and an incremental build agree by construction (`hodos index --rebuild --into`, run by `:cli:indexOwn`).
- Search stays exact: postings in blocks of 128 with each block's highest weight and shortest length; a block is skipped only
  when it cannot reach the page's last score.
- Freshness walks the tree by size and modification time kept in `.hodos/cache/`, never in the index, and hashes a file whose
  time is not older than the stamps file's (git's racy rule). The walk is the one read of a verb that grows with the tree.
- Past `caps.flat-index-tokens` the flat index is never refused: summaries are cut while that fits, then every line is its id
  alone, served in pages. The page size is `--page-tokens` on a verb and `page_tokens` on an MCP tool.
- `route` reads the best nodes in a window that grows until its capabilities are settled; a path glob that matches two
  capabilities, or a tree of two stores, takes the exhaustive ranking.

## Rejected

- Lucene, SQLite, a mapped single file: see Context.
- A layered search header before 1.0: a word in every node costs one header entry per 128 nodes, measured later.

## Reopen when

- A measured merge time at a gigabyte is too long: then history-independent buckets replace the one streamed re-merge.
- A JVM library gives a history-independent tree.
- A task's glob match is measured to read the routes table too long: then a table by literal prefix.
