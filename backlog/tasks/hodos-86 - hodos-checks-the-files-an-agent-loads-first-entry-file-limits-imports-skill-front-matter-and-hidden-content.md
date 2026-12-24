---
id: HODOS-86
title: >-
  hodos checks the files an agent loads first: entry-file limits, imports, skill
  front matter and hidden content
status: To Do
assignee: []
created_date: '2026-12-24T07:55:00Z'
labels:
  - agents
dependencies:
  - HODOS-83
priority: low
ordinal: 600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: AGENTS.md, rules and skill files steer every agent session, and peers lint them (docs/research/peer-features.md, items 6 and 7).
What: entry files are checked against each tool's load limits, their imports resolve, skill front matter holds its keys; invisible characters and instruction-like comments hidden from a reader are findings.
Decided: agnix is called as an external program and its result read as findings, never mirrored in hodos's own code (the industry-standard library first, AGENTS.md); hidden-content detection is hodos's own, as no peer has it as a library.
Touches: adapter (agnix process, result reader), check, the check spec.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 An entry file past its tool's load limit, an import that does not resolve and a skill missing a front-matter key each give one finding, read from agnix
- [ ] #2 An invisible character or an HTML comment holding an instruction in a spec or entry file gives one finding naming file and position
- [ ] #3 Without agnix installed, the agnix gate reports one notice and the rest of the check runs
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
