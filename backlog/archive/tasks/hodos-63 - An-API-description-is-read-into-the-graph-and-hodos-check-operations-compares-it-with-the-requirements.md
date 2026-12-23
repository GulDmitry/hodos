---
id: HODOS-63
title: >-
  An API description is read into the graph and hodos check operations compares it with the requirements
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-20
priority: medium
ordinal: 63000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the specification and the contract are written by different hands and drift without either file changing.
What: the layer-adapter kind in core; an OpenAPI adapter over the standard parser emitting operation nodes and their schemas' fields; an OperationsGate in check for an operation no requirement specifies and a named operation no contract holds.
Spec: openspec/specs/consistency/spec.md#Every operation is specified and every named operation exists
Evidence: docs/research/consistency.md, First 15 hard checks 10, Graph model (ArtifactAdapter; swagger-parser unverified) and Evidence (single-layer linters join no requirement text; arXiv 2608.25202 unverified: specs and code diverge)
Touches: core/src/main/java/dev/hodos/core/port/, adapter/src/main/java/dev/hodos/adapter/openapi/, check/src/main/java/dev/hodos/check/, ARCHITECTURE.md
Done: ./gradlew :adapter:test :check:test --tests '*Operation*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN an API description declares an operation THEN the graph gains one operation node with its span and no finding
- [ ] #2 WHEN the contract holds an operation no requirement specifies THEN the finding names the contract file and the operation
- [ ] #3 WHEN a requirement names an operation no contract holds THEN the finding names the requirement and the operation
- [ ] #4 WHEN the description does not parse THEN the adapter gives a parse diagnostic and the run exits 2 naming the file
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
