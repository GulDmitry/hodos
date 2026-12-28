---
id: HODOS-44
title: >-
  A local model answers nav through an OpenAI-compatible endpoint
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - nav
dependencies:
  - HODOS-42
priority: medium
ordinal: 44000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the question nav asks is whether a small model finds its way, and small models run locally.
What: a driver in adapter for the OpenAI-compatible chat API with tool calls, its endpoint and model named by configuration and marked local, its key read from the environment variable the configuration names.
Spec: openspec/specs/nav/spec.md#A model is called through a port
Evidence: docs/decisions/0004-model-calls-go-through-a-port.md; docs/research/retrieval.md, Design consequences (small-model gains are thinly evidenced: hodos must measure its own claim)
Touches: adapter/src/main/java/dev/hodos/adapter/openaicompatible/, gradle/libs.versions.toml
Done: ./gradlew :adapter:test --tests '*OpenAiCompatible*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN the configuration names an endpoint and a model THEN the run calls that endpoint and no other host
- [ ] #2 WHEN the endpoint answers with a tool call THEN the port returns it as the run's next step
- [ ] #3 WHEN the endpoint answers 500 THEN the port fails naming the status, and the key appears in no log line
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
