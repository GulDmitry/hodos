---
id: HODOS-12
title: >-
  A reference resolves on the scope graph or becomes an ambiguous or dangling finding
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - graph
dependencies:
  - HODOS-11
priority: high
ordinal: 12000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a tool that picks one of two targets hides exactly the defect a reader trips over.
What: a resolver in core walks own scope, imports, then parents; a qualifier resolves first; more than one declaration at one distance is ambiguous-reference, none is dangling-reference with the edge kept unresolved. Where a qualifier's alias is declared, profile or manifest, is an owner question before the first code.
Spec: openspec/specs/graph/spec.md#An ambiguous or dangling reference is a finding, never a choice
Evidence: docs/research/format-profiles.md, Name resolution (ESOP 2015: ambiguity is first-class; stack-graphs archived, the idea not the code)
Touches: core/src/main/java/dev/hodos/core/graph/
Done: ./gradlew :core:test --tests '*Resolver*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a bare section reference stands in a folder declaring that section THEN it binds there though another folder declares the same number
- [ ] #2 WHEN the reference is qualified by another folder's alias THEN it binds in that folder
- [ ] #3 WHEN two declarations are visible at one distance THEN one ambiguous-reference lists both
- [ ] #4 WHEN no declaration is visible THEN one dangling-reference exists and the edge is kept unresolved
- [ ] #5 WHEN an id local to a private scope is mentioned outside it THEN that mention is dangling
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
