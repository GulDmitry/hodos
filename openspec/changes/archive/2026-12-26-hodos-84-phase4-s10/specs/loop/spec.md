## MODIFIED Requirements

### Requirement: The usage is read or the call fails
`--limits` SHALL print the weekly and session usage (`Limits`). A mode that opens a budget SHALL read the usage anew; any
other mode SHALL reuse a reading at most 90 s old, kept in the state folder, because one read takes about 10 s
(`UsageCache`). An unreadable usage, no budget open or a wrong number SHALL exit 2 with one line naming it (`WeeklyBudget`).
#### Scenario: No number
- **WHEN** `--start five` runs
- **THEN** the exit is 2 and the line says `--start needs a number, got 'five'`
#### Scenario: No budget open
- **WHEN** the budget is read and none is open
- **THEN** the exit is 2 and the line says `no budget open (--start N)`
#### Scenario: A young reading
- **WHEN** two budget checks run 90 s apart
- **THEN** the usage is read once
#### Scenario: An old reading
- **WHEN** two budget checks run 91 s apart
- **THEN** the usage is read twice
#### Scenario: A budget opens
- **WHEN** `--start 5` runs right after a report
- **THEN** the usage is read anew

### Requirement: The end gate runs in a detached worktree
`--gate` SHALL run nothing and exit 0 when nothing was committed since the loop's start, and defer on battery at its
floor. Otherwise it SHALL run the suites in a detached worktree of HEAD, removed before and after the run, then keep
HEAD as `gated`, red included (`WorktreeEndGate`). A folder under `.claude/worktrees` git does not list SHALL go
(`Worktrees`), a read-only folder inside it included.
#### Scenario: Nothing committed
- **WHEN** HEAD is the loop's `start` and `--gate` runs
- **THEN** no program runs and the exit is 0
#### Scenario: On battery at its floor
- **WHEN** `--gate` runs on battery at its floor
- **THEN** no program runs and the line says the end gate is deferred
#### Scenario: A red gate leaves a read-only folder
- **WHEN** a red gate left a read-only folder in its worktree and the tree is removed
- **THEN** the whole tree is gone

