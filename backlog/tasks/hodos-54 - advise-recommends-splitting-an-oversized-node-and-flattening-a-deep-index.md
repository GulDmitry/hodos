---
id: HODOS-54
title: >-
  advise recommends splitting an oversized node and flattening a deep index
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - advise
dependencies:
  - HODOS-28
  - HODOS-48
  - HODOS-53
priority: medium
ordinal: 54000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a requirement buried in a long page or three links deep costs a model its context before it reads the first relevant line.
What: two recommenders: split-node from size findings and from requirements `open` cannot return alone, naming where the text divides; flatten-index from the depth of each requirement below the entry page.
Spec: openspec/specs/advise/spec.md#An oversized or unaddressable node is advised to split
Evidence: docs/research/retrieval.md, Evidence (arXiv 2607.17598: one flat level; ContextBench: precision 0.20 to 0.32; Anthropic: references one level deep) for the direction; the thresholds are unmeasured and HODOS-56 settles them
Touches: advise/src/main/java/dev/hodos/advise/
Done: ./gradlew :advise:test --tests '*Split*' --tests '*Flatten*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a page past its budget holds forty decision tables under one heading THEN the recommendation names the page and one anchor per decision
- [ ] #2 WHEN a requirement row passes the node budget THEN the recommendation names the row and the sentences it divides at
- [ ] #3 WHEN a requirement is reached only through three pages from the entry page THEN the recommendation names the chain and a one-level index as the change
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
