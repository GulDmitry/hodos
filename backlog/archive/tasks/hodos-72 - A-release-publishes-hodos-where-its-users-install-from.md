---
id: HODOS-72
title: >-
  A release publishes hodos where its users install from
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - ship
dependencies:
  - HODOS-70
priority: low
ordinal: 72000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: install from source is a barrier for everyone who is not a contributor.
What: a release workflow on a tag: the distribution and the native binaries as release assets with checksums and provenance, the SBOM attached and scanned by osv-scanner, a known vulnerability stopping the build. Maven Central and a package manager are owner questions before the first code.
Spec: docs/decisions/0007-the-cli-ships-on-the-jvm-first.md
Evidence: unmeasured: nothing to measure; the supply-chain steps follow the build's existing locks and verification
Touches: .github/workflows/, README.md, CONTRIBUTING.md
Done: ./gradlew gate
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a tag is pushed THEN the release holds the distribution, each binary, their checksums, provenance and the SBOM
- [ ] #2 WHEN the gate is red on the tagged commit THEN nothing is published
- [ ] #3 WHEN osv-scanner finds a known vulnerability in a component of the SBOM THEN the build fails naming the component, its version and the advisory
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
