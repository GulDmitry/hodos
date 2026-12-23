---
id: HODOS-15
title: >-
  hodos profile test diffs each fixture's graph against its expected graph
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-12
  - HODOS-13
  - HODOS-14
priority: high
ordinal: 15000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a profile is code written as data; without fixtures a changed convention fails far from its rule.
What: a command building every fixture folder beside a profile and comparing with expected.graph.yml; the diff names each missing or extra node and edge; --coverage lists rules no fixture fires.
Spec: openspec/specs/profile/spec.md#A profile is tested against fixtures
Evidence: docs/research/format-profiles.md, Profile design (validation) and Risks (a format's conventions change)
Touches: cli/src/main/java/dev/hodos/cli/, adapter/src/main/java/dev/hodos/adapter/profile/
Done: ./gradlew :cli:test --tests '*ProfileTest*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a fixture's graph equals its expected graph THEN the exit code is 0 and nothing is printed
- [ ] #2 WHEN the profile no longer builds an expected node THEN the exit code is 1 and the output names that node as missing
- [ ] #3 WHEN `--coverage` is given and no fixture fires a rule THEN the output lists that rule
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
