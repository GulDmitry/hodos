---
id: HODOS-53
title: >-
  hodos advise prints recommendations derived from findings and graph metrics and edits nothing
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - advise
dependencies:
  - HODOS-18
  - HODOS-31
priority: medium
ordinal: 53000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a finding says what is wrong at one line; the author of a large specification needs to know which restructuring clears the most.
What: a recommender kind in core, its implementations in a new advise module that sees core alone; a command printing each recommendation's kind, targets, change and what it clears, ordered by findings cleared then id, measured kinds before unmeasured ones, for a human and as JSON; exit 0; no file written. A new module and kind: ARCHITECTURE.md and RingsTest change with it.
Spec: openspec/specs/advise/spec.md#A recommendation is derived from findings and graph metrics
Evidence: docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md (advice and gating kept apart); docs/research/consistency.md, Evidence (arXiv 2605.29442: underspecified and inconsistent instructions cause 15.36% of failures)
Touches: advise/, settings.gradle, core/src/main/java/dev/hodos/core/advise/, cli/src/main/java/dev/hodos/cli/, ARCHITECTURE.md
Done: ./gradlew :advise:test :cli:test --tests '*Advise*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `hodos advise` runs twice over an unchanged tree THEN both runs print the same recommendations in the same order
- [ ] #2 WHEN it prints recommendations THEN no file of the tree has changed and the exit code is 0
- [ ] #3 WHEN a kind has no recorded measurement THEN it is printed as unmeasured, naming its experiment, below every measured one
- [ ] #4 WHEN `--format json` is given THEN each entry holds `kind`, `targets`, `change`, `clears` and `evidence`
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
