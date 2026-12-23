---
id: HODOS-80
title: >-
  Tests run in parallel, isolated by construction
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: medium
ordinal: 4700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a suite run one test at a time hides shared state until a second caller arrives, and grows slower with every test.
What: JUnit runs methods and classes concurrently by default (junit-platform.properties in every module's tests); a rule test refuses @ResourceLock, @Isolated, @Execution(SAME_THREAD) and @BeforeAll; every file is under a @TempDir. A test that cannot run in parallel is rewritten or deleted; an exception names its reason at its site. The suite's time before and after goes in docs/measurements.md.
Spec: docs/decisions/0002-the-linter-stack.md, amended; the rule's home is docs/rules/testing.md
Evidence: unmeasured for hodos: the suite time before and after, recorded by this task
Source: jagt docs/rules/testing.md, Bare binary names, and a concurrent unit suite
Touches: */src/test/resources/junit-platform.properties, cli/src/test/java/dev/hodos/rules/, docs/rules/testing.md, docs/measurements.md
Done: ./gradlew gate --rerun-tasks
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the suite runs THEN methods and classes run concurrently in every module
- [ ] #2 WHEN a test class carries @ResourceLock, @Isolated, @Execution(SAME_THREAD) or @BeforeAll THEN the rule test fails naming the class
- [ ] #3 WHEN a test writes a file outside its @TempDir THEN a rule test fails naming the test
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
