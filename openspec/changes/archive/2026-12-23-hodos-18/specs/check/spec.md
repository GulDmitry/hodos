## MODIFIED Requirements

### Requirement: A finding is one line and the exit code tells the outcome
`hodos check` SHALL print each finding on one line of standard output as `<path>:<line>: <message> [<gate>]` (`CheckRun`).
It SHALL exit 0 with no finding, 1 with at least one, and 2 when it could not run, naming why on standard error.
`hodos check <gate>` SHALL run that gate alone (`GateCommand`).
#### Scenario: A clean tree
- **WHEN** every link of the tree resolves
- **THEN** nothing is printed and the exit code is 0
#### Scenario: A broken link
- **WHEN** the third line of `README.md` links the missing `specs/check.md`
- **THEN** standard output holds `README.md:3: link `specs/check.md` reaches no file [links]` and the exit code is 1
#### Scenario: No such directory
- **WHEN** the directory given does not exist
- **THEN** standard error names it and the exit code is 2
#### Scenario: No gate named
- **WHEN** `hodos check` is run with no gate
- **THEN** every gate runs, and `hodos check --help` lists the gates
#### Scenario: One gate named
- **WHEN** `hodos check links` runs over a tree with a broken link and an orphan document
- **THEN** only the broken link is printed

### Requirement: A gate reads the graph
A gate SHALL read nodes, edges, spans and diagnostics of the [graph](/openspec/specs/graph/spec.md) and SHALL NOT name a format (`LinksGate`).
A gate needing a fact the profile in use does not give SHALL give a notice, not a finding (`GateResult`).
Each notice SHALL be printed once on standard error (`CheckRun`).
#### Scenario: A links edge to a missing document
- **WHEN** the graph holds a links edge from the seventh line of `docs/README.md`, written `rules/style.md`, to no file
- **THEN** the finding names `docs/README.md:7` and `link `rules/style.md` reaches no file`
#### Scenario: A format without scenarios
- **WHEN** the profile declares no scenario kind and `hodos check shape` runs
- **THEN** no finding is reported and standard error says once that the profile gives no scenarios
#### Scenario: A format without requirements
- **WHEN** the profile declares no requirement kind and `hodos check` runs
- **THEN** standard error says once that only documents were checked for reach

### Requirement: Findings are reported for a human and as JSON
`hodos check` with no gate named SHALL run every gate and report all findings together, sorted by path and line (`CheckCommand`).
`--format json` SHALL print one JSON document holding every finding's gate, path, line and message (`FindingsJson`).
The exit codes SHALL be those of a single gate.
#### Scenario: Every gate in one run
- **WHEN** `hodos check` runs over a tree with one broken link and one orphan document
- **THEN** both findings are printed and the exit code is 1
#### Scenario: JSON for a machine
- **WHEN** `hodos check --format json` runs over a tree with one broken link
- **THEN** standard output is one JSON document whose `findings` holds one entry with `gate`, `path`, `line` and `message`

## ADDED Requirements

### Requirement: A diagnostic of the profile is a finding
`hodos check structure` SHALL report each `duplicate-id`, `unmatched-structure`, `range-owner` and `field-target` diagnostic
of the graph as one finding at its first span (`StructureGate`).
#### Scenario: An id declared twice
- **WHEN** a page declares the anchor `usage` on its first line and the heading `# Usage` on its third
- **THEN** one finding names `README.md#usage` and both places
