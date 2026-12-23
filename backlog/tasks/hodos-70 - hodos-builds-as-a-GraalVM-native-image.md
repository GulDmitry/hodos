---
id: HODOS-70
title: >-
  hodos builds as a GraalVM native image
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - ship
dependencies:
  - HODOS-18
priority: low
ordinal: 70000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a gate that starts in milliseconds and needs no JVM is one a team adds to every CI job.
What: a nativeCompile task for cli with picocli's annotation processor, reachability metadata for the YAML, schema and regex libraries, a smoke test of the binary over the fixtures, and a CI job building it on Linux.
Spec: docs/decisions/0007-the-cli-ships-on-the-jvm-first.md
Evidence: unmeasured: start time and size of the binary against the JVM distribution, recorded by this task
Touches: cli/build.gradle, build-logic/, .github/workflows/ci.yml, ARCHITECTURE.md
Done: ./gradlew :cli:nativeCompile :cli:nativeSmokeTest
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the binary runs `check` over the fixtures THEN its output and exit code equal the JVM distribution's
- [ ] #2 WHEN the binary loads the `openspec` profile THEN no reflection or resource is missing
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
