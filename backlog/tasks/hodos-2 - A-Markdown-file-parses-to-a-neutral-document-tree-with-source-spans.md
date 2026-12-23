---
id: HODOS-2
title: >-
  A Markdown file parses to a neutral document tree with source spans
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - graph
dependencies:
  - HODOS-1
priority: high
ordinal: 2000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a profile selects headings, rows and cells, so they must exist as a tree that names no format before any rule runs.
What: in core a DocumentTree of blocks, headings, tables, rows, cells, list items, fenced blocks and inline text, each with its span; in adapter/markdown its builder over commonmark-java with the tables extension; a first-line comment kept as the header.
Spec: openspec/specs/graph/spec.md#A file is parsed to a neutral document tree
Evidence: docs/research/format-profiles.md, Profile design (pipeline) and Libraries (commonmark-java 0.33.0 source spans, confirmed); whether a first-line comment arrives as an HTML block is unverified and this task's test settles it
Touches: core/src/main/java/dev/hodos/core/tree/, adapter/src/main/java/dev/hodos/adapter/markdown/
Done: ./gradlew :adapter:test --tests '*DocumentTree*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a file holds a first-line comment, numbered headings and a pipe table THEN the header, each heading, each row and each cell hold their line spans
- [ ] #2 WHEN a table cell holds inline code and a link THEN the cell keeps both as inline nodes with their spans
- [ ] #3 WHEN a fenced block holds a pipe table THEN the tree holds one fenced block and no table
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
