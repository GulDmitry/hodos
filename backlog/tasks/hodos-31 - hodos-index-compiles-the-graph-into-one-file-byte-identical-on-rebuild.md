---
id: HODOS-31
title: >-
  hodos index compiles the graph into one file, byte-identical on rebuild
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-16
priority: high
ordinal: 31000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: every verb and the MCP server answer from one compiled structure, and a diff of it must mean the specification changed.
What: a command writing `.hodos/index.json`: nodes, edges, terms, routes and meta with schema version, profile hash and source hashes, every list sorted, no time or host; a verb rebuilds when a source hash differs.
Spec: openspec/specs/index/spec.md#The index is compiled from the graph and is byte-identical on rebuild
Evidence: docs/research/retrieval.md, Compiled structure; docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md
Touches: core/src/main/java/dev/hodos/core/index/, adapter/src/main/java/dev/hodos/adapter/index/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :cli:test --tests '*IndexCommand*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `hodos index` runs twice over an unchanged tree THEN both files are equal byte for byte
- [ ] #2 WHEN the same tree is indexed under another working directory THEN the file is the same
- [ ] #3 WHEN a spec file changes after the index was written and a verb runs THEN the verb answers from a rebuilt index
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
