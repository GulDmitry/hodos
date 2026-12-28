---
id: HODOS-45
title: >-
  A hosted vendor's model answers nav through its own driver
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-42
priority: medium
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a measurement needs one strong hosted model as its upper bound beside the local ones.
What: one driver in adapter/<vendor>/ behind the model port, never marked local. Which vendor comes first is an owner question before the first code.
Spec: openspec/specs/nav/spec.md#A model is called through a port
Evidence: docs/decisions/0004-model-calls-go-through-a-port.md; docs/research/retrieval.md, hodos nav evaluation (models: small local, small hosted, frontier)
Touches: adapter/src/main/java/dev/hodos/adapter/, gradle/libs.versions.toml
Done: ./gradlew :adapter:test
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the configuration names the vendor and its key variable is unset THEN `hodos nav` exits 2 naming the variable
- [ ] #2 WHEN the corpus is marked private and this driver is configured THEN `hodos nav` exits 2 naming both keys and no model is called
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
