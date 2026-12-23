---
id: HODOS-77
title: >-
  Duplicated code and a class no test reaches into fail the build
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: medium
ordinal: 4400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a fact copied into two places drifts, and a class whose branches no test reaches passes the module's 0.80 line floor unseen.
What: PMD's copy-paste detector (CPD) over every module and source set, tests included, through its standard Gradle wiring, fails on a duplicate past the token floor; JaCoCo's CLASS rule fails a class with a branch and no branch covered. Decision 0002 is amended to name both.
Spec: docs/decisions/0002-the-linter-stack.md, amended
Evidence: unmeasured: the token floor; it starts at jagt's 74 tokens and today's duplicates are counted when the check lands, recorded in docs/measurements.md
Source: jagt orchestrator-backend/fitness/core/src/main/resources/defaults.yml row duplication; jagt docs/rules/testing.md, test fails a class with a branch no test reaches
Touches: build-logic/src/main/groovy/hodos.conventions.gradle, gradle/libs.versions.toml, gradle/linters.tsv, docs/decisions/0002-the-linter-stack.md, cli/src/test/java/dev/hodos/rules/CheckScopeTest.java
Done: ./gradlew gate
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two source files share a block past the token floor THEN ./gradlew gate fails naming both files and lines
- [ ] #2 WHEN a duplicate sits in a test source set THEN it is reported as in main
- [ ] #3 WHEN a class has a branch and no test reaches any of its branches THEN the module's check fails naming the class
- [ ] #4 WHEN a source set lacks CPD THEN CheckScopeTest fails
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
