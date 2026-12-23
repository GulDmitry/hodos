---
id: HODOS-38
title: >-
  Every verb's answer stays under its token cap and continues by id
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-33
  - HODOS-34
  - HODOS-36
priority: high
ordinal: 38000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one oversized answer spends the context a small model needed for the next three hops.
What: each verb cuts its answer at a configured cap on a node border and ends it with a continuation id derived from the query and the offset, so the server keeps no state.
Spec: openspec/specs/index/spec.md#Every answer stays under its token cap
Evidence: docs/research/retrieval.md, Protocol surface (a hard cap with a continuation id) and Evidence (Chroma: reliability falls with length); the default caps are unmeasured and HODOS-50 settles them
Touches: core/src/main/java/dev/hodos/core/index/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :core:test --tests '*Continuation*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a result measures more than the cap THEN the answer holds at most the cap and one continuation id
- [ ] #2 WHEN the continuation id is asked until none is returned THEN the parts joined equal the uncut result
- [ ] #3 WHEN a continuation id is asked after the index changed THEN the answer says the index changed and names no partial result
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
