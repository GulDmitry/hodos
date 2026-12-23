## ADDED Requirements

### Requirement: A flaky test is reproduced within a bound and registered
A flaky test SHALL be reproduced by `reproduce`, which runs one class up to a run count and stops at its timeout
(`Reproduction`).
A flake with no cause found SHALL be a row of `gradle/flaky-tests.tsv`, every column filled (`FlakyRegisterTest`).
A test SHALL be `@Disabled` only as the quarantine of a repeated row, naming that row's bug (`FlakyRegisterTest`).
The procedure is `docs/rules/flaky-tests.md`.
#### Scenario: A reproduction past its timeout
- **WHEN** the reproduction runs a class N times and the timeout passes first
- **THEN** it stops and reports the runs done and the failures
#### Scenario: A row with a column missing
- **WHEN** a register row lacks one of its columns
- **THEN** a rule test fails naming the row
#### Scenario: A registered flake fails again
- **WHEN** a registered test fails again and its files are unchanged since the row's sha
- **THEN** it is quarantined by a `@Disabled` naming the high bug its row names, and any other `@Disabled` fails
