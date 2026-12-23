---
id: HODOS-43
title: >-
  A nav run is scored on recall, precision, tokens, hops and abstention
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-42
priority: high
ordinal: 43000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a run is only useful as numbers that compare two specifications, two arms or two models.
What: a scorer in nav over a finished run and its case: recall, precision, F1, tokens read, tokens before the first gold, hops, share of opened nodes that are gold, abstention on a control; a report with one row per case and the totals, for a human and as JSON.
Spec: openspec/specs/nav/spec.md#A run is scored per case
Evidence: docs/research/retrieval.md, hodos nav evaluation (metrics; ContextBench: retrieved gold often unused, so opened and named are scored apart)
Touches: nav/src/main/java/dev/hodos/nav/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :nav:test --tests '*Scorer*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the gold holds two requirements and the model names one of them and one other THEN recall is 0.5 and precision is 0.5
- [ ] #2 WHEN the model names nothing on a case with gold THEN recall is 0 and precision is 0
- [ ] #3 WHEN a control case's run names one requirement THEN the case is scored as not abstained
- [ ] #4 WHEN one transcript is scored twice THEN both scores are equal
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
