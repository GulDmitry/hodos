---
id: HODOS-40
title: >-
  hodos mcp serves route, search, open and neighbours as read-only tools
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - mcp
dependencies:
  - HODOS-37
  - HODOS-38
priority: high
ordinal: 40000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: an agent reaches a specification through its tools, and a second implementation of the verbs would drift from the first.
What: a stateless server of the MCP revision 2026-07-28 over the four verbs, the tools listed in one fixed order, each result the command's own; the protocol's standard Java library if it speaks that revision.
Spec: openspec/specs/index/spec.md#The MCP server serves the same four verbs
Evidence: docs/research/retrieval.md, Protocol surface (2026-07-28: stateless, server/discover, deterministic tool order; resources have no search); docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md
Touches: adapter/src/main/java/dev/hodos/adapter/mcp/, cli/src/main/java/dev/hodos/cli/, gradle/libs.versions.toml, README.md
Done: ./gradlew :cli:test --tests '*Mcp*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a client sends `server/discover`, then `tools/list` THEN discovery names the tools capability and the list holds exactly four tools in the order route, search, open, neighbours
- [ ] #2 WHEN the tool `open` and the command `hodos open` get the same id THEN both return the same text
- [ ] #3 WHEN a result passes the cap THEN it is cut and carries a continuation id
- [ ] #4 WHEN a client calls a tool the server does not list THEN the answer is the protocol's error naming the tool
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
