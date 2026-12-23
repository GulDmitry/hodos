---
id: HODOS-9
title: >-
  Node rules turn headings, rows and list items into typed nodes
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-8
priority: high
ordinal: 9000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: requirements live in headings in one format and in table rows in another; the rule that finds them must be data.
What: a node rule selects one of the closed select kinds in one file role, reads the id from a column, a pattern or the heading, and the fields from named cells; a column is named by header or by position.
Spec: openspec/specs/profile/spec.md#Node rules turn structure into nodes
Evidence: docs/research/format-profiles.md, Profile design (closed vocabularies) and Prior art (sphinx-needs id_regex, unist-util-select)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*NodeRule*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a row's id column matches the rule's pattern THEN one node of the declared kind is built with the row's span and fields
- [ ] #2 WHEN the id column does not match THEN no node is built
- [ ] #3 WHEN a rule names the column `Id` and the table has it third THEN the id is read from the third cell
- [ ] #4 WHEN a heading matches a rule's pattern with groups `id` and `title` THEN the node carries both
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
