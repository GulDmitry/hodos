---
id: HODOS-4
title: >-
  An explicit HTML anchor counts as an anchor of its page
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - graph
dependencies:
  - HODOS-3
priority: medium
ordinal: 4000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a page may name an anchor with an a or id attribute, and a link to it is reported as broken today.
What: the Markdown builder adds the id and name attributes of inline and block HTML to the document's anchors.
Spec: openspec/specs/check/spec.md#Every anchor reaches a heading
Evidence: unmeasured: how often real trees use explicit anchors; counted in the first check measurement (HODOS-30)
Touches: adapter/src/main/java/dev/hodos/adapter/markdown/, openspec/specs/check/spec.md
Done: ./gradlew :adapter:test --tests '*Anchor*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a page holds an element with the id `install` and another page links `#install` on it THEN nothing is reported
- [ ] #2 WHEN the id stands inside a fenced block THEN it is no anchor and the link is reported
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
