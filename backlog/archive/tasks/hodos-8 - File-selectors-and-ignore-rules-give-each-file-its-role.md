---
id: HODOS-8
title: >-
  File selectors and ignore rules give each file its role
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-2
  - HODOS-7
priority: high
ordinal: 8000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a rule applies to one role of file, and a tree holds folders the format never meant as specification.
What: a selector matches a glob and an optional header pattern over the document tree's header; ignore rules drop paths and block kinds; the first matching selector wins.
Spec: openspec/specs/profile/spec.md#File selectors give each file its role
Evidence: docs/research/format-profiles.md, Profile design (files, ignore) and Prior art (ast-grep atomic rules)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*FileSelector*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a file matches a selector's glob and header pattern THEN it has that role and the header's named groups as attributes
- [ ] #2 WHEN a file matches a glob and its header does not match THEN it does not get that role
- [ ] #3 WHEN an ignore rule matches a path THEN no node and no mention is built for it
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
