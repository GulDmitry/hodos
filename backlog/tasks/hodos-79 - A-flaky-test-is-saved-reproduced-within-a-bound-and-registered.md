---
id: HODOS-79
title: >-
  A flaky test is saved, reproduced within a bound and registered
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: medium
ordinal: 4600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: testing.md says a flaky test is a defect, but not what to do when it does not reproduce, so a flake is re-run until green and forgotten.
What: the procedure in docs/rules/testing.md: the red run's test-results XML saved before any re-run; the test and its subject scanned for flake sources; a bounded reproduction (a Gradle task running one class N times under one timeout, alone and under CPU load); a cause found is fixed as a bug; none found is a row in a tracked register (test, first seen date and sha, failure text, runs done, suspects, last seen, count); a repeat with unchanged files is quarantined and becomes a high bug.
Spec: new requirement in openspec/specs/spec-changes/spec.md: a flaky test is a defect with a bounded reproduction and a register; the procedure's home is docs/rules/testing.md
Evidence: unmeasured for hodos: no flake seen yet; the run counts (50 alone, 20 suite, 25 under load) are jagt's, marked unmeasured here
Source: jagt .claude/skills/flaky-test/SKILL.md, its steps table (local to a jagt checkout)
Touches: docs/rules/testing.md, openspec/specs/spec-changes/spec.md, build-logic/src/main/groovy/hodos.conventions.gradle, backlog/docs/
Done: ./gradlew gate
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the reproduction task runs a class N times THEN it stops at its timeout and reports runs done and failures
- [ ] #2 WHEN a register row lacks one of its columns THEN a rule test fails naming the row
- [ ] #3 WHEN a test listed in the register fails again and its files are unchanged since the row's sha THEN the procedure quarantines it and the register names a high bug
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
