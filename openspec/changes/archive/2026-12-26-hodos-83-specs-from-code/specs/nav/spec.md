## ADDED Requirements

### Requirement: Raw files are the tree's pages, read whole or by grep
The raw tools SHALL read the tree's pages and no code file (`Pages`). `grep` SHALL list every line holding its text, the
case ignored, as `<path>:<line>: <line>`; `read` SHALL print a page and count every node it holds as opened.
#### Scenario: A grep in another case
- **WHEN** the model calls `grep` with `shall NAME` and a page holds two lines with `SHALL name`
- **THEN** the answer lists both lines, each after its path and line
#### Scenario: A code file in the tree
- **WHEN** the tree holds `specs/check/spec.md` and the code file `src/Links.java`
- **THEN** the pages are `specs/check/spec.md` alone

### Requirement: hodos's own stand holds its cases to rules
A rule test SHALL hold every case under `stand/cases/` to its rules (`StandCasesTest`). Each gold id SHALL resolve in its
corpus at its commit, and no task SHALL hold a gold's title or id. Every corpus SHALL have a control. Every case SHALL
name an `owes` requirement of hodos or a `gap`, and no two SHALL share a class and a gold set. A section of
`docs/measurements.md` running `nav bench` SHALL link a folder `stand/measurements/` holds (`MeasurementStandTest`).
#### Scenario: Two cases pinning one gold set
- **WHEN** two cases that are no control hold the same class and the same gold
- **THEN** the gate fails
#### Scenario: A measurement with no stand folder
- **WHEN** a section of `docs/measurements.md` runs `nav bench` and links no folder `stand/measurements/` holds
- **THEN** the gate fails naming the section

### Requirement: A run's report is one JSON document on request
`hodos nav run --format json` SHALL print its report as one JSON document: `cases`, each with its id, control mark,
ending, accuracy and effort, then `totals` (`NavRunCommand`, `NavReportJson`).
#### Scenario: A report for a machine
- **WHEN** `hodos nav run --format json` scores two cases
- **THEN** standard output is one JSON document whose `cases` holds one entry per case, then the `totals`

### Requirement: A turn calling no tool is asked for one
A turn calling no tool SHALL be told to call a tool or end the run with `answer`, and SHALL count as a hop (`NavRun`).
#### Scenario: A turn calling no tool
- **WHEN** the hop limit is 1 and the model answers prose with no tool call
- **THEN** it is told to call a tool or end with `answer`, and the run ends as `hop limit` after one hop

### Requirement: A case id is held by one file
Every YAML file under the cases folder SHALL be one case; two files holding one id SHALL fail naming the id and both
files (`CaseReader`).
#### Scenario: One id in two files
- **WHEN** `a.yml` and `b.yml` both hold the case `a`
- **THEN** reading fails naming the case `a`, `a.yml` and `b.yml`

### Requirement: The CLI's keys belong to its driver
The keys `model.command` and `model.keychain` under a driver other than `claude-cli` SHALL be refused naming both keys
and the driver (`ModelDrivers`).
#### Scenario: A CLI key under an http driver
- **WHEN** the driver is `openai-compatible` and the key `model.command` names `claude`
- **THEN** the configuration is refused naming `model.command`, `model.keychain` and `openai-compatible`
