---
id: HODOS-51
title: >-
  Dense search is an off-by-default seam measured as a bench arm
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-47
priority: low
ordinal: 51000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: embeddings were left out on thin evidence; the seam lets a measurement overturn that without a redesign.
What: an embedding call on the model port, vectors stored in the index beside the model name and source hashes, a hybrid arm in the bench; with no embedding model configured nothing changes.
Spec: openspec/specs/index/spec.md#Dense search is a seam that is off by default
Evidence: unmeasured on specifications (docs/research/retrieval.md, Evidence: a vendor post seen in excerpts only claims +12.5%; arXiv 2607.17598 has hybrid RAG trailing the flat index); this task's arm settles it, and docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md names what reopens
Touches: core/src/main/java/dev/hodos/core/port/, core/src/main/java/dev/hodos/core/index/, nav/src/main/java/dev/hodos/nav/
Done: ./gradlew :core:test :nav:test --tests '*Dense*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the configuration names no embedding model THEN `hodos index` and `hodos search` call no model and the index is byte-identical to the one before this task
- [ ] #2 WHEN a source changes THEN only its vector is recomputed
- [ ] #3 WHEN the hybrid arm runs in the bench THEN its paired difference to the lexical arm is reported with its standard error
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
