---
id: HODOS-3
title: >-
  Documents, anchors and links are facts of the graph and the links gate reads them
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - graph
dependencies:
  - HODOS-1
  - HODOS-2
priority: high
ordinal: 3000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the links gate reads its own model today; a second model beside the graph is a second source of truth.
What: MarkdownReader emits document nodes, anchors and links edges with span and link text into the graph; LinksGate reads the graph; Document and Link leave core. No behaviour changes, so no spec change.
Spec: openspec/specs/check/spec.md#A gate reads the graph
Evidence: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md; docs/research/retrieval.md, Compiled structure (edges carry source location and link text)
Touches: core/src/main/java/dev/hodos/core/, adapter/src/main/java/dev/hodos/adapter/markdown/, check/src/main/java/dev/hodos/check/LinksGate.java
Done: ./gradlew :check:test :adapter:test :cli:test
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a document links another THEN the graph holds one links edge with its span and its link text
- [ ] #2 WHEN a page links a missing file or a missing heading THEN the finding is the one the links gate printed before, character for character
- [ ] #3 WHEN the change is done THEN every scenario test of the links and anchor requirements is green and unchanged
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
