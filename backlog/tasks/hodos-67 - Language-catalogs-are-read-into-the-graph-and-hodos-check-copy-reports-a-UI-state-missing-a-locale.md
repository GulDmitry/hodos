---
id: HODOS-67
title: >-
  Language catalogs are read into the graph and hodos check copy reports a UI state missing a locale
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-63
priority: low
ordinal: 67000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a state with no text in one language reaches a user as a raw key.
What: an adapter for JSON and properties catalogs emitting copy-key nodes per locale; UI-state nodes from a declared route inventory; a CopyGate in check.
Spec: openspec/specs/consistency/spec.md#Every UI state has its text in every locale
Evidence: docs/research/consistency.md, First 15 hard checks 14 and Graph model (a declared route inventory, unverified)
Touches: adapter/src/main/java/dev/hodos/adapter/i18n/, check/src/main/java/dev/hodos/check/
Done: ./gradlew :adapter:test :check:test --tests '*Copy*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the locales are `en` and `de` and a state has a key only in `en` THEN the finding names the state and `de`
- [ ] #2 WHEN a state has a key in every configured locale THEN nothing is reported
- [ ] #3 WHEN a catalog holds a key no state uses THEN nothing is reported by this gate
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
