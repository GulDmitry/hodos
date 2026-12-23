## MODIFIED Requirements

### Requirement: A frozen violation is not reported again
`hodos check` SHALL leave out every finding the baseline file `hodos-baseline.json` holds and SHALL report every other (`Baseline`).
A finding SHALL be matched by its gate, path and message, never its line; `--freeze` SHALL write the baseline, sorted (`BaselineFile`).
A baseline entry of a gate that ran and no finding matches SHALL be reported as stale.
#### Scenario: A stored violation recurs
- **WHEN** the baseline holds a broken link and the tree still holds it, three lines lower
- **THEN** nothing is reported and the exit code is 0
#### Scenario: A new violation
- **WHEN** the tree gains a second broken link the baseline does not hold
- **THEN** only that finding is reported and the exit code is 1
#### Scenario: A stored violation is fixed
- **WHEN** the baseline holds a broken link the tree no longer holds
- **THEN** one `baseline` finding names the entry and the exit code is 1
#### Scenario: A baseline written twice
- **WHEN** `--freeze` runs twice over an unchanged tree
- **THEN** both baseline files are equal byte for byte
