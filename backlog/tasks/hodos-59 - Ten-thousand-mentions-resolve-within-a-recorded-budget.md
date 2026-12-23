---
id: HODOS-59
title: >-
  Ten thousand mentions resolve within a recorded budget
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - custom-format
dependencies:
  - HODOS-12
priority: low
ordinal: 59000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a real custom-format tree holds mentions in the ten thousands, and a gate that takes minutes is not run.
What: a generated fixture of ten thousand mentions over two hundred files and a benchmark test recording the time of scan and resolve against a budget in the build.
Spec: openspec/specs/profile/spec.md#Mentions are patterns mapped to a namespace and an edge kind
Evidence: docs/research/format-profiles.md, Risks (one merged alternation per namespace, hash lookup per scope); the budget is unmeasured and this task records it
Touches: adapter/src/test/java/dev/hodos/adapter/profile/, docs/measurements/
Done: ./gradlew :adapter:test --tests '*MentionBudget*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN ten thousand mentions are scanned and resolved THEN the time stays under the recorded budget
- [ ] #2 WHEN the fixture is generated twice from one seed THEN both are equal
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
