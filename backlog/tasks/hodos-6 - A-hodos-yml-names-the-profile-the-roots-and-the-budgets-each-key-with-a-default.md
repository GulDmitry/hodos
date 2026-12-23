---
id: HODOS-6
title: >-
  A hodos.yml names the profile, the roots and the budgets, each key with a default
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies: []
priority: high
ordinal: 6000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the profile, the reachability roots, the budgets and the model are values the user sets, and a flag per value does not survive ten gates.
What: one configuration file read by an adapter into a record of core; a missing file means every default, the profile `openspec`; an unknown key is exit 2 naming it. The file's name is an owner question before the first code.
Spec: openspec/specs/profile/spec.md#A format is a profile chosen by configuration
Evidence: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md (the format is chosen, never guessed)
Touches: core/src/main/java/dev/hodos/core/config/, adapter/src/main/java/dev/hodos/adapter/config/, cli/, README.md
Done: ./gradlew :cli:test --tests '*Configuration*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the directory holds no configuration file THEN every gate runs on its defaults and the profile is `openspec`
- [ ] #2 WHEN the file holds a key hodos does not know THEN the run exits 2 naming the key and the file
- [ ] #3 WHEN the file names a profile hodos does not have THEN the run exits 2 naming it and the profiles it has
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
