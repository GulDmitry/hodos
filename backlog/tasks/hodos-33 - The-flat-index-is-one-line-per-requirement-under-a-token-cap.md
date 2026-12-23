---
id: HODOS-33
title: >-
  The flat index is one line per requirement under a token cap
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-32
priority: high
ordinal: 33000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one always-loaded level beat a hierarchy in the one controlled study, and it helps only while it fits.
What: the flat index rendered from the compiled index: one line of canonical id and summary per requirement, sorted; `hodos index` fails past the cap. Which token counter measures the cap is an owner question before the first code.
Spec: openspec/specs/index/spec.md#The flat index is one line per requirement
Evidence: docs/research/retrieval.md, Evidence (arXiv 2607.17598: flat 0.9126 against hierarchical 0.6398 at half the tokens; books only); requirement against capability grain and the sharding size are unmeasured and HODOS-50 settles them
Touches: core/src/main/java/dev/hodos/core/index/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :core:test :cli:test --tests '*FlatIndex*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the tree holds three requirements THEN the flat index holds three lines, each an id and a summary
- [ ] #2 WHEN the flat index measures more than its cap THEN `hodos index` exits 1 naming the measured size and the cap
- [ ] #3 WHEN a requirement is added THEN only its line is new in the flat index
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
