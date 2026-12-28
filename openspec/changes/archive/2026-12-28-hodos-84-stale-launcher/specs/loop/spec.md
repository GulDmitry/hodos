## ADDED Requirements

### Requirement: The launcher rebuilds a stale distribution
`harness/bin/hodos-loop` SHALL build the distribution with `:harness:installDist` when it is missing or a harness
source is newer than its last build, so a verb never runs a fixed bug's old code.
#### Scenario: A source changed since the last build
- **WHEN** a harness source is newer than the last build
- **THEN** the launcher runs `:harness:installDist` before the verb
#### Scenario: Nothing changed since the last build
- **WHEN** the last build is newer than every harness source
- **THEN** the launcher runs the verb without building

## MODIFIED Requirements

### Requirement: The launcher builds, copies and restarts
A mode SHALL run from its own copy of the jars in `local/loop/lib.<pid>`, removing a dead loop's copy; a verb SHALL run
from the distribution, even while a loop lives. A mode's JVM ending with any exit but 0, 2 and 130 SHALL be started
again, keeping the agents, at most 3 times in 60 min; past that the launcher SHALL run `--stop-all` and log the limit
to `loop.log`.
#### Scenario: The JVM keeps crashing
- **WHEN** a mode's JVM ends with exits 1, 143, 1 and 1
- **THEN** it ran 4 times, `--stop-all` ran once, `loop.log` names the restart limit and the exit is 1
#### Scenario: The owner's Ctrl+C
- **WHEN** a mode's JVM ends with exit 130
- **THEN** it is not started again and no `restarting` mark is written
#### Scenario: A verb under a live loop
- **WHEN** `--handoff` runs while a loop lives with its own copy of the jars
- **THEN** it runs from `harness/build/install/hodos-loop/lib`
