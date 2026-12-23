---
id: HODOS-62
title: >-
  hodos check outcomes reports two scenarios with one situation and two outcomes
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-26
  - HODOS-61
priority: medium
ordinal: 62000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a contradiction between two scenarios is decided by whichever one the agent happened to read.
What: scenario clauses resolved to nodes; an OutcomesGate in check comparing scenarios with equal resolved precondition and trigger whose outcomes assign different values to one node. Whether a declared precedence between two sources silences the finding is an owner question before the first code.
Spec: openspec/specs/consistency/spec.md#The same situation has one outcome
Evidence: docs/research/consistency.md, First 15 hard checks 8 and Consequences (the deterministic slice of contradiction); VeriSpec arXiv 2610.01847 for why no model decides it
Touches: check/src/main/java/dev/hodos/check/
Done: ./gradlew :check:test --tests '*OutcomesGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two scenarios hold the same precondition and trigger and set one entity to two states THEN one finding names both scenarios and the entity
- [ ] #2 WHEN the triggers differ THEN nothing is reported
- [ ] #3 WHEN a clause holds a term that does not resolve THEN the pair is not compared and nothing is reported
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
