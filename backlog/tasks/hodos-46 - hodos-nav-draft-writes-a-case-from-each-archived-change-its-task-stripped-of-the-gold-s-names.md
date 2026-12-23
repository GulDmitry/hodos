---
id: HODOS-46
title: >-
  hodos nav draft writes a case from each archived change, its task stripped of the gold's names
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-41
priority: medium
ordinal: 46000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: writing cases by hand is what keeps a team from measuring, and every archived change already holds a task and the requirements it touched.
What: a drafter in nav over the change nodes: the task from the proposal with every gold title and id removed, the gold from the delta, the commit before the change, each case marked a draft.
Spec: openspec/specs/nav/spec.md#Cases are drafted from archived changes
Evidence: docs/research/retrieval.md, hodos nav evaluation (gold from archived changes, biased to edited not read; contamination controls)
Touches: nav/src/main/java/dev/hodos/nav/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :nav:test --tests '*Draft*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN an archived change modified one requirement and added another THEN the drafted case names both as gold and is marked a draft
- [ ] #2 WHEN the proposal holds the title of a requirement the change touched THEN the drafted task holds no such title
- [ ] #3 WHEN a change touched no requirement THEN no case is drafted for it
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
