## MODIFIED Requirements

### Requirement: The same situation has one outcome
`hodos check outcomes` SHALL report two scenarios in one situation setting one entity to two states (`OutcomesGate`).
A situation SHALL be the fields `given` and `when`, their mentions replaced by the nodes they resolve to and normalised as
a clause is (`Situations`); a clause holding a mention that resolves to no node SHALL leave its scenario out.
A precedence SHALL NOT silence a finding, an exemption with its reason SHALL. A profile giving no state node SHALL give one
notice and no finding.
#### Scenario: Two outcomes for one trigger
- **WHEN** two scenarios hold the same GIVEN and WHEN, one THEN sets the order `paid` and the other `closed`
- **THEN** one finding, at the later scenario, names both scenarios and the order
#### Scenario: Two triggers
- **WHEN** two scenarios hold the same GIVEN, the WHEN `the buyer pays` and `the buyer cancels`, and set the order to two states
- **THEN** nothing is reported
#### Scenario: An alias in one trigger
- **WHEN** two scenarios set the order to two states and differ only in naming one term by its name and by its alias
- **THEN** one finding names both scenarios and the order
#### Scenario: A term that does not resolve
- **WHEN** two scenarios hold one WHEN naming a term that resolves to no node, and set the order to two states
- **THEN** nothing is reported
#### Scenario: One word, two nodes
- **WHEN** two scenarios hold one WHEN whose word `ledger` resolves to a term of each one's capability, and set the order to two states
- **THEN** nothing is reported
