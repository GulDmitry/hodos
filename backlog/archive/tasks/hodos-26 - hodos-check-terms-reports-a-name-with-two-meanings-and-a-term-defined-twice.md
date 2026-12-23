---
id: HODOS-26
title: >-
  hodos check terms reports a name with two meanings and a term defined twice
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-25
priority: medium
ordinal: 26000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one word for two things is the contradiction a reader cannot see from either place.
What: the TermsGate also reports a name or alias two term nodes share and a term whose definitions differ between files.
Spec: openspec/specs/consistency/spec.md#One term has one meaning
Evidence: docs/research/consistency.md, First 15 hard checks 4; docs/research/retrieval.md, Evidence (Anthropic skills best practices: one term per concept)
Touches: check/src/main/java/dev/hodos/check/
Done: ./gradlew :check:test --tests '*TermsGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a word is the name of one term and an alias of another THEN one finding names both terms
- [ ] #2 WHEN one term is defined in two files with different text THEN one finding names both definitions
- [ ] #3 WHEN one term is defined twice with the same text THEN nothing is reported by this gate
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
