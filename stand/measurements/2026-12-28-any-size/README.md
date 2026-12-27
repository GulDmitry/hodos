# Any size: the index folder, measured on generated trees

Commit measured: `628ab160` (the `release` tip; the index, search and adapter code is byte-equal to `55aaaf0b`, where the
gate of HODOS-98 was green). Task commit `ab6a3161`.

Machine-neutral description: one laptop-class machine (10 cores, 32 GB, JDK 25), other builds running (gradle slots held),
so every wall time is one run and can be off by a factor of two; row and block counts are exact.

Trees: `TestGeneratedTreeBuilder(7, n)` with n = 10, 100, 1000 capabilities (101, 1001, 10001 nodes; 40, 400, 4000
requirements); a public OpenSpec tree (a copy of jagt's `openspec/`, 6290 nodes) for line 2 only.

Harness: a throwaway Java program in the git-ignored `local/measure-98/`, in package `dev.hodos.cli` (to reach the
package-private `Indexing`), compiled against `cli/build/install/hodos/lib/*` and run with `java -cp`. It wraps
`IndexReads` and `PostingList` in counters and records `jdk.FileRead` / `jdk.FileWrite` events. It is deleted after the run
and added to no source set. Command shape: `java -cp <classes>:<lib>/* dev.hodos.cli.Measure98 <line> <scratch> <n>...`.

| line | what | n = 10 | n = 100 | n = 1000 |
|------|------|--------|---------|----------|
| 1 | nodes / word in every node: postings, blocks | 101 / 101, 1 | 1001 / 1001, 8 | 10001 / 10001, 79 |
| 1 | header entries read, first 10 lines of `search capability` | 1 | 8 | 79 |
| 1 | header entries read, same with `--kind requirement` (rounds doubling the ask) | 3 | 40 | 632 |
| 1 | blocks read, same two searches | 1 and 3 | 8 and 40 | 71 and 568 |
| 2 | generated tree, 20 queries of 2 to 4 words: blocks of the query words / read for top 10 / read exhaustive | 64 / 64 / 64 | 187 / 187 / 187 | 1475 / 1475 / 1475 |
| 2 | skip rate, results equal to exhaustive | 0.000, 20/20 | 0.000, 20/20 | 0.000, 20/20 |
| 2 | public OpenSpec tree (6290 nodes), 20 queries from its 300 commonest words | | | 257 / 257 / 257, skip 0.000, 20/20 |
| 2 | same tree: blocks (of words with 2+ blocks) whose max weight is below the word's max | | | 1090 of 1429 |
| 3 | `IndexFolder.write(index)` wall ms, three runs | 21, 13, 20 | 38, 45, 28 | 261, 213, 186 |
| 3 | raw posting entries (50000 a run) / runs seen of `postings-raw` | 1222 / 0 | 12165 / 0 | 121483 / 3 |
| 3 | rows of `nodes`, `edges-out`, `requirements`, `postings` | 101, 50, 40, 82 | 1001, 500, 400, 331 | 10001, 5000, 4000, 2878 |
| 3 | `.tbl` bytes of `nodes`, `postings` | 39130, 50013 | 392621, 502666 | 3970838, 5142282 |
| 4 | index page, whole tree: requirement rows read, page 1 / 2 / 10 | 32 / 32 / 41 | 32 / 32 / 96 | 32 / 32 / 96 |
| 4 | same, `flatStats` empty (scan path): rows read, page 1 / 10 | 72 / 81 | 432 / 496 | 4032 / 4096 |
| 4 | same scan path, median ms of one page | 7 to 18 | 53 to 70 | 516 to 601 |
| 4 | two stores (faked file names), rows read a page, before the fix | 161 | 3802 | 128829 |
| 4 | same, after the `StoreReads` fix | | 2160 | 26867 |
| 4 | same, median ms a page, before / after | 23 to 103 / | 456 to 476 / 199 to 289 | 8035 to 16992 / 2682 to 2896 |
| 5 | one page edited, paged path: segments compiled / sources opened / segment files read | 1 / 1 / 11 | 1 / 1 / 101 | 1 / 1 / 1001 |
| 5 | wall ms, paged path: cold / nothing edited / one edit / rebuild (segments kept) | 2188 / 84 / 154 / 432 | 926 / 86 / 279 / 509 | 3535 / 124 / 1024 / 2605 |
| 5 | paged path at 3000 capabilities: cold / nothing edited / one edit / rebuild ms | | | 12636 / 397 / 4207 / 7638 |
| 5 | `hodos index` path (`Indexing`): segments kept | 0 | 0 | 0 |
| 5 | same, one edit: sources opened / wall ms | 11 / 298 | 101 / 524 | 1001 / 4768 |
| 5 | same at 3000: cold / one edit / rebuild ms | | | 32297 / 44026 / 45992 |
| 5 | a build at 10000 capabilities through `Indexing`, `-Xmx2g` | | | not done in 9.5 min, killed |

Segment read events for one edit at n = 1000: 4002 for 1001 files (each file is opened at least twice, in `plan` and in
`segment`; the exact open count is unmeasured, only `jdk.FileRead` events were counted).
