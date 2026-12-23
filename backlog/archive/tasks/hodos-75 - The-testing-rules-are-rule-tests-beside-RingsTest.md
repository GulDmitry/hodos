---
id: HODOS-75
title: >-
  The testing rules are rule tests beside RingsTest
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: high
ordinal: 4200
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: docs/rules/testing.md states five conventions no check refuses, and what no check refuses arrives sooner or later (0002).
What: ArchUnit or file-scanner rule tests in cli/src/test/java/dev/hodos/rules/, beside RingsTest, over every module and source set: a test with no assertion; a non-private constructor production never calls (a record exempt); a method in a test class that is neither a test nor part of a shared builder, fake or scanner; a unit test class not named after a main class of its package; a sleep, timeout, thread or executor in a test. Each rule's line in testing.md names its test.
Spec: docs/decisions/0002-the-linter-stack.md (ArchUnit rule tests); the conventions are docs/rules/testing.md
Evidence: jagt runs each as a fitness row at max 0; unmeasured for hodos: today's count per rule, recorded when the tests land
Source: jagt orchestrator-backend/fitness.yml rows constructors-called-from-main, test-helper-methods, test-naming, timing-in-tests; jagt orchestrator-backend/fitness/core/src/main/resources/defaults.yml row assertionless-tests; their classes under jagt orchestrator-backend/src/test/java/technical/maintainability/
Touches: cli/src/test/java/dev/hodos/rules/, docs/rules/testing.md
Done: ./gradlew :cli:test --tests 'dev.hodos.rules.*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a test method calls no assertion THEN the rule test fails naming the method
- [ ] #2 WHEN a non-private constructor is called only from tests THEN the rule test fails naming the constructor
- [ ] #3 WHEN a test class holds a private helper method THEN the rule test fails naming it, and a Test<Thing>Builder, a fake or CodeBase is not reported
- [ ] #4 WHEN a unit test class is named after no main class of its package THEN the rule test fails naming the class
- [ ] #5 WHEN a test calls Thread.sleep, carries @Timeout or starts a thread or executor THEN the rule test fails naming the line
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
