---
id: HODOS-87
title: >-
  A spec from any source is served over MCP: five read tools with instructions,
  HTTP beside stdio, git sources, older clients, and a checked change proposal
status: To Do
assignee: []
created_date: '2026-12-24T08:25:00Z'
labels:
  - mcp
dependencies:
  - HODOS-83
priority: low
ordinal: 450
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: an agent working on code reaches the spec it implements through one server, with the fewest tokens and hops (docs/research/mcp-surface.md).
What: read tools spec_index (the flat index, new), spec_route (with its top requirement ids), spec_search, spec_open (one to five ids), spec_neighbours, each with a description, parameter descriptions, enums and required marks, plus server instructions whose first 512 characters stand alone; an opt-in spec_check; one endpoint per tree over stdio and Streamable HTTP (localhost and a bearer token; OAuth through a gateway); a source named as a folder or a git URL and ref, rebuilt on a signal, never a timer; clients of the older protocol era served the same tools. Write-back stage A: the server writes nothing, the agent writes an OpenSpec change folder and spec_check judges it.
Decided: tool names stay the CLI verbs until the nav naming experiment says otherwise; stage B (a change_propose tool writing a branch) only by a new decision record the owner approves; hodos is not published to any MCP registry: users clone the repository and run the server locally; advise stays CLI-only.
Experiments (nav arms): tool names, descriptions, caps, a mixed raw-files-plus-tools arm (are the tools called at all), hops with spec_index, a tree argument against an endpoint per tree; compatibility and stage A as fixtures.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 tools/list gives the five read tools in fixed order, each with a description, parameter descriptions and required marks, and initialize returns server instructions
- [ ] #2 spec_index returns the flat index under its cap, and spec_open with three ids returns the three nodes verbatim
- [ ] #3 A server started on a git URL and ref answers spec_search from that revision, and after a rebuild signal from the new one
- [ ] #4 The same tools answer over stdio and over HTTP; an HTTP request without the bearer token is refused
- [ ] #5 spec_check over a change folder with a broken link returns that one finding; no tool writes a file
- [ ] #6 Each nav experiment named in the description is recorded in docs/measurements.md with its paired difference and error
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
