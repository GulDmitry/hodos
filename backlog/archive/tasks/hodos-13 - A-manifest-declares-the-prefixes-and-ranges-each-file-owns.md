---
id: HODOS-13
title: >-
  A manifest declares the prefixes and ranges each file owns
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-10
priority: medium
ordinal: 13000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a format that assigns id ranges to files breaks silently when an id is declared in another file.
What: a namespace reads prefixes and ranges from a YAML manifest by a path expression; a declaration outside its owner is a range-owner finding.
Spec: openspec/specs/profile/spec.md#A manifest declares the prefixes and ranges a file owns
Evidence: docs/research/format-profiles.md, Profile design (namespaces, prefixes-from) and Prior art (sphinx-needs typed ids)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*Manifest*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the manifest gives `R1` to `R20` to one file and `R12` is declared in another THEN one range-owner finding names the id and both files
- [ ] #2 WHEN the manifest names a prefix no node rule declares THEN loading fails naming the prefix
- [ ] #3 WHEN an id stands in the file its range names THEN nothing is reported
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
