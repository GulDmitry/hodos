---
id: HODOS-41
title: >-
  A nav case is a YAML file naming a task and its gold requirements
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-16
priority: high
ordinal: 41000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: navigation can only be scored against cases a human can read and correct.
What: a Case record in core, a YAML reader in adapter, a control case with no gold, and a check that every gold requirement exists in the graph before any model is called.
Spec: openspec/specs/nav/spec.md#A case names a task and its gold requirements
Evidence: docs/research/retrieval.md, hodos nav evaluation (ids as the unit, no judge; no-gold controls from arXiv 2607.24882)
Touches: core/src/main/java/dev/hodos/core/nav/, adapter/src/main/java/dev/hodos/adapter/nav/
Done: ./gradlew :adapter:test --tests '*CaseReader*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a case names a requirement the tree does not hold THEN the run stops naming the case and the requirement, and no model is called
- [ ] #2 WHEN a case holds an empty gold list and is marked a control THEN it is read as a control case
- [ ] #3 WHEN a case holds an empty gold list and no control mark THEN reading fails naming the case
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
