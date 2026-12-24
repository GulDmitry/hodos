## MODIFIED Requirements

### Requirement: Findings are reported for a human and as JSON
`hodos check` with no gate named SHALL run every gate and report all findings together, sorted by path and line (`CheckCommand`).
`--format json` SHALL print one JSON document holding every finding's gate, path, line and message (`FindingsJson`).
The exit codes SHALL be those of a single gate.
The plugin `dev.hodos` SHALL make `check` depend on `hodosCheck` (`HodosPlugin`), which SHALL run `hodos check`
in its own JVM from the configuration `hodos` and fail on a finding (`HodosCheckTask`).
#### Scenario: Every gate in one run
- **WHEN** `hodos check` runs over a tree with one broken link and one orphan document
- **THEN** both findings are printed and the exit code is 1
#### Scenario: JSON for a machine
- **WHEN** `hodos check --format json` runs over a tree with one broken link
- **THEN** standard output is one JSON document whose `findings` holds one entry with `gate`, `path`, `line` and `message`
#### Scenario: A finding fails a Gradle build
- **WHEN** a build applies the plugin and its tree holds a link to a missing file
- **THEN** `check` fails and its output names the link
#### Scenario: An unchanged tree in a Gradle build
- **WHEN** `hodosCheck` runs twice over a clean, unchanged tree
- **THEN** the second run reports the task up to date
