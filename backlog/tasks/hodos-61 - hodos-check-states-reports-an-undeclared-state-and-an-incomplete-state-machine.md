---
id: HODOS-61
title: >-
  hodos check states reports an undeclared state and an incomplete state machine
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-16
  - HODOS-18
priority: medium
ordinal: 61000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a scenario moving an entity into a state nobody declared is a requirement no implementation can satisfy.
What: state and transition nodes from a profile rule over a declared state table or list; a StatesGate in check: a state outside its entity's set, a non-terminal state with no way out, a state unreachable from the initial one; reachability through the standard graph library.
Spec: openspec/specs/consistency/spec.md#Every state a scenario names is declared and reachable
Evidence: docs/research/consistency.md, First 15 hard checks 6 and 7 and Graph model (JGraphT for reachability and cycles, unverified)
Touches: check/src/main/java/dev/hodos/check/, adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :check:test --tests '*StatesGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN an entity declares three states and a scenario names a fourth THEN the finding names the scenario and the state
- [ ] #2 WHEN a non-terminal state has no outbound transition THEN the finding names it
- [ ] #3 WHEN a state is reached by no chain of transitions from the initial one THEN the finding names it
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
