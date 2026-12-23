---
id: HODOS-68
title: >-
  hodos check rules reports violations of a team's own shapes over the exported graph
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - layers
dependencies:
  - HODOS-18
priority: low
ordinal: 68000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: every team has one rule hodos will never ship, and a Java gate per team does not scale.
What: an RDF export of the graph and a runner of the SHACL shapes the configuration names, through the standard library; a violation becomes a finding at its node's span.
Spec: openspec/specs/consistency/spec.md#A user rule is a shape over the exported graph
Evidence: docs/research/consistency.md, Graph model (rule engine: Jena SHACL second after Java predicates; the rejected engines named there) and docs/research/format-profiles.md, Prior art (OSLC RM resource shapes)
Touches: adapter/src/main/java/dev/hodos/adapter/rdf/, check/src/main/java/dev/hodos/check/, gradle/libs.versions.toml
Done: ./gradlew :adapter:test :check:test --tests '*Shape*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN a shape says every requirement mentions a term and one mentions none THEN the finding names the requirement and the shape
- [ ] #2 WHEN the configuration names no shape THEN the gate reports nothing and loads no RDF library class
- [ ] #3 WHEN a shape file does not parse THEN the run exits 2 naming the file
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
