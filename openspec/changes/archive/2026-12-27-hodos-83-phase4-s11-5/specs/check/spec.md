## MODIFIED Requirements

### Requirement: Findings are reported as SARIF
`--format sarif` SHALL print one SARIF 2.1.0 log. It SHALL hold a rule per gate and a result per finding with its level,
message, relative location and a fingerprint of gate, path and message, with no time and no absolute path
(`FindingsSarif`, `CheckRun`). A command other than `check`, a gate or `check meaning` SHALL refuse the format and exit 2 (`ReportFormat`).
#### Scenario: A broken link as SARIF
- **WHEN** `hodos check links --format sarif` runs over a tree with one broken link
- **THEN** standard output is one log valid against the SARIF 2.1.0 schema, the link an `error` result of rule `links`
  and the exit code is 1
#### Scenario: An advisory finding as SARIF
- **WHEN** a reported finding is advisory
- **THEN** its result's level is `note`
#### Scenario: A finding moved
- **WHEN** a finding moves three lines down a page
- **THEN** its fingerprint is unchanged
#### Scenario: No findings to report
- **WHEN** `hodos advise --format sarif` runs
- **THEN** it exits 2 naming the format
