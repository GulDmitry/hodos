---
id: HODOS-50
title: >-
  A first nav measurement runs every arm over jagt's OpenSpec tree and three public OpenSpec repositories
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
  - measurement
dependencies:
  - HODOS-45
  - HODOS-49
priority: medium
ordinal: 50000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: every default of the index, the caps and the lints is a guess until a weak and a strong model have walked real specifications.
What: a dated report under docs/measurements/: cases drafted then accepted by hand, every arm with one local and one hosted model at three seeds, the ablation of each lint; it settles requirement against capability grain, the summary and answer caps, the field weights, route and synonym gains; each default it overturns becomes a task. The private custom-format corpus is measured in HODOS-60.
Spec: openspec/specs/nav/spec.md#A measurement names what it ran on
Evidence: unmeasured: this task is the measurement; design from docs/research/retrieval.md, hodos nav evaluation
Touches: docs/measurements/, the backlog
Done: ./gradlew :cli:checkOwnLinks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the measurement is done THEN the report names each repository at a commit, the hodos commit, the models, the seeds and the date
- [ ] #2 WHEN an arm's paired difference is within its standard error THEN the report says the arm showed no effect
- [ ] #3 WHEN a result overturns a default THEN a task names the new value before the report lands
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
