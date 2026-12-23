---
id: HODOS-36
title: >-
  hodos open returns one node verbatim and hodos neighbours lists what one edge reaches
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - index
dependencies:
  - HODOS-31
priority: high
ordinal: 36000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: precision is the weak axis of agents: a verb returning a page for a requirement feeds the model its distractors.
What: open returns a node's own source text by span, a requirement with its scenarios; neighbours lists nodes one edge away with kind and direction, sorted, with an edge filter.
Spec: openspec/specs/index/spec.md#Open returns one node verbatim
Evidence: docs/research/retrieval.md, Evidence (ContextBench arXiv 2602.05892: line precision 0.20 to 0.32) and Protocol surface
Touches: core/src/main/java/dev/hodos/core/index/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :cli:test --tests '*OpenCommand*' --tests '*NeighboursCommand*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `open` gets a requirement's canonical id THEN the answer is that requirement and its scenarios as written and no other requirement's text
- [ ] #2 WHEN `open` gets an id no node carries THEN the exit code is 2 and standard error names the id
- [ ] #3 WHEN `neighbours` gets an id and `--edge governs` THEN it lists the nodes that edge kind reaches and nothing else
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
