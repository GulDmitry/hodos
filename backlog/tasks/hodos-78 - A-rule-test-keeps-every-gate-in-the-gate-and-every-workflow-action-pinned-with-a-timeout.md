---
id: HODOS-78
title: >-
  A rule test keeps every gate in the gate and every workflow action pinned with
  a timeout
status: To Do
assignee: []
created_date: '2026-12-23 12:38'
labels:
  - build
dependencies: []
priority: medium
ordinal: 4500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a verification task left out of gate passes locally and is never run in CI; an action on a moving tag or a job with no timeout changes or hangs CI unseen.
What: rule tests in cli/src/test/java/dev/hodos/rules/: every verification task of every project is reached from gate; every uses: in .github/workflows/ names a full commit SHA with its version as a comment; every job holds timeout-minutes. The workflows are read by a YAML library, never by a pattern of our own.
Spec: docs/decisions/0002-the-linter-stack.md (every check in the chain is pinned by a test)
Evidence: unmeasured for hodos; jagt pins the same three
Source: jagt orchestrator-backend/src/test/java/dev/jagt/orchestrator/QualityGatesTest.java, PinningTest.java (WorkflowAndImagePins), CiWorkflowTest.java (RetryAndTimeBudget)
Touches: cli/src/test/java/dev/hodos/rules/, .github/workflows/, gradle/libs.versions.toml
Done: ./gradlew :cli:test --tests 'dev.hodos.rules.*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a project registers a verification task that gate does not reach THEN the rule test fails naming the task
- [ ] #2 WHEN a workflow step uses an action by tag or branch THEN the rule test fails naming the workflow and the step
- [ ] #3 WHEN a workflow job has no timeout-minutes THEN the rule test fails naming the job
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
