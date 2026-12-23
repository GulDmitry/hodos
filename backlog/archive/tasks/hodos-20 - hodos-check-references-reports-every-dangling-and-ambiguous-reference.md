---
id: HODOS-20
title: >-
  hodos check references reports every dangling and ambiguous reference
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-12
  - HODOS-18
priority: high
ordinal: 20000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: an id that resolves nowhere or twice is the most frequent defect of a spec tied by ids, and the reader cannot see it.
What: a ReferencesGate in check turning the graph's dangling-reference and ambiguous-reference facts into findings at the mention's span.
Spec: openspec/specs/consistency/spec.md#Every reference resolves to exactly one node
Evidence: docs/research/consistency.md, First 15 hard checks 1 and Evidence (arXiv 2605.29442: 15.36% of agent failures from underspecified or inconsistent instructions)
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*ReferencesGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement mentions an id no node declares THEN the finding names the mention's file, line and the id
- [ ] #2 WHEN a mention sees two declarations THEN one finding lists both declarations
- [ ] #3 WHEN a mention is on the profile's allow list THEN nothing is reported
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
