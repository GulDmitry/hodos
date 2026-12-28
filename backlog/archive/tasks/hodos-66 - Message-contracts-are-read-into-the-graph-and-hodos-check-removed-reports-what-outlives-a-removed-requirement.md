---
id: HODOS-66
title: >-
  Message contracts are read into the graph and hodos check removed reports what outlives a removed requirement
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-63
priority: low
ordinal: 66000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a removed requirement whose endpoint or message still ships is behaviour nobody owns.
What: AsyncAPI and protobuf adapters emitting operation and message nodes; a RemovedGate in check over change nodes: an operation, field or copy key still realizing a requirement a change removed.
Spec: openspec/specs/consistency/spec.md#A removed requirement leaves nothing alive
Evidence: docs/research/consistency.md, First 15 hard checks 13 and Graph model (asyncapi parser unverified; buf for protobuf)
Touches: adapter/src/main/java/dev/hodos/adapter/asyncapi/, adapter/src/main/java/dev/hodos/adapter/proto/, check/src/main/java/dev/hodos/check/
Done: ./gradlew :adapter:test :check:test --tests '*Removed*' --tests '*Message*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a message contract declares a channel THEN the graph gains one message node with its span
- [ ] #2 WHEN a change removed the requirement an operation realizes and the contract still holds it THEN the finding names both
- [ ] #3 WHEN the operation is gone too THEN nothing is reported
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
