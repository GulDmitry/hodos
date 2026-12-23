---
id: HODOS-84
title: >-
  One loop script runs any project through a profile; hodos is its second
  project
status: To Do
assignee: []
created_date: '2026-12-23T15:34:00Z'
updated_date: '2026-12-23T16:24:00Z'
labels:
  - loop
dependencies: []
priority: low
ordinal: 400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: hodos-loop is a copy of jagt-loop with its paths and its budget file changed, and claude-limits is copied the same way as hodos-limits, so every fix to the loop must be made twice and the copies drift.
What: jagt-loop, its jar and claude-limits read one profile per project: repository, state folder, budget file, task prefix, gate command, prompts, and the optional pieces (waves, routes, clipboard, watchdog, commit-gate suites). An option whose piece the profile does not name refuses with one line naming what is missing. The jar's messages take the loop's name from the profile. hodos-loop becomes jagt-loop run with the hodos profile; hodos-limits is removed. installLoop installs both.
Touches: jagt's harness (the loop script, its driver, the jar, claude-limits, installLoop); the hodos profile; the hodos prompts move from the hodos-loop copy into the profile.
Order: the change lands in jagt while no jagt-loop runs, since installLoop replaces the script under a running loop.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 help, every option and every short flag of hodos-loop print and exit as jagt-loop's do, its name aside
- [ ] #2 hodos-loop todo refused and --limits --start N open a budget that leaves jagt-loop's budget file unchanged, and the reverse
- [ ] #3 An option whose piece the hodos profile does not name exits 2 with one line naming the missing piece
- [ ] #4 No copy of the loop script or of claude-limits remains; a fix to the loop lands in one file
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Marker: hodos's loop scripts carry the header line `# hodos harness`, never `# harness` (jagt's harness gate claims every script whose line is exactly `# harness`). Installed copies in the home bin already carry it; they have no source in this tree yet. When this task brings the loop script into the tree, a gate test checks the marker on every script it installs.
<!-- SECTION:NOTES:END -->
