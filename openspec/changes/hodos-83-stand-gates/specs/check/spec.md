## ADDED Requirements

### Requirement: The stand's gate score needs a clean tree and a planted one
`standScore` SHALL run each gate of `.stand/` over each of its trees and write one row a gate and class to
`build/stand/gates.tsv`: the findings planted, those found, and those printed beyond them (`StandScore`). A gate folder with
no `clean` tree, or with only a `clean` tree, SHALL fail the score naming the gate. The rows SHALL be sorted and equal bytes
for equal trees. The task SHALL call no model and the gate SHALL NOT reach it.
#### Scenario: A gate with only a clean tree
- **WHEN** a gate folder under `.stand/` holds no `clean` tree or only `clean`
- **THEN** `StandScoreTest` fails naming the gate
#### Scenario: Run twice
- **WHEN** `standScore` runs twice over one tree
- **THEN** `build/stand/gates.tsv` is byte-equal
