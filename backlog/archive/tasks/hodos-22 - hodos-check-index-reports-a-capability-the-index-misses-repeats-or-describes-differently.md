---
id: HODOS-22
title: >-
  hodos check index reports a capability the index misses, repeats or describes differently
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
  - HODOS-18
priority: high
ordinal: 22000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the index is the first page an agent reads; a capability missing from it does not exist for that agent.
What: an IndexGate in check comparing the capability nodes with the rows of the index page; a row's Purpose equals the spec's character for character.
Spec: openspec/specs/check/spec.md#The index lists every capability once
Evidence: docs/research/retrieval.md, Evidence (arXiv 2607.17598: the always-loaded flat index is what the model routes by)
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*IndexGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a spec exists and the index has no row linking it THEN the finding names the capability
- [ ] #2 WHEN the index lists a capability twice THEN the finding names it and both rows
- [ ] #3 WHEN a spec's Purpose and its index row differ THEN the finding names the capability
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
