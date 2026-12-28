# hodos-1: the graph core

## Why

Every gate and retrieval verb reads one typed graph; `core` held only documents and links.

## What Changes

- `core/graph/` holds `Node`, `Edge`, `Span`, the closed `NodeKind` and `EdgeKind`, `CanonicalId` and an immutable `Graph`.
- `GraphBuilder` merges fragments, keeps one node per canonical id and gives one `duplicate-id` diagnostic naming every span.
- The four requirements it builds name their code anchors.

## Impact

`graph` spec: four requirements gain anchors; no gate or command changes.
