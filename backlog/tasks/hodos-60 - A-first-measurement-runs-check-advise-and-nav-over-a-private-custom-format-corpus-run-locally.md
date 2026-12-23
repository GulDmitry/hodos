---
id: HODOS-60
title: >-
  A first measurement runs check, advise and nav over a private custom-format corpus, run locally
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - custom-format
  - measurement
dependencies:
  - HODOS-44
  - HODOS-56
  - HODOS-58
priority: medium
ordinal: 60000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the synthetic fixture proves the mechanism; only a real tree of that size shows whether the findings and the advice are right.
What: a profile for a private custom-format corpus kept in a git-ignored folder with its cases and transcripts; check and advise over it, nav with a local model only; the tracked report under docs/measurements/ holds totals alone: findings per gate, judged precision of a sample, recommendations per kind, recall, precision, tokens and hops per arm. The corpus is named only "a private custom-format corpus, run locally". Each gap in the profile language becomes a task.
Spec: openspec/specs/nav/spec.md#A private corpus stays on the machine
Evidence: unmeasured: this task is the measurement; its gold is drafted locally and never published
Touches: docs/measurements/, the backlog
Done: ./gradlew :cli:checkOwnLinks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the measurement is done THEN the tracked report holds totals only: no case, id, path, name or sentence of the corpus
- [ ] #2 WHEN the configured model is not marked local THEN the run exits 2 and no model is called
- [ ] #3 WHEN the profile needs a fourth hook or leaves an unmatched-structure finding THEN a task names the gap before the report lands
- [ ] #4 WHEN a sampled finding or recommendation is judged wrong THEN a task names it before the report lands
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
