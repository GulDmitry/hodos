---
id: HODOS-10
title: >-
  Scopes and namespaces place every declaration on the scope graph
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-9
priority: high
ordinal: 10000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one short id means different things in different folders; without scopes every such id is a false duplicate.
What: the profile's scopes (corpus, folder, file, section, private) become scopes with one parent; a namespace says where an id is declared and how far it reaches; a scope that does not export hides its ids.
Spec: openspec/specs/profile/spec.md#Scopes and namespaces say where an id lives and how far it reaches
Evidence: docs/research/format-profiles.md, Name resolution (Neron, Tolmach, Visser, ESOP 2015; SCIP local symbols) and Prior art (Structurizr hierarchical identifiers)
Touches: core/src/main/java/dev/hodos/core/graph/, adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :core:test :adapter:test --tests '*Scope*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two folders each declare section 7 in a folder-reaching namespace THEN two nodes with two canonical ids exist and no duplicate-id diagnostic
- [ ] #2 WHEN one folder declares section 7 twice THEN one duplicate-id diagnostic names both spans
- [ ] #3 WHEN a file scope is declared private THEN its declarations are not visible from its parent scope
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
