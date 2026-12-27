## MODIFIED Requirements

### Requirement: A linter not found or stopped gives one notice
The linter SHALL be the first executable file of its name in a PATH folder of the environment the command line was given,
its input closed, stopped past 60 seconds (`Program`, `AgentsAssembly`). When there is none, the `agents` gate SHALL give no
finding and the one notice `the agents gate did not run: no agnix on the PATH`; when its run was stopped, no finding and the
one notice `the agents gate did not finish: agnix passed its time limit`; the other gates SHALL run (`AgentsGate`).
#### Scenario: agnix is not installed
- **WHEN** `hodos check` runs where no folder of the PATH holds `agnix`
- **THEN** the `agents` gate gives one notice and no finding
#### Scenario: An empty PATH
- **WHEN** `hodos check` runs with an empty PATH
- **THEN** the notice and another gate's finding both print
#### Scenario: A folder named as the linter
- **WHEN** an earlier folder of the PATH holds a folder named as the linter and a later one the program
- **THEN** the program in the later folder runs
#### Scenario: A run past its limit
- **WHEN** the linter still runs when its limit passes
- **THEN** it is stopped and the gate gives the one notice naming the time limit, not a missing program

## ADDED Requirements

### Requirement: A linter failing with no report gives one notice
A linter exiting 1 with no report and a line of standard error SHALL give no finding and the one notice
`the agents gate did not run: agnix failed: <that line>`; the other gates SHALL run (`AgentsGate`, `AgnixLint`).
#### Scenario: A failure with no report
- **WHEN** the linter exits 1 with no report and the line `no such root` on standard error
- **THEN** the gate gives one notice carrying `no such root` and no finding
