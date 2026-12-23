---
id: HODOS-69
title: >-
  A model check for contradictions and duplicates advises and cannot gate under its precision floor
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - model-check
dependencies:
  - HODOS-24
  - HODOS-44
  - HODOS-62
priority: low
ordinal: 69000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: meaning-level contradictions escape every deterministic gate, and the one measured model check was wrong three times in five.
What: a check calling the model port on requirement pairs the outcome and duplicate gates could not decide and that share two resolved nodes or more; a seeded-mutant corpus (negated outcome, swapped state, changed number) for recall, a labelled sample for precision, both stored per model and prompt version; exit 0; refused as gating under the floor.
Spec: openspec/specs/consistency/spec.md#A model check advises until its precision is measured
Evidence: docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md; docs/research/consistency.md, Evidence (VeriSpec arXiv 2610.01847: 38.5% precision; SAT-LLM figures unverified); the floor 0.9 is an estimate
Touches: check/src/main/java/dev/hodos/check/, core/src/main/java/dev/hodos/core/port/, docs/measurements/
Done: ./gradlew :check:test --tests '*ModelCheck*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the stored precision is under the floor and the configuration sets the check gating THEN the run exits 2 naming the check, the precision and the floor
- [ ] #2 WHEN the prompt version differs from the one its stored precision names THEN the check runs as advisory
- [ ] #3 WHEN two requirements share fewer than two resolved nodes THEN the pair is not sent to the model
- [ ] #4 WHEN the check reports THEN the exit code is 0 and each finding is marked advisory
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
