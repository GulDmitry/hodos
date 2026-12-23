---
id: HODOS-64
title: >-
  A SQL schema and the entities are read into the graph and hodos check fields compares them with the requirements
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-63
priority: low
ordinal: 64000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a field optional in the specification and required in the table is found today by a failed insert.
What: two adapters, schema from migrations or an inspected-schema file and entities from the source, emitting entity and field nodes with type family and nullability; a FieldsGate in check.
Spec: openspec/specs/consistency/spec.md#Every field a spec names agrees with the schema and the entity
Evidence: docs/research/consistency.md, First 15 hard checks 11 and Graph model (JSqlParser or Atlas inspected schema, javaparser: all unverified, chosen by this task's first step)
Touches: adapter/src/main/java/dev/hodos/adapter/sql/, adapter/src/main/java/dev/hodos/adapter/java/, check/src/main/java/dev/hodos/check/
Done: ./gradlew :adapter:test :check:test --tests '*Field*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement names a field neither the schema nor the entity holds THEN the finding names the requirement and the field
- [ ] #2 WHEN a field may be empty in the requirement and is `NOT NULL` in the schema THEN the finding names both nullabilities
- [ ] #3 WHEN the schema and the entity hold one field with two type families THEN the finding names both sources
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
