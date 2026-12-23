---
id: HODOS-83
title: 'Later: nav, advise, cross-layer checks and release'
status: To Do
assignee: []
created_date: '2026-12-23T13:50:00Z'
updated_date: '2026-12-23T13:50:00Z'
labels:
  - nav
dependencies:
  - HODOS-82
priority: low
ordinal: 300
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: these rest on the first implementation and on measurements it enables; not started until the owner says so.
Parts: HODOS-41 to HODOS-73.
Parts are the archived tasks under backlog/archive/tasks; each keeps its Why, What, Spec, Evidence, Touches and acceptance criteria, the one source of what a part must do. A part already holding a plan (HODOS-5) follows it. A defect found while building is fixed here, never split into a new task. One feature, one commit; independent parts run as parallel agents in worktrees.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Every acceptance criterion of every part holds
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
