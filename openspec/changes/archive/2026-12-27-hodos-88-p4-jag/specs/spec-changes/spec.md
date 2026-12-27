## MODIFIED Requirements

### Requirement: A fix carries its postmortem
A commit carrying any of `Case`, `Class`, `Uncaught` or `Prevents` SHALL carry all four. `Class` is a name from
`fix-classes.txt` then free text, `Uncaught` a layer of `UncaughtLayer` then why, `Prevents` `rule-test`, `linter`,
`type` or `scenario` then its name.
A `Class` a fix of the 14 days before carries SHALL be prevented by a rule test, a linter row or a type.
`./gradlew gate` SHALL judge each commit since the merge base with `main` in CI (`FixTrailers`, `checkFixTrailers`).
#### Scenario: A fix without its postmortem
- **WHEN** a commit carries any of the four trailers but not all
- **THEN** the gate fails naming the commit and the missing trailer
#### Scenario: A class outside the vocabulary
- **WHEN** `Class` names a word outside `fix-classes.txt`
- **THEN** the gate fails naming the vocabulary
#### Scenario: A repeated class prevented by a scenario alone
- **WHEN** a fix's `Class` matches a fix of the 14 days before it and its `Prevents` names only a scenario
- **THEN** the gate fails asking for a rule test, a linter row or a type
#### Scenario: A fix of a red an earlier commit left
- **WHEN** a fix's `Class` is `left-red` and its `Prevents` names only a scenario
- **THEN** the gate fails asking for a rule test, a linter row or a type, with no 14-day wait
#### Scenario: A commit that is no fix
- **WHEN** a commit carries none of the four trailers
- **THEN** no postmortem trailer is asked
#### Scenario: A layer outside the list
- **WHEN** `Uncaught` names a layer outside the list
- **THEN** the gate fails naming the list: `no-scenario`, `scenario-unpinned`, `test-faked-seam`, `rule-blind`,
  `gate-blind`, `review-missed`
