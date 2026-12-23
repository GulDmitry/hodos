---
id: HODOS-58
title: >-
  A custom-format profile is proven on a synthetic fixture in that format's shape
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - custom-format
dependencies:
  - HODOS-17
  - HODOS-20
  - HODOS-55
  - HODOS-57
priority: medium
ordinal: 58000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the claim that a custom format needs no Java holds only once one whole such format runs through a profile.
What: an example profile with a synthetic fixture and its expected graph: a registry table, a manifest of prefixes and ranges, parts with a first-line header, numbered sections unique per folder, requirements as table rows, decisions as field tables, change files with local ids, a glossary; seeded defects: a split range, a bare section number two folders share, a local id cited from outside, one prefix on two kinds. Every id and name invented. The share of rules the suggest draft already held is recorded.
Spec: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md
Evidence: docs/research/format-profiles.md, Profile design (example profile) and Risks; docs/decisions/0008-one-typed-graph-built-by-format-profiles.md (reopen when a format needs more than three hooks or unmatched-structure stays above zero)
Touches: examples/profiles/custom/, docs/, README.md
Done: ./gradlew :cli:installDist && cli/build/install/hodos/bin/hodos profile test examples/profiles/custom --coverage
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `hodos profile test` runs on the fixture THEN the graph equals the expected graph and no rule is unfired
- [ ] #2 WHEN `hodos check` runs on the fixture THEN each seeded defect gives exactly its finding: range-owner, ambiguous-reference, dangling-reference, and no unmatched-structure
- [ ] #3 WHEN the profile is loaded THEN it lists three hooks at most
- [ ] #4 WHEN `hodos advise` runs on the fixture THEN it recommends move-to-owner, qualify-reference and rename-collision for the seeded defects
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
