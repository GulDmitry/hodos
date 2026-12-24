---
id: HODOS-88
title: 'Last: the refresh, then the first minor release'
status: To Do
assignee: []
created_date: '2026-12-24T09:38:00Z'
labels:
  - release
dependencies:
  - HODOS-83
  - HODOS-84
  - HODOS-85
  - HODOS-86
  - HODOS-87
priority: low
ordinal: 900
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: before the first release, hodos is read against the world and itself once, by its own procedure.
What: the refresh of docs/refresh.md, every gate in order (quality baseline, architecture review, peers and ideas, improvements included); every red and defect fixed inside it, every idea a task placed before this one or dropped with its why; then the first minor release 0.1.0: version, changelog, the native image and the distribution built and verified, the tag and the GitHub release prepared.
Decided: this task runs after every other task. The owner ordered the release; the push of the tag and the publication of the GitHub release are still confirmed with the owner at that moment, as every push is.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 The refresh entry in docs/measurements.md names each gate's line and what each finding became; ./gradlew gate --rerun-tasks exits 0
- [ ] #2 Version 0.1.0 builds its distribution and native image, and both run hodos --version and hodos check over hodos's own tree with exit 0
- [ ] #3 The tag v0.1.0 and its GitHub release with its assets exist, published after the owner's confirmation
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
