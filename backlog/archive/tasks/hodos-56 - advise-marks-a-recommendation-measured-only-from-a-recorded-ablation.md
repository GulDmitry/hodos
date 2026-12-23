---
id: HODOS-56
title: >-
  advise marks a recommendation measured only from a recorded ablation
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - advise
dependencies:
  - HODOS-49
  - HODOS-54
  - HODOS-55
priority: medium
ordinal: 56000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: advice with no number behind it is opinion, and the author should see which is which.
What: the two unmeasured recommenders typed-field and acceptance-link; an ablation that applies one recommendation kind to a corpus and records the paired change; a kind names a measurement only once its record exists under docs/measurements/.
Spec: openspec/specs/advise/spec.md#A recommendation becomes measured only by a recorded ablation
Evidence: unmeasured: this task runs the experiments, over jagt's OpenSpec tree and the synthetic custom-format fixture; method from docs/research/retrieval.md, hodos nav evaluation (lint ablation)
Touches: advise/src/main/java/dev/hodos/advise/, nav/src/main/java/dev/hodos/nav/, docs/measurements/
Done: ./gradlew :advise:test :nav:test --tests '*RecommendationAblation*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a decision field mixes ids and prose THEN a typed-field recommendation names the field and the id list, under the unmeasured heading
- [ ] #2 WHEN a requirement has no tests edge THEN an acceptance-link recommendation names it, under the unmeasured heading
- [ ] #3 WHEN an ablation of a kind is recorded with a paired change above its standard error THEN the kind is printed among the measured ones naming that record
- [ ] #4 WHEN the recorded change is within its standard error THEN the kind is printed as measured with no effect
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
