---
id: HODOS-1
title: >-
  The graph core holds typed nodes and edges, each with a canonical id and a
  source span
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T11:09:00Z'
labels:
  - graph
dependencies: []
priority: high
ordinal: 1000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: every gate and every retrieval verb reads the same facts, and core holds only documents and links today.
What: in core: Node, Edge, Span, the closed node and edge kinds, an immutable Graph with a builder merging fragments; a canonical id from scope plus declared id or slug; a duplicate-id diagnostic; nodes and edges sorted. ARCHITECTURE.md gains the kind.
Spec: openspec/specs/graph/spec.md#A node has one canonical id and a source span
Evidence: docs/research/consistency.md, Graph model; docs/research/format-profiles.md, Name resolution (a canonical id beside the short id); arXiv 2206.04462 (no hand-kept links)
Touches: core/src/main/java/dev/hodos/core/graph/, ARCHITECTURE.md
Done: ./gradlew :core:test --tests '*Graph*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN two fragments define one canonical id THEN one duplicate-id diagnostic names both sources
- [x] #2 WHEN a requirement moves inside its file THEN its canonical id is unchanged
- [x] #3 WHEN a fragment holds a node or an edge of a kind outside the closed lists THEN the build fails naming the kind and its source
- [x] #4 WHEN the graph is built twice from the same fragments in another order THEN both graphs are equal
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 Behaviour change: openspec change validated --strict, archived in the task's commit; a built requirement names its code anchor
- [ ] #2 ./gradlew gate exits 0, run for real: a cached green is not a run
- [ ] #3 Every acceptance criterion is a test named as its case; ./gradlew pitest survivors on the changed lines killed or their reason said
- [ ] #4 Bug: regression test verified red, Case trailer
- [ ] #5 Decision record for an architectural decision; README and ARCHITECTURE.md state updated for a new capability
- [ ] #6 One review pass over what this task touched
- [ ] #7 git diff --cached names no user, employer, ticket, machine or home path
- [ ] #8 One commit; every branch, log and temporary file this task created removed
<!-- DOD:END -->
