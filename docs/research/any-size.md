# An index of any size

Research checked 2026-12-27. "unverified" = the page read did not say.

## Question

How does a verb answer over an index larger than any context and any one process's memory, reading only what a query
needs, with a rebuild after one edit byte-identical to a full one?

## Evidence

| Source | Finding | Status |
|---|---|---|
| [SQLite FTS5](https://www.sqlite.org/fts5.html) 2026-12-27, first 100000 characters | One b-tree a committed transaction, merged by `automerge` (default 4) or `optimize`; `bm25()` with k1 1.2 and b 0.75 | confirmed; section 9, the on-disk format, not read |
| SQLite FTS5 | A file's bytes depend on its write history | unverified: inferred from the merge rule, not stated |
| [Ding and Suel, SIGIR 2011](https://research.engineering.nyu.edu/~suel/papers/bmw.pdf) 2026-12-27 | A block-max index keeps each block's highest score; "safe" early termination returns exactly the same top-k results; blocks of 64 or 128 postings | confirmed |
| [Dolt prolly tree](https://www.dolthub.com/docs/architecture/storage-engine/prolly-tree) 2026-12-27 | "No matter which order you insert, update, or delete values, the Prolly tree is the same." Dolt is Go | confirmed |
| [LevelDB table format](https://github.com/google/leveldb/blob/main/doc/table_format.md) 2026-12-27 | Sorted key/value pairs in data blocks, an index block holding one entry a data block | confirmed |
| [git racy-git](https://git-scm.com/docs/racy-git) 2026-12-27 | The index compares stat fields; an entry whose modification time is not older than the index file's is compared by content | confirmed |
| [MCP pagination](https://modelcontextprotocol.io/specification/2025-06-18/server/utilities/pagination) 2026-12-27 | Opaque cursors; "Page size is determined by the server"; four list operations are paginated | confirmed |
| [JDK 25 `FileChannel`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html) 2026-12-27 | A positional read "does not modify this channel's position" | confirmed |
| A client's limit on the size of one tool result | The Claude Code MCP page was read in part and named none | unverified |
| JFR `jdk.FileRead` at threshold 0 records every positional read | The verb tests of `IndexingTest` count index block reads through `TestVerbRunBuilder` with it | confirmed by test 2026-12-27 |

## Decision

[0032](../decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md): key-sorted tables read by binary
search and positional reads, as LevelDB's tables; a sorted merge of unique keys gives the same bytes whatever the
history, which a prolly tree gives in Go and no JVM library does. Postings in blocks of 128 with each block's maximum,
so search stays exact. Freshness follows git's racy rule. A page size is the caller's, as MCP leaves it to the server.

Measured on a generated tree up to 10000 capabilities:
[runtime](../measurements/runtime.md#2026-12-28-the-index-folder-at-any-size-header-block-skipping-write-per-page-scan-one-edited-page).

OPEN QUESTIONS: what result size each MCP client accepts; does an SQLite file's bytes follow its history (section 9 not
read)?
