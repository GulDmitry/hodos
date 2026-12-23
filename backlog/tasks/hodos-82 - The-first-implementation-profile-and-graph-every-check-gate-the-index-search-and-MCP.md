---
id: HODOS-82
title: >-
  The first implementation: profile and graph, every check gate, the index,
  search and MCP
status: To Do
assignee: []
created_date: '2026-12-23T13:50:00Z'
updated_date: '2026-12-23T13:51:00Z'
labels:
  - profile
dependencies:
  - HODOS-81
priority: high
ordinal: 200
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: one pass from profile to served index gives a usable hodos before any measurement.
Parts: HODOS-8 to HODOS-40, in board order (their dependencies hold).
Parts are the archived tasks under backlog/archive/tasks; each keeps its Why, What, Spec, Evidence, Touches and acceptance criteria, the one source of what a part must do. A part already holding a plan (HODOS-5) follows it. A defect found while building is fixed here, never split into a new task. One feature, one commit; independent parts run as parallel agents in worktrees.
Done: ./gradlew gate --rerun-tasks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Every acceptance criterion of every part holds
- [ ] #2 ./gradlew gate --rerun-tasks exits 0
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Owner questions from HODOS-7, each with its recommendation, taken unless the owner answers otherwise:
- Must a mention or node pattern hold an id group? Recommended: yes, a node without an id cannot be referenced.
- Must in: name a declared file id? Recommended: yes, an undeclared one is a typo the loader should name.
- Ship slf4j-nop so the schema validator stops warning on stderr? Recommended: yes, runtime only, in adapter.
<!-- SECTION:NOTES:END -->
