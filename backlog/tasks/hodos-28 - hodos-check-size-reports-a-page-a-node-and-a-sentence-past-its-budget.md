---
id: HODOS-28
title: >-
  hodos check size reports a page, a node and a sentence past its budget
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-6
  - HODOS-18
priority: medium
ordinal: 28000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a small model reads what fits; a page or a table row past its budget is cut off or skipped.
What: a SizeGate in check with three budgets from the configuration, each with a default; a finding names the measured value and the budget.
Spec: openspec/specs/check/spec.md#Pages, requirements and sentences stay within their budgets
Evidence: docs/research/retrieval.md, Evidence (Anthropic skills best practices: a body under 500 lines; Chroma: reliability falls with length); the default numbers are unmeasured and HODOS-49 settles them
Touches: check/src/main/java/dev/hodos/check/, cli/src/main/java/dev/hodos/cli/
Done: ./gradlew :check:test --tests '*SizeGate*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the page budget is 200 lines and a spec holds 231 THEN the finding names the spec, 231 and 200
- [ ] #2 WHEN a requirement row holds more characters than the node budget THEN the finding names the requirement, the measured value and the budget
- [ ] #3 WHEN a sentence passes the word budget inside a fenced block THEN nothing is reported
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
