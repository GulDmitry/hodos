---
id: HODOS-48
title: >-
  hodos check navigability reports depth, fan-out and ambiguous link text without gating
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-21
priority: medium
ordinal: 48000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: these three shapes are believed to mislead a model, and nothing has measured it on specifications.
What: a NavigabilityGate in check: a requirement more than one link from the index, an index page past its fan-out budget, one link text with two targets on a page; its findings leave the exit code alone until the configuration sets it gating.
Spec: openspec/specs/check/spec.md#A navigability lint reports without gating until its ablation
Evidence: unmeasured (docs/research/retrieval.md, Navigability lints: hypotheses); HODOS-49 settles each
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*NavigabilityGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a page links one text twice to two different files THEN one finding names the page and both targets and the exit code is 0
- [ ] #2 WHEN a requirement is reached only through two pages from the index THEN one finding names it and the depth 2
- [ ] #3 WHEN the configuration sets the lint gating and a finding exists THEN the exit code is 1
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
