---
id: HODOS-47
title: >-
  hodos nav bench compares arms by paired differences over seeds
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-43
  - HODOS-44
  - HODOS-46
priority: medium
ordinal: 47000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one run per arm cannot tell an effect from noise, and every later design choice rests on these numbers.
What: a bench command running every case under every configured arm and model with three seeds or more; arms: raw files with search, the spec's own index, the flat index, plus search, plus neighbours, oracle; paired differences to the baseline arm with a standard error clustered by repository; every transcript stored.
Spec: openspec/specs/nav/spec.md#Arms are compared by paired differences
Evidence: docs/research/retrieval.md, hodos nav evaluation (variance: arXiv 2411.00640; arms; no-gold and wrong-repository controls)
Touches: nav/src/main/java/dev/hodos/nav/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :nav:test --tests '*Bench*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two arms run ten cases with three seeds each THEN the report holds each arm's means and one paired difference with its clustered standard error
- [ ] #2 WHEN an arm is configured with two seeds THEN the run exits 2 naming the minimum
- [ ] #3 WHEN the oracle arm runs THEN its recall is 1 on every case with gold
- [ ] #4 WHEN a case of one repository runs against another repository's tree THEN it is scored as a control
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
