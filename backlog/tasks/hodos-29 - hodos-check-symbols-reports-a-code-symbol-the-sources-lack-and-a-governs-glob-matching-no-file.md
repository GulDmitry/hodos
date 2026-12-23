---
id: HODOS-29
title: >-
  hodos check symbols reports a code symbol the sources lack and a governs glob matching no file
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
  - HODOS-18
priority: medium
ordinal: 29000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a requirement naming a renamed class sends an agent to code that is not there, and routing by path needs globs that match.
What: a symbol port in core answered by adapter/java from the configured source roots; code-symbol nodes and governs edges in the graph; a SymbolsGate in check.
Spec: openspec/specs/check/spec.md#Every code symbol a spec names exists
Evidence: docs/research/retrieval.md, Tasks 12 and Evidence (arXiv 2602.11988, seen in excerpts only: named tools and symbols get used)
Touches: core/src/main/java/dev/hodos/core/port/, adapter/src/main/java/dev/hodos/adapter/java/, check/src/main/java/dev/hodos/check/
Done: ./gradlew :check:test :adapter:test --tests '*Symbol*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a requirement names a class no source root holds THEN the finding names the requirement and the symbol
- [ ] #2 WHEN a backticked word is a command or a path THEN nothing is reported
- [ ] #3 WHEN a capability's governs glob matches no file THEN the finding names the capability and the glob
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
