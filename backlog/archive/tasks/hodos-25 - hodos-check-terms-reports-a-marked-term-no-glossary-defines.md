---
id: HODOS-25
title: >-
  hodos check terms reports a marked term no glossary defines
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
  - HODOS-18
priority: medium
ordinal: 25000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a term the reader cannot look up is read with whatever meaning the reader brings.
What: term nodes from the profile's glossary rule, the marking of a term in text declared by the profile; a TermsGate in check. Whether an unmarked use may be inferred is an owner question before the first code.
Spec: openspec/specs/consistency/spec.md#Every marked term is defined
Evidence: docs/research/consistency.md, First 15 hard checks 3 and its open question (marked or inferred)
Touches: check/src/main/java/dev/hodos/check/, adapter/src/main/resources/profiles/openspec/
Done: ./gradlew :check:test --tests '*TermsGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement marks a term and no term node carries that name or alias THEN the finding names the requirement and the term
- [ ] #2 WHEN the marked word is an alias of a defined term THEN nothing is reported
- [ ] #3 WHEN the profile declares no glossary THEN nothing is reported and standard error says so once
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
