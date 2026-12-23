---
id: HODOS-24
title: >-
  hodos check duplicates reports a requirement stated twice
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
  - HODOS-18
priority: medium
ordinal: 24000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: two copies of one rule drift apart, and close distractors are what a retrieving model confuses most.
What: a DuplicatesGate in check: equal normalised clause sets across the tree, and equal titles within one capability; normalisation is case, spacing and punctuation.
Spec: openspec/specs/consistency/spec.md#No requirement is stated twice
Evidence: docs/research/consistency.md, First 15 hard checks 9; docs/research/retrieval.md, Evidence (Chroma 2025-07-14, seen in excerpts only: close distractors hurt most)
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*DuplicatesGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two requirements differ only in case, spacing and punctuation THEN one finding names both
- [ ] #2 WHEN two requirements of one capability share a title THEN one finding names both
- [ ] #3 WHEN two requirements share a title in two capabilities and differ in text THEN nothing is reported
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
