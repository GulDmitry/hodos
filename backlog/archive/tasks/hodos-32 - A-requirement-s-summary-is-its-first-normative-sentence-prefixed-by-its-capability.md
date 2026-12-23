---
id: HODOS-32
title: >-
  A requirement's summary is its first normative sentence, prefixed by its capability
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-31
priority: high
ordinal: 32000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the index line is all a model sees before it decides what to open, and a generated line would need a model at build time.
What: a summariser in core: the first sentence holding SHALL or MUST, cut at the summary cap on a word border, prefixed by the capability; a profile may name the field a summary comes from.
Spec: openspec/specs/index/spec.md#A summary is extracted, never generated
Evidence: docs/research/retrieval.md, Evidence (Anthropic contextual retrieval 2024-09, seen in excerpts only: a context prefix per chunk cut top-20 misses from 5.7% to 3.7%); the cap is unmeasured and HODOS-50 settles it
Touches: core/src/main/java/dev/hodos/core/index/
Done: ./gradlew :core:test --tests '*Summary*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement of `check` starts `A gate SHALL read only the tree it is given.` THEN its summary is `check: A gate SHALL read only the tree it is given.`
- [ ] #2 WHEN the first normative sentence passes the cap THEN the summary ends on a word border at or under the cap
- [ ] #3 WHEN a requirement holds no normative sentence THEN its summary is its title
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
