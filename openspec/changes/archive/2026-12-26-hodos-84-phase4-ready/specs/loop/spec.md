## MODIFIED Requirements

### Requirement: --merge lands build branches in order
`--merge` SHALL cherry-pick each branch onto the checked-out branch in the order given, copy its worktree's `local/`
without overwriting, remove the worktree and compile (`Merge`). It SHALL number the branch's `NNNN` decision records
in name order, following every link (`DecisionNumbers`). A conflict SHALL abort that pick and exit 1 naming the branch
and paths, the earlier picks kept; a missing branch SHALL exit 1 with nothing picked (`MergeVerb`).
#### Scenario: A conflict on the second branch
- **WHEN** branch `two` conflicts in `c.txt` after `one` picked cleanly
- **THEN** `one`'s commit stays, the tree is clean and the line says `merge stopped: two conflicts in c.txt; 1 merged`
#### Scenario: A record waits for its number
- **WHEN** the decisions hold 0001 to 0028 and `NNNN-x.md` waits
- **THEN** it becomes `0029-x.md` and every link and the index row follow
#### Scenario: A branch that does not exist
- **WHEN** `--merge one nope` runs and `nope` is no branch
- **THEN** the exit is 1, the line says `merge stopped: nope does not exist; 0 merged` and nothing is picked
#### Scenario: A second run after a stop
- **WHEN** `--merge one two` runs again after a stop at `two`
- **THEN** `one`'s commit is skipped and the line names `two` and its paths

### Requirement: --ready compacts the notes and lints the plan
`--ready <task>` SHALL keep every `Decided:`, `Done:`, `Measure later:` and `BLOCKED` note line, free prose after a `Next
action:` line and only the last `Next action:` block (`NotesCompaction`), then exit 1 with one line per step lacking a
WHEN/THEN or a command, or per `BLOCKED` line, and 0 otherwise (`ReadyVerb`, `Readiness`).
#### Scenario: Incomplete steps
- **WHEN** step 2 names no WHEN/THEN and step 3 no command
- **THEN** the exit is 1 and the lines say `step 2: no WHEN/THEN` and `step 3: no command`
#### Scenario: Prose after a superseded Next action
- **WHEN** a prose paragraph follows a `Next action:` line and a later `Next action:` exists
- **THEN** the paragraph stays and only the earlier `Next action:` block goes
