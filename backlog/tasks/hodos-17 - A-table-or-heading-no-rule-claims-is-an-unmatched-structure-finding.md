---
id: HODOS-17
title: >-
  A table or heading no rule claims is an unmatched-structure finding
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-16
priority: medium
ordinal: 17000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a format drifts by one new table at a time; a structure no rule reads is content no gate sees.
What: after the node rules run, every table and heading of a selected file that no node rule and no ignore rule claimed is one finding; the profile may ignore a heading pattern or a table header.
Spec: openspec/specs/profile/spec.md#A structure no rule claims is reported
Evidence: docs/research/format-profiles.md, Profile design (drift); docs/decisions/0008-one-typed-graph-built-by-format-profiles.md (reopen when unmatched-structure stays above zero)
Touches: adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :adapter:test --tests '*Unmatched*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a selected file gains a table whose header matches no rule THEN one unmatched-structure finding names the file and the table's line
- [ ] #2 WHEN an ignore rule names that table's header THEN nothing is reported
- [ ] #3 WHEN hodos's own specs run through the `openspec` profile THEN no unmatched-structure finding exists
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
