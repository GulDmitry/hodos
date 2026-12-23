---
id: HODOS-7
title: >-
  A profile loads from YAML against its schema and every pattern compiles on RE2/J
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-1
  - HODOS-6
priority: high
ordinal: 7000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a format described as data must fail loudly at load, or a typo becomes a silent gap in every gate.
What: a Profile record in core; in adapter/profile a loader validating against a JSON Schema 2020-12 owned by hodos, a lint that every named group and namespace is used and every kind exists, and every pattern compiled by RE2/J.
Spec: openspec/specs/profile/spec.md#A profile is validated when it loads
Evidence: docs/research/format-profiles.md, Profile design and Libraries (json-schema-validator 3.0.9, RE2/J 1.9); RE2/J named-group syntax and licence are unverified and this task's first test settles them
Touches: core/src/main/java/dev/hodos/core/profile/, adapter/src/main/java/dev/hodos/adapter/profile/, gradle/libs.versions.toml, build-logic/allowed-licences.txt
Done: ./gradlew :adapter:test --tests '*ProfileLoader*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a profile holds a key outside the schema THEN loading fails naming the key and the rule
- [ ] #2 WHEN a pattern holds a backreference THEN loading fails naming the pattern and what RE2/J refused
- [ ] #3 WHEN a rule names a node kind the graph does not have THEN loading fails naming the kind
- [ ] #4 WHEN a pattern declares a named group no rule reads THEN loading fails naming the group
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
