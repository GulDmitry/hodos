## ADDED Requirements

### Requirement: A recorded linter report stands in for a run
When `agents.report` names a file, the `agents` gate SHALL read that file as the linter's report in place of a run,
and a missing file SHALL stop the run naming it (`AgentsAssembly`, `AgnixLint`). With no report named, the gate SHALL
run the program `agnix` from the PATH; the program's name SHALL never be read from the checked tree.
#### Scenario: A recorded diagnostic
- **WHEN** `agents.report` names a report holding an error on `skills/review/SKILL.md`
- **THEN** `hodos check` prints its finding beside the other gates' findings and exits 1
#### Scenario: No key set
- **WHEN** `hodos.yml` sets no `agents` key
- **THEN** no version is pinned and no report is named
