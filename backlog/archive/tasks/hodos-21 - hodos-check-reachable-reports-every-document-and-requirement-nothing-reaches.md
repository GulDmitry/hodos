---
id: HODOS-21
title: >-
  hodos check reachable reports every document and requirement nothing reaches
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-6
  - HODOS-18
priority: high
ordinal: 21000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a page nothing links is a page no agent finds; the links gate proves links work, not that they lead everywhere.
What: a ReachableGate in check walking links from the configured roots; a requirement no index row, link or mention reaches is reported too; an exemption is a configured path with its reason.
Spec: openspec/specs/check/spec.md#Every document is reachable from a root
Evidence: docs/research/consistency.md, First 15 hard checks 5; docs/research/retrieval.md, Navigability lints (orphan: a hypothesis until HODOS-49 measures it)
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*ReachableGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a document is linked from no document reachable from a root THEN the finding names it
- [ ] #2 WHEN a root links a page and that page links another THEN nothing is reported for either
- [ ] #3 WHEN a path is exempt with a reason THEN nothing is reported for it, and an exemption with no reason fails the run with exit 2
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
