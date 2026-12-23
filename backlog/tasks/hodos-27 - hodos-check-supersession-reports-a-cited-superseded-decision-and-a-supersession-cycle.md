---
id: HODOS-27
title: >-
  hodos check supersession reports a cited superseded decision and a supersession cycle
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-14
  - HODOS-18
priority: medium
ordinal: 27000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a requirement resting on a replaced decision tells an agent to build what was already overruled.
What: decision nodes and supersedes edges from the profile; a SupersessionGate in check: a mention of a superseded decision outside its successor, and a cycle of supersedes edges.
Spec: openspec/specs/consistency/spec.md#No superseded decision is cited
Evidence: docs/research/consistency.md, First 15 hard checks 15
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*SupersessionGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `D7` supersedes `D3` and a requirement cites `D3` THEN the finding names the requirement, `D3` and `D7`
- [ ] #2 WHEN `D7` itself mentions `D3` THEN nothing is reported
- [ ] #3 WHEN two decisions supersede each other THEN one finding names the cycle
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
