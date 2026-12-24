## MODIFIED Requirements

### Requirement: Every state a scenario names is declared and reachable
`hodos check states` SHALL report an undeclared state a scenario names, a dead end and a state no initial one reaches
(`StatesGate`). A dead end SHALL be a non-terminal state with no transition out; a state SHALL be reached through a chain of
transitions.
A profile giving no state node SHALL give one notice and no finding.
#### Scenario: A state nobody declared
- **WHEN** an order declares `open`, `paid`, `closed` and a scenario says the order becomes `archived`
- **THEN** the finding names the scenario and `archived`
#### Scenario: A dead end
- **WHEN** `shipped` is no terminal state of the order and no transition leaves it
- **THEN** the finding names `shipped`
#### Scenario: A state out of reach
- **WHEN** `open` is the order's one initial state and no chain of transitions from it reaches `lost`
- **THEN** the finding names `lost`
#### Scenario: A profile without states
- **WHEN** the profile declares no state node rule
- **THEN** nothing is reported and one notice says so

## ADDED Requirements

### Requirement: A clause names a state
A clause SHALL name a state by a code span after its entity's name, the case ignored, before the next entity's name on
that line (`StateNames`).
A state node SHALL carry the fields `entity`, `title` and `kind`, holding `initial` or `terminal`; a transition node the
fields `entity`, `from` and `to` (`Machines`).
#### Scenario: Two entities in one clause
- **WHEN** the order and the invoice declare states and a WHEN reads ``the invoice of the Order is `closed` ``
- **THEN** it names the order's state `closed` and no state of the invoice
