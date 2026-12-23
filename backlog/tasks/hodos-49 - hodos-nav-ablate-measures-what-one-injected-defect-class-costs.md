---
id: HODOS-49
title: >-
  hodos nav ablate measures what one injected defect class costs
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-47
  - HODOS-48
priority: medium
ordinal: 49000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a lint earns a red build only if breaking its rule measurably hurts a model.
What: an ablate command injecting one defect class (broken link, orphan, depth, ambiguous link text, duplicate title, oversized node, missing scenario, two-meaning term) into a clean corpus at a set rate, running the bench on both and reporting the paired change against a threshold written down before the run.
Spec: openspec/specs/nav/spec.md#A lint is judged by an ablation
Evidence: docs/research/retrieval.md, hodos nav evaluation (lint ablation, preregistered thresholds)
Touches: nav/src/main/java/dev/hodos/nav/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :nav:test --tests '*Ablat*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN duplicate titles are injected into a tenth of the requirements THEN the report holds the paired change of precision against the clean corpus
- [ ] #2 WHEN no threshold file exists for the defect class THEN the run exits 2 naming it
- [ ] #3 WHEN the same seed injects twice THEN both corpora are equal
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
