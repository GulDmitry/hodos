---
id: HODOS-35
title: >-
  A glossary alias expands a search query to its canonical term
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-25
  - HODOS-34
priority: medium
ordinal: 35000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a task is written in the user's words and the specification in its own.
What: the compiled index holds each term with its aliases and defining node; search expands an alias to the canonical name; an alias is never accepted as an id.
Spec: openspec/specs/index/spec.md#A synonym expands a query, never an id
Evidence: docs/research/retrieval.md, Compiled structure (terms: synonyms for query expansion only); the gain is unmeasured and HODOS-50 settles it
Touches: core/src/main/java/dev/hodos/core/index/
Done: ./gradlew :core:test --tests '*Synonym*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a query is an alias of a term THEN the result equals the result of the query by the canonical name
- [ ] #2 WHEN `open` is given an alias THEN the exit code is 2 naming it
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
