## MODIFIED Requirements

### Requirement: Every reference resolves to exactly one node
`hodos check references` SHALL report every `dangling-reference` and `ambiguous-reference` the graph holds, each at its mention's span (`ReferencesGate`).
An ambiguous reference SHALL be one finding naming the file of every declaration it sees.
A reference any mention rule's `allow` list names SHALL NOT be reported, whatever its namespace.
#### Scenario: An id nothing declares
- **WHEN** a requirement mentions `R99` and no node declares it
- **THEN** the finding names the mention's file and line and `R99`
#### Scenario: An id two nodes declare
- **WHEN** a mention of `D4` sees two declarations
- **THEN** one finding lists both declarations
#### Scenario: An id on the allow list
- **WHEN** a mention rule's `allow` names `R99` and a requirement mentions `R99`, which no node declares
- **THEN** nothing is reported
