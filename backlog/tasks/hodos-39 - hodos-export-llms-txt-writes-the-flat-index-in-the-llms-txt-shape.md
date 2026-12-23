---
id: HODOS-39
title: >-
  hodos export llms-txt writes the flat index in the llms.txt shape
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-33
priority: low
ordinal: 39000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a tool that reads llms.txt gets the same index with no hodos installed.
What: an export command rendering the flat index as a title, a summary line and one link line per requirement.
Spec: openspec/specs/index/spec.md#The flat index is exported as llms.txt
Evidence: docs/research/retrieval.md, Protocol surface (llms.txt v2.1 shape); unmeasured: whether any agent reads it better than the flat index, an arm of HODOS-50
Touches: cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :cli:test --tests '*Export*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the tree holds three requirements THEN the output holds three link lines, each a title, a path with its anchor and a summary
- [ ] #2 WHEN the export runs twice THEN both outputs are equal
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
