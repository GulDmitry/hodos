---
id: HODOS-42
title: >-
  A nav run gives the model its arm's tools through the model port and ends within its limits
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-38
  - HODOS-41
priority: high
ordinal: 42000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the measurement is what a model reaches with exactly the tools of one arm, so the run must offer nothing else.
What: the model port in core; a NavRun in nav offering the tools of one arm over the index verbs, refusing a tool outside the arm and a link no opened page holds, ending at the hop or token limit and saying which ending; tested over a fake model.
Spec: openspec/specs/nav/spec.md#A run gives the model a task and the tools of its arm
Evidence: docs/research/retrieval.md, hodos nav evaluation (arms); docs/decisions/0004-model-calls-go-through-a-port.md
Touches: core/src/main/java/dev/hodos/core/port/, nav/src/main/java/dev/hodos/nav/
Done: ./gradlew :nav:test --tests '*NavRun*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the model opens a link the index holds THEN it receives that document
- [ ] #2 WHEN the model opens a link no opened page holds THEN it receives a refusal naming the link and the hop is counted
- [ ] #3 WHEN the model calls a tool outside its arm THEN it receives a refusal naming the tool and the hop is counted
- [ ] #4 WHEN the hop limit is 12 and the model opens a thirteenth page THEN the run ends as `hop limit`
- [ ] #5 WHEN the model port fails THEN the run ends as `model failure` naming the cause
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
