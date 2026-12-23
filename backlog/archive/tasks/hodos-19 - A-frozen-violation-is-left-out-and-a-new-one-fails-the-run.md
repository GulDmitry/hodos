---
id: HODOS-19
title: >-
  A frozen violation is left out and a new one fails the run
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-18
priority: high
ordinal: 19000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a tree with four hundred old findings adopts no gate that is red on day one.
What: a baseline file of findings matched by gate, path and message, never line; `--freeze` writes it sorted; a stored entry nothing matches is reported as stale.
Spec: openspec/specs/check/spec.md#A frozen violation is not reported again
Evidence: docs/research/consistency.md, Evidence (ArchUnit FreezingArchRule) and Tasks 7
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test :cli:test --tests '*Baseline*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the baseline holds a finding and the tree still holds it three lines lower THEN nothing is reported and the exit code is 0
- [ ] #2 WHEN the tree gains a finding the baseline does not hold THEN only that finding is reported and the exit code is 1
- [ ] #3 WHEN a stored finding is fixed THEN one stale-baseline finding names its entry
- [ ] #4 WHEN `--freeze` runs twice over an unchanged tree THEN both baseline files are equal byte for byte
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
