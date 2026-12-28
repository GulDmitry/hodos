## MODIFIED Requirements

### Requirement: Every operation is specified and every named operation exists
`operations` SHALL report an operation no requirement specifies and a named one no API holds (`OperationsGate`).
A requirement SHALL name one by a code span of its own lines or of its scenarios' holding a method and a path (`LayerTree`).
`layers.openapi` SHALL hold the globs of the API descriptions, none by default (`ConfigurationReader`).
One only a requirement a pending change removes names SHALL be left to `removed` (`PendingRemovals`).
#### Scenario: An endpoint nobody specified
- **WHEN** the API description holds `DELETE /orders/{id}` and no requirement specifies it
- **THEN** the finding names the contract file and the operation
#### Scenario: An endpoint no contract holds
- **WHEN** a requirement names `POST /refunds` and no API description holds it
- **THEN** the finding names the requirement and the operation
#### Scenario: An endpoint a scenario names
- **WHEN** only a scenario of a requirement names `GET /orders`
- **THEN** the requirement specifies the operation
#### Scenario: No API description
- **WHEN** no glob of `layers.openapi` matches a file
- **THEN** nothing is reported and one notice says so
#### Scenario: An endpoint going with its removed requirement
- **WHEN** a pending change removes the requirement naming `GET /exports` and no API description holds it
- **THEN** nothing is reported
