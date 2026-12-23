---
id: HODOS-34
title: >-
  hodos search ranks nodes by BM25 over title, summary, body and code anchors
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-31
priority: high
ordinal: 34000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a model that knows a word of what it needs should not read the whole index to find it.
What: postings in the compiled index with a weight per field; a search verb with an optional kind filter and ties broken by id. The standard library for BM25, unless it cannot give byte-identical postings: that choice is an owner question before the first code.
Spec: openspec/specs/index/spec.md#Search ranks by BM25 over the node's fields
Evidence: docs/research/retrieval.md, Evidence (arXiv 2607.24882: no retrieval family dominates; arXiv 2607.17598: grep added nothing on one book) and Design consequences; the field weights are unmeasured and HODOS-50 settles them
Touches: core/src/main/java/dev/hodos/core/index/, cli/src/main/java/dev/hodos/cli/, gradle/libs.versions.toml
Done: ./gradlew :core:test :cli:test --tests '*Search*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the query is a word of one requirement's title and of other requirements' bodies THEN that requirement ranks first
- [ ] #2 WHEN `--kind decision` is given THEN the result holds decisions only
- [ ] #3 WHEN two nodes score equally THEN they are ordered by canonical id
- [ ] #4 WHEN no node holds a query term THEN the result is empty and the exit code is 0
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
