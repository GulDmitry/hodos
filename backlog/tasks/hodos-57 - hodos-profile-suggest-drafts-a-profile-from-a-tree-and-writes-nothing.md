---
id: HODOS-57
title: >-
  hodos profile suggest drafts a profile from a tree and writes nothing
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - custom-format
dependencies:
  - HODOS-15
priority: medium
ordinal: 57000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the first hour with an unknown format goes into counting its id shapes and table headers by hand.
What: a command counting id shapes, table headers, heading numbering and first-line headers of a tree and printing a draft profile with each rule's hit count; deterministic, no model, no file written.
Spec: openspec/specs/profile/spec.md#A profile is drafted from a tree and nothing is written
Evidence: docs/research/format-profiles.md, Prior art (EVAPORATE arXiv 2304.09433: model-written extractors are cheap and less accurate, so the draft is counted, not generated) and Profile design; unmeasured: how much of a hand-written profile a draft covers, counted in HODOS-58
Touches: adapter/src/main/java/dev/hodos/adapter/profile/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :cli:test --tests '*ProfileSuggest*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN forty table rows start with a cell matching one id shape THEN the draft holds a table-row node rule for it with the count 40
- [ ] #2 WHEN the command ends THEN the tree is unchanged
- [ ] #3 WHEN it runs twice THEN both drafts are equal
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
