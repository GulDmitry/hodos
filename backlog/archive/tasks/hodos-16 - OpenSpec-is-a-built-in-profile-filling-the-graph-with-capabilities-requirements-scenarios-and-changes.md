---
id: HODOS-16
title: >-
  OpenSpec is a built-in profile filling the graph with capabilities, requirements, scenarios and changes
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - profile
dependencies:
  - HODOS-15
priority: high
ordinal: 16000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the shape, index, size and retrieval features all need requirements and scenarios, and no ring but adapter may know OpenSpec's headings.
What: the profile `openspec` as a resource with its fixtures; at most three hooks, for the scenario clauses and the change deltas; requirement ids as capability plus title slug.
Spec: openspec/specs/profile/spec.md#OpenSpec is a built-in profile
Evidence: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md; docs/research/retrieval.md, Protocol surface (OpenSpec has no stable id, link check or search); which rules `openspec validate --strict` already holds is unverified and listed by this task
Touches: adapter/src/main/resources/profiles/openspec/, adapter/src/main/java/dev/hodos/adapter/openspec/, ARCHITECTURE.md
Done: ./gradlew :cli:installDist && cli/build/install/hodos/bin/hodos profile test openspec
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a spec holds two requirements with three scenarios THEN the graph holds its capability, two requirements and three scenarios with their heading paths
- [ ] #2 WHEN a scenario holds WHEN and THEN lines THEN the scenario node carries each clause
- [ ] #3 WHEN an archived change modified one requirement and added another THEN one change node points at both
- [ ] #4 WHEN the profile is loaded THEN it lists three hooks at most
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
