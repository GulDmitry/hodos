---
id: HODOS-76
title: >-
  A fix carries its postmortem and a repeated defect class is closed by
  structure
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: high
ordinal: 4300
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a fix names its case today but not why no layer caught it, so the same class of defect returns and is fixed by hand again.
What: a fix's commit (it carries Case) also carries Class (the defect class, a short name), Uncaught (the layer that should have caught it, then why) and Prevents (the rule test, linter row, scenario or type that now keeps it out). A repeat, the same Class in a fix within 14 days, names in Prevents a rule test, a linter row or a type, never a scenario alone. A Gradle task in gate reads the commits since the merge base with main; no git hook. AGENTS.md First priority gains one line: a smell met becomes a check in the same turn; a check red twice changes the brief, not the code. The list of Uncaught layers comes from hodos's own gates, not jagt's.
Spec: openspec/specs/spec-changes/spec.md#A fixed bug names its case, extended
Evidence: unmeasured: how many hodos fixes repeat a class; the check's own count after a month, recorded in docs/measurements.md
Source: jagt docs/defect-investigation.md, the Class, Uncaught and Prevents table and its repeat rule (jagt decision 0308); jagt harness/guards/fix-trailers.sh
Touches: openspec/specs/spec-changes/spec.md, build-logic/src/main/groovy/hodos.root.gradle, AGENTS.md, CONTRIBUTING.md
Done: ./gradlew gate
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a commit carries Case but no Class, Uncaught or Prevents THEN the gate fails naming the commit and the missing trailer
- [ ] #2 WHEN a fix's Class matches a fix of the last 14 days and its Prevents names only a scenario THEN the gate fails asking for a rule test, a linter row or a type
- [ ] #3 WHEN a commit carries no Case THEN no postmortem trailer is asked
- [ ] #4 WHEN Uncaught names a layer outside the spec's list THEN the gate fails naming the list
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
