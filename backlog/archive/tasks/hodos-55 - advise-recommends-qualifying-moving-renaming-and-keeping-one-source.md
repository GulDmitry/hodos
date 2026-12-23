---
id: HODOS-55
title: >-
  advise recommends qualifying, moving, renaming and keeping one source
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - advise
dependencies:
  - HODOS-13
  - HODOS-20
  - HODOS-26
  - HODOS-53
priority: medium
ordinal: 55000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: ambiguous references, split id ranges, colliding names and hand-copied facts are each many findings with one cause.
What: four recommenders: qualify-reference where a short id resolves only by scope while another scope declares it; move-to-owner from range-owner findings; rename-collision and declare-local-scope from one name on two kinds and ids never mentioned across files; one-source from duplicate index tables, terms defined in several files and columns restating a graph fact.
Spec: openspec/specs/advise/spec.md#A fact kept in several places is advised to keep one source
Evidence: docs/research/format-profiles.md, Name resolution and Prior art (Backstage full references); docs/research/consistency.md, Consequences (terminology drift and duplicates in the harm order); the effect on navigation is unmeasured and HODOS-56 settles it
Touches: advise/src/main/java/dev/hodos/advise/
Done: ./gradlew :advise:test --tests '*Recommender*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN two folders declare section 7 and a record mentions the bare number forty times THEN one recommendation names the record, the count and the qualified form
- [ ] #2 WHEN five ids are declared outside the file their range names THEN one recommendation names the five ids and both files
- [ ] #3 WHEN one prefix names two node kinds THEN the recommendation names both declarations
- [ ] #4 WHEN thirty files each declare the same local ids and none mentions another's THEN the recommendation is to declare the prefix private to its file
- [ ] #5 WHEN two pages each hold a table linking the same parts THEN the recommendation names both and the one to generate the other from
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
