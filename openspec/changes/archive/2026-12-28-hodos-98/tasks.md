## 1. Index
- [x] 1.1 `IndexFolder`, `FolderTables`, `SortedTableReader`: the folder of sorted tables read by lookup
- [x] 1.2 `IndexReads` behind every verb; `--rebuild` and `--into` on `hodos index`
- [x] 1.3 `PostingBlocks`, `Bm25.top`: blocks of 128 skipped when they cannot reach the page
- [x] 1.4 `Routes`: a window of the best nodes, the exhaustive ranking for two stores or two path matches
- [x] 1.5 `SummaryLevel`, `IndexStats`, `StoreReads`: the flat index past its cap, a store's page by lookup
## 2. Pages
- [x] 2.1 `--page-tokens` and `page_tokens`
- [x] 2.2 `PageGate`, `TreeGate`, `GateReadsTest`
## 3. Cache
- [x] 3.1 `SegmentsFolder`, `PagedIndex`, `PagedRewritingTree`
- [x] 3.2 `SourceStamps`
