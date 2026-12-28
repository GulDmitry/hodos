## MODIFIED Requirements

### Requirement: No linter installed gives one notice
The linter SHALL be the first executable file of its name in a PATH folder, its input closed, stopped past 60 seconds
(`Program`, `AgentsAssembly`). When there is none, the `agents` gate SHALL give no finding and the one notice
`the agents gate did not run: no agnix on the PATH`; when its run was stopped, no finding and the one notice
`the agents gate did not finish: agnix passed its time limit`; the other gates SHALL run (`AgentsGate`).
#### Scenario: agnix is not installed
- **WHEN** `hodos check` runs where no folder of the PATH holds `agnix`
- **THEN** the `agents` gate gives one notice and no finding
#### Scenario: A folder named as the linter
- **WHEN** an earlier folder of the PATH holds a folder named as the linter and a later one the program
- **THEN** the program in the later folder runs
#### Scenario: A run past its limit
- **WHEN** the linter still runs when its limit passes
- **THEN** it is stopped and the gate gives the one notice naming the time limit, not a missing program
