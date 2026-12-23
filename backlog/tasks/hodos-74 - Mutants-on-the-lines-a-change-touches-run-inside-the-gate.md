---
id: HODOS-74
title: >-
  Mutants on the lines a change touches run inside the gate
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: high
ordinal: 4100
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: PIT runs only on request today, so a line no test really pins lands whenever nobody asks for it, and CI never asks.
What: a pitestDiff task mutates only the main classes changed against a base (default HEAD, the working tree included; in CI the merge base with main) and lists each survivor standing on a changed line; gate depends on it, so CI runs it. The changed lines come from git, the mutation from PIT; no threshold. How an equivalent mutant passes CI (a commit trailer or a register row) is the owner's question before the first code.
Spec: docs/decisions/0002-the-linter-stack.md, amended: PIT moves from on request to the gate, on the diff
Evidence: jagt runs it on every test (its decisions 0125, 0127, 0151); unmeasured for hodos: the gate's added minutes, recorded in docs/measurements.md
Source: jagt docs/rules/testing.md, Every test ends in pitestDiff; jagt orchestrator-backend/build-logic/src/main/groovy/jagt.pitest.gradle, the pitestDiff and pitestDiffSurvivors tasks
Touches: build-logic/src/main/groovy/hodos.conventions.gradle, build-logic/src/main/groovy/hodos.root.gradle, .github/workflows/ci.yml, docs/rules/testing.md, docs/decisions/0002-the-linter-stack.md
Done: ./gradlew gate
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a changed main line carries a surviving mutant THEN ./gradlew gate fails naming its class, line and mutator
- [ ] #2 WHEN a survivor stands on a line the change did not touch THEN nothing is reported for it
- [ ] #3 WHEN no main line changed against the base THEN pitestDiff mutates nothing and passes
- [ ] #4 WHEN CI runs the gate on a pull request THEN the base is the merge base with main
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
