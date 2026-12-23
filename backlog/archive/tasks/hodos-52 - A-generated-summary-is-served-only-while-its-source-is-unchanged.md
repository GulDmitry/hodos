---
id: HODOS-52
title: >-
  A generated summary is served only while its source is unchanged
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-47
priority: low
ordinal: 52000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: an extracted sentence may route worse than a written one, and a stale written one is worse than either.
What: an optional step storing a model-written summary with its source hash; the flat index serves it only while the hash holds, the extracted one otherwise; an ablation compares the two.
Spec: openspec/specs/index/spec.md#A generated summary is served only while it is fresh
Evidence: unmeasured (docs/research/retrieval.md, Tasks 20); this task's ablation against extracted summaries settles it
Touches: core/src/main/java/dev/hodos/core/index/, nav/src/main/java/dev/hodos/nav/
Done: ./gradlew :core:test --tests '*GeneratedSummary*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement's text changes after its summary was generated THEN the flat index holds its extracted summary
- [ ] #2 WHEN no model is configured THEN the index holds extracted summaries only and no model is called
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
