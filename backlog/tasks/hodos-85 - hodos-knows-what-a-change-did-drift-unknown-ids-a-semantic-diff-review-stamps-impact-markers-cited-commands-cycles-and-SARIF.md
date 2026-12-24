---
id: HODOS-85
title: >-
  hodos knows what a change did: drift, unknown ids, a semantic diff, review
  stamps, impact, markers, cited commands, cycles and SARIF
status: To Do
assignee: []
created_date: '2026-12-24T07:55:00Z'
labels:
  - change
dependencies:
  - HODOS-83
priority: low
ordinal: 500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: peers find what a change broke between spec and code; hodos reads one revision only (docs/research/peer-features.md, items 1 to 5 and 8 to 10).
What: one engine compares the graphs of two revisions by canonical id; on it: drift (a requirement reworded while the code and tests it names stand still, and the reverse), a code mention of a requirement id no spec defines, `hodos diff` (added, removed, changed requirements), review stamps (a link turns suspect when the fingerprint of its target changes), impact (the requirements naming a touched file or symbol). On one revision: unresolved markers (TBD, a clarification tag) as a finding, every cited command or build target exists, no cycle over any edge kind. Output: SARIF beside the human and JSON forms. Requirement smells only as a lint judged by its nav ablation.
Decided: advise never edits a file; a fix stays a recommendation.
Touches: core (the revision pair), adapter (git revisions, SARIF), check, cli; the check and graph specs.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 hodos diff A B lists each requirement added, removed or changed between revisions A and B by its canonical id
- [ ] #2 A requirement whose text changed while the code it names did not gives one drift finding, and the reverse
- [ ] #3 A code mention of an id no spec defines, a TBD marker, a cited command that does not exist and a link cycle each give one finding naming file and id
- [ ] #4 A link whose target's fingerprint changed since its review stamp is reported suspect until restamped
- [ ] #5 hodos check --format sarif gives SARIF 2.1.0 that validates against its schema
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
