---
id: HODOS-81
title: >-
  Infrastructure first: the tree, mutants in the gate, rule tests, postmortems,
  duplication, pinned workflows, flaky and parallel tests
status: To Do
assignee: []
created_date: '2026-12-23T13:50:00Z'
labels:
  - build
dependencies: []
priority: high
ordinal: 100
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the build, its checks and its test rules settle before feature code, so feature work never reopens them.
Parts: HODOS-5, HODOS-74, HODOS-75, HODOS-76, HODOS-77, HODOS-78, HODOS-79, HODOS-80.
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
