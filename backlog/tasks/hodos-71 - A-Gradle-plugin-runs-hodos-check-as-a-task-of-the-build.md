---
id: HODOS-71
title: >-
  A Gradle plugin runs hodos check as a task of the build
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - ship
dependencies:
  - HODOS-19
priority: low
ordinal: 71000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a JVM project gates in Gradle; a plugin makes hodos one line of its build.
What: a plugin module applying a hodosCheck task wired into check, configured by the same hodos.yml, with TestKit tests.
Spec: openspec/specs/check/spec.md#Findings are reported for a human and as JSON
Evidence: unmeasured: adoption; jagt's build is the first consumer and its seeded-breakage parity is the proof
Touches: gradle-plugin/, settings.gradle
Done: ./gradlew :gradle-plugin:test
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a build applies the plugin and its tree holds a finding THEN `check` fails printing it
- [ ] #2 WHEN the tree is unchanged THEN the task is up to date on the second run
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
