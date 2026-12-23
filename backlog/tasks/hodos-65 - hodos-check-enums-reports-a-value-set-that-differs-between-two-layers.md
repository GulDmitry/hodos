---
id: HODOS-65
title: >-
  hodos check enums reports a value set that differs between two layers
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-64
priority: low
ordinal: 65000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a status added in one layer and not the others is the commonest drift once four layers hold the same list.
What: an EnumsGate in check comparing the value sets one concept has in the spec, the schema, the entity, the API schema and the copy keys.
Spec: openspec/specs/consistency/spec.md#One concept has one set of values in every layer
Evidence: docs/research/consistency.md, First 15 hard checks 12
Touches: check/src/main/java/dev/hodos/check/
Done: ./gradlew :check:test --tests '*EnumsGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the spec lists three values and the API schema two THEN the finding names both sources and the missing value
- [ ] #2 WHEN every layer that holds the concept lists the same values THEN nothing is reported
- [ ] #3 WHEN a layer does not hold the concept THEN it is left out of the comparison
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
