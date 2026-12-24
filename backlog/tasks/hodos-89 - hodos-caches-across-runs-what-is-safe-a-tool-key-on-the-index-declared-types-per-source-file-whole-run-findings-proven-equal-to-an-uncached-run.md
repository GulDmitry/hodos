---
id: HODOS-89
title: >-
  hodos caches across runs what is safe: a tool key on the index, declared types
  per source file, whole-run findings, proven equal to an uncached run
status: To Do
assignee: []
created_date: '2026-12-24T10:44:00Z'
labels:
  - cache
dependencies:
  - HODOS-83
priority: low
ordinal: 470
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a repeated run on a mostly unchanged tree should be fast for the CLI, the MCP server and the Gradle plugin, while a gate stays deterministic (docs/research/caching.md).
What: a tool key (a hash of hodos's own classes) in the index meta and an atomic rename when the index is written; declared types cached per source file, keyed by path and text hash; whole-run findings and advice keyed by the tool key, configuration, profile and every path with its hash; one cache per tree in a git-ignored .hodos/cache/, two runs kept; a --no-cache flag. Never cached: anything derived from the clock, a model turn, leaks findings, modification times, absolute paths, a release run.
Decided: the per-run in-memory graph (one graph and one read per file per run) is built in HODOS-83, measured 6.6 to 2.1 s of gate time on hodos and 23.5 to 3.7 s on jagt's OpenSpec tree.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 A cached run, a cold run and an uncached run over each stand tree give byte-equal findings and index
- [ ] #2 A jqwik property: after a random edit to a random file, the cached run equals the uncached run
- [ ] #3 A corrupted cache entry and two concurrent runs each give the uncached result and no crash
- [ ] #4 An index written by another hodos build is reported stale by its tool key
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
