---
id: HODOS-18
title: >-
  hodos check runs every gate and reports for a human or as JSON
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - check
dependencies:
  - HODOS-16
priority: high
ordinal: 18000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: CI needs one command and one machine-readable result, and a gate must run outside the agent it gates.
What: hodos check with no gate runs every Gate over the graph; a report kind in cli with a human and a JSON renderer; a finding names its gate, path, line and message; the exit codes of one gate.
Spec: openspec/specs/check/spec.md#Findings are reported for a human and as JSON
Evidence: docs/research/consistency.md, Evidence (arXiv 2611.05094: an orchestrator judging its own checks is the weak point) and Tasks 3
Touches: cli/src/main/java/dev/hodos/cli/, core/src/main/java/dev/hodos/core/gate/
Done: ./gradlew :cli:test --tests '*CheckCommand*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `hodos check` runs over a tree with one broken link and one orphan document THEN both findings are printed and the exit code is 1
- [ ] #2 WHEN `--format json` is given THEN standard output is one JSON document whose `findings` hold `gate`, `path`, `line` and `message`
- [ ] #3 WHEN a gate needs a fact the profile does not give THEN it reports nothing and standard error says so once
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
