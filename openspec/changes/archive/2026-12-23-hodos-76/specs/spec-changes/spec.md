## ADDED Requirements

### Requirement: A fix carries its postmortem
A commit carrying `Case` SHALL carry `Class` (a short name), `Uncaught` (a layer of `UncaughtLayer`, then why) and
`Prevents` (`rule-test`, `linter`, `type` or `scenario`, then its name).
A `Class` a fix of the 14 days before carries SHALL be prevented by a rule test, a linter row or a type.
`./gradlew gate` SHALL judge each commit since the merge base with `main` in CI (`FixTrailers`, `checkFixTrailers`).
#### Scenario: A fix without its postmortem
- **WHEN** a commit carries `Case` but no `Class`, `Uncaught` or `Prevents`
- **THEN** the gate fails naming the commit and the missing trailer
#### Scenario: A repeated class prevented by a scenario alone
- **WHEN** a fix's `Class` matches a fix of the 14 days before it and its `Prevents` names only a scenario
- **THEN** the gate fails asking for a rule test, a linter row or a type
#### Scenario: A commit that is no fix
- **WHEN** a commit carries no `Case`
- **THEN** no postmortem trailer is asked
#### Scenario: A layer outside the list
- **WHEN** `Uncaught` names a layer outside the list
- **THEN** the gate fails naming the list: `no-scenario`, `scenario-unpinned`, `test-faked-seam`, `rule-blind`,
  `gate-blind`, `review-missed`

## MODIFIED Requirements

### Requirement: A fixed bug names its case
A fixed bug SHALL be written as one WHEN and THEN from what happened, then matched against the capability's scenarios.
Its commit SHALL say `Case: existing <scenario>`, `Case: new <scenario>` or `Case: none`, and carry a regression test verified red.
Its commit SHALL also carry its postmortem: see `A fix carries its postmortem`.
#### Scenario: A state the spec does not name
- **WHEN** a defect lies in a state no scenario names
- **THEN** the change adds the scenario before the code, and the commit says `Case: new`
#### Scenario: A fix to the build
- **WHEN** a defect lies in a Gradle file or the CI workflow
- **THEN** the commit says `Case: none` and owes no scenario
