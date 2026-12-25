---
id: HODOS-90
title: >-
  An application gets an agent pack: task cards bound to its operations and
  routes, effect guards, checked against drift and measured on task success
status: To Do
assignee: []
created_date: '2026-12-25T10:17:00Z'
updated_date: '2026-12-25T10:21:00Z'
labels:
  - pack
dependencies: []
priority: high
ordinal: 850
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A spec for developers says how an application is built; an agent pack says what a user or a tester can do in it: a task index, task cards (role, preconditions, steps bound to real API operations or UI routes, the expected result, pre- and postconditions per step), the states a business object passes, effect classes (read, write, outward, irreversible) and a glossary. hodos builds it from what it already reads (OpenAPI, routes, schema, catalogs, specs, wiki pages), serves it over MCP and files, fails a gate when the application drifts from it, and measures it by task success. Evidence: docs/research/agent-packs.md. In the first iteration, before the release.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 hodos pack writes a task index and task cards for a tree whose profile reads its operations and routes, each step naming a node the graph holds
- [ ] #2 a pack gate fails when a card names an operation, route or state the application no longer holds
- [ ] #3 each step carries an effect class derived from its operation, and an outward or irreversible step is marked for human confirmation
- [ ] #4 the pack is served over MCP beside the spec tools and as plain files
- [ ] #5 task success with the pack against without it, at an equal token budget, is measured on a public app and on a private app by a local model or Claude only, the private result kept local and published as aggregates only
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided (owner): the working terms are "spec index" (today's flat index: how the application is built, for developers and coding agents) and "app index" (this task: what a user or tester can do, API first, UI as fallback).
<!-- SECTION:NOTES:END -->
