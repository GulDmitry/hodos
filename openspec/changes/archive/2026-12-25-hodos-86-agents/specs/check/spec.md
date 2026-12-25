## ADDED Requirements

### Requirement: An entry-file linter's diagnostics are findings
The `agents` gate SHALL run the entry-file linter once over the tree's root and report each diagnostic as one finding
`<message> (<linter> <rule>)` at its path and line (`AgentsGate`). An error SHALL be gating, a warning advisory, and
info left out (`AgnixReport`).
#### Scenario: An entry file past its load limit
- **WHEN** agnix reports `CDX-AG-009` as an error on `AGENTS.md`
- **THEN** the gate gives one gating finding at `AGENTS.md` naming `agnix CDX-AG-009`
#### Scenario: An import that does not resolve
- **WHEN** agnix reports `CC-MEM-001` as an error at line 231 of `CLAUDE.md`
- **THEN** the gate gives one gating finding at `CLAUDE.md:231`
#### Scenario: A skill missing its front matter
- **WHEN** agnix reports `AS-001` as an error on a `SKILL.md`
- **THEN** the gate gives one gating finding at that file
#### Scenario: A warning
- **WHEN** agnix reports `CC-MEM-014` as a warning
- **THEN** its finding is advisory
#### Scenario: Diagnostics in another order
- **WHEN** the linter prints the same diagnostics in another order
- **THEN** the findings are the same, sorted by path, line and rule

### Requirement: agnix runs as a program in the tree's root
agnix SHALL run in the tree's root as `agnix --format json --locale en --ignore-inline-suppressions .`, with no shell
and its standard error discarded (`AgnixLint`, `Program`). Exit 0 and 1 SHALL both be read as a report; another exit, or
output that is no report, SHALL stop the run naming the linter and the first line it printed (`AgnixReport`).
#### Scenario: An error diagnostic
- **WHEN** agnix exits 1 with a report
- **THEN** the report is read
#### Scenario: A failed run
- **WHEN** agnix exits 2 printing `cannot read the root`
- **THEN** the run stops with `agnix exited 2: cannot read the root`

### Requirement: No linter installed gives one notice
When no folder of the PATH holds the linter, the `agents` gate SHALL give no finding and the one notice
`the agents gate did not run: no agnix on the PATH`, and the other gates SHALL run (`AgentsGate`, `Program`).
#### Scenario: agnix is not installed
- **WHEN** `hodos check` runs where no folder of the PATH holds `agnix`
- **THEN** the `agents` gate gives one notice and no finding

### Requirement: A pinned linter version is the one that ran
When `agents.version` pins the linter, a version that differs from the one that ran, or no linter at all, SHALL be one
gating finding at `hodos.yml` naming both, and no notice (`AgentsGate`).
#### Scenario: Another version ran
- **WHEN** `agents.version` is `0.66.2` and agnix `0.67.0` ran
- **THEN** one gating finding at `hodos.yml` names both versions
#### Scenario: A pin with no linter
- **WHEN** `agents.version` is `0.66.2` and no agnix is on the PATH
- **THEN** one gating finding at `hodos.yml` names the pin
