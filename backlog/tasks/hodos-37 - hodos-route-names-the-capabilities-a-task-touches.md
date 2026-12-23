---
id: HODOS-37
title: >-
  hodos route names the capabilities a task touches
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-29
  - HODOS-34
priority: medium
ordinal: 37000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a task often names a file, and the path already says which capability governs it.
What: routes in the compiled index generated from governs edges; a route verb ranking capabilities by matching globs first, then by search over the task's words.
Spec: openspec/specs/index/spec.md#Route names the capabilities a task touches
Evidence: docs/research/retrieval.md, Tasks 13; the gain over search alone is unmeasured and HODOS-50 settles it
Touches: core/src/main/java/dev/hodos/core/index/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :cli:test --tests '*RouteCommand*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a task names a path under a capability's governs glob THEN that capability is first
- [ ] #2 WHEN a task names no path THEN the capabilities are ranked by search over its words
- [ ] #3 WHEN nothing matches THEN the answer is empty and the exit code is 0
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
