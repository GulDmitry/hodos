---
id: HODOS-30
title: >-
  A first check measurement runs every gate over jagt's OpenSpec tree and three public OpenSpec repositories
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
  - measurement
dependencies:
  - HODOS-19
  - HODOS-20
  - HODOS-21
  - HODOS-22
  - HODOS-23
  - HODOS-24
  - HODOS-26
  - HODOS-27
  - HODOS-28
  - HODOS-29
priority: high
ordinal: 30000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: nobody knows yet whether the gates find real defects or mostly noise.
What: a dated report under docs/measurements/: per repository at a commit the findings per gate, a hand-judged sample of thirty per gate as right or wrong, the share in ignored paths and of explicit anchors; each wrong finding becomes a task; a baseline frozen per repository. The private custom-format corpus is measured in HODOS-60.
Spec: openspec/specs/nav/spec.md#A measurement names what it ran on
Evidence: unmeasured: this task is the measurement; method from docs/research/consistency.md, Consequences (precision from a human-labelled sample)
Touches: docs/measurements/, the backlog
Done: ./gradlew :cli:checkOwnLinks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the measurement is done THEN the report names each repository at a commit, the hodos commit and the date
- [ ] #2 WHEN a sampled finding is judged wrong THEN a task names it before the report lands
- [ ] #3 WHEN a gate's judged precision is under 0.9 THEN the report says so and the gate's task is reopened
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
