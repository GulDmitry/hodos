---
id: HODOS-11
title: >-
  Mentions are scanned in one pass per namespace
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-10
priority: high
ordinal: 11000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a custom format ties its parts by thousands of bare ids; those ids are the edges.
What: the mention patterns of a namespace merge into one RE2/J alternation run once over inline text outside code; each id gives one unresolved edge with its span; a range expands to every id it spans.
Spec: openspec/specs/profile/spec.md#Mentions are patterns mapped to a namespace and an edge kind
Evidence: docs/research/format-profiles.md, Profile design (mentions) and Risks (10k mentions, false positives)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*Mention*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a sentence holds `R3` and `R5–R7` THEN four mentions exist, each with the span of its text
- [ ] #2 WHEN an id stands in a fenced block or in backticks THEN no mention is built
- [ ] #3 WHEN an id is part of a longer word THEN no mention is built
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
