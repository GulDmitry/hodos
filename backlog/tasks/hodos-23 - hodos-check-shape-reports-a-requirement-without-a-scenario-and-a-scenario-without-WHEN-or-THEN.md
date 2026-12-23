---
id: HODOS-23
title: >-
  hodos check shape reports a requirement without a scenario and a scenario without WHEN or THEN
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
  - HODOS-18
priority: high
ordinal: 23000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a requirement with no scenario gives an agent nothing to test against.
What: a ShapeGate in check over the graph's requirements and scenarios; a profile with no scenario kind gets no finding and one notice.
Spec: openspec/specs/check/spec.md#Every requirement has a scenario
Evidence: docs/research/consistency.md, First 15 hard checks 2 and Consequences (gaps and underspecification lead the harm order)
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*ShapeGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement is followed by no scenario THEN the finding names the requirement
- [ ] #2 WHEN a scenario holds a WHEN and no THEN THEN the finding names the scenario
- [ ] #3 WHEN a spec holds no Purpose THEN the finding names the spec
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
