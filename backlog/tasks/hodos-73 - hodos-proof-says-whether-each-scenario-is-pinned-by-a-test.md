---
id: HODOS-73
title: >-
  hodos proof says whether each scenario is pinned by a test
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - proof
dependencies:
  - HODOS-44
priority: low
ordinal: 73000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a scenario no test would notice breaking is a promise nobody keeps.
What: a model writes a code mutant that breaks exactly one scenario; the tests run; the verdict per scenario is pinned, mislinked, unpinned or inconclusive; accepted mutants are stored in the repository. Needs its own spec and decision first, so it starts with a question to the owner.
Spec: docs/decisions/0004-model-calls-go-through-a-port.md
Evidence: docs/research/consistency.md, Evidence (arXiv 2206.04462: hand-kept requirement-to-test links are absent in practice); the verdicts' precision is unmeasured and needs its own labelled sample
Touches: openspec/specs/, docs/decisions/
Done: openspec validate --all --strict
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a scenario's mutant survives every test THEN the verdict is unpinned
- [ ] #2 WHEN the mutant is killed only by a test tagged for another scenario THEN the verdict is mislinked
- [ ] #3 WHEN the model writes a mutant that does not compile THEN the verdict is inconclusive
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
