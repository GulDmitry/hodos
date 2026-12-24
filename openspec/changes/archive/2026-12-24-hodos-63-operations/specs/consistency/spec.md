## MODIFIED Requirements

### Requirement: Every operation is specified and every named operation exists
`hodos check operations` SHALL report an operation of an API description no requirement specifies, and an operation a
requirement names that no description holds (`OperationsGate`).
A requirement SHALL name an operation by a code span of its own lines holding a method and a path, as `GET /orders`
(`LayerTree`).
The key `layers` SHALL hold `openapi`, the globs of the API descriptions, none by default (`ConfigurationReader`).
With no description read the gate SHALL give one notice and no finding.
#### Scenario: An endpoint nobody specified
- **WHEN** the API description holds `DELETE /orders/{id}` and no requirement specifies it
- **THEN** the finding names the contract file and the operation
#### Scenario: An endpoint no contract holds
- **WHEN** a requirement names `POST /refunds` and no API description holds it
- **THEN** the finding names the requirement and the operation
#### Scenario: No API description
- **WHEN** no glob of `layers.openapi` matches a file
- **THEN** nothing is reported and one notice says so
