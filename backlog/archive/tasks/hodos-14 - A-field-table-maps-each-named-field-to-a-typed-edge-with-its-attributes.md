---
id: HODOS-14
title: >-
  A field table maps each named field to a typed edge with its attributes
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-11
priority: medium
ordinal: 14000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: decisions say what they replace and where they apply in a two-column table; as prose those relations are invisible to every gate.
What: a field rule turns the ids in a named field into edges of its kind, limited to its target kinds, carrying declared attributes; precedence stays an attribute.
Spec: openspec/specs/profile/spec.md#A field table maps a field to a typed edge
Evidence: docs/research/format-profiles.md, Profile design (field tables) and Prior art (sphinx-needs link types with allowed targets)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*FieldTable*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a decision's `Supersedes` field names `D3` THEN one supersedes edge to `D3` carries the declared precedence attribute
- [ ] #2 WHEN a field names an id of a kind outside its targets THEN no edge is built and one finding names the field and the id
- [ ] #3 WHEN a field holds three ids THEN three edges are built, each with the span of the line its id stands on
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
