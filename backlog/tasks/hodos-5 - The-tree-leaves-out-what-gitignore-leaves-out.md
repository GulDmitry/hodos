---
id: HODOS-5
title: >-
  The tree leaves out what gitignore leaves out
status: To Do
assignee: []
created_date: '2026-12-23 10:00'
labels:
  - graph
dependencies: []
priority: medium
ordinal: 5000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a run over a repository reads build output and vendored packages today, so their broken links drown the repository's own.
What: DirectoryTree skips every path the repository's ignore rules match, through the standard library for that job; a directory outside a repository is read whole.
Spec: openspec/specs/check/spec.md#The tree is every Markdown file under one directory
Evidence: unmeasured: the share of findings that sit in ignored paths; counted in the first check measurement (HODOS-30)
Touches: adapter/src/main/java/dev/hodos/adapter/filesystem/DirectoryTree.java, gradle/libs.versions.toml, openspec/specs/check/spec.md
Done: ./gradlew :adapter:test --tests '*DirectoryTree*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 WHEN `.gitignore` holds `build/` and `build/report.md` holds a broken link THEN nothing is reported for it
- [ ] #2 WHEN a nested `.gitignore` re-includes a file with `!` THEN that file is read
- [ ] #3 WHEN the directory is in no repository THEN every Markdown file under it is read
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
