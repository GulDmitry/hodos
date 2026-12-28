## MODIFIED Requirements

### Requirement: One concept has one set of values in every layer
`hodos check enums` SHALL report a value set two layers hold differently (`EnumsGate`).
The layers SHALL be the spec, the schema, the entity and the API schema.
A requirement line SHALL list the spec's values as the code spans after `one of` (`StatedValues`).
The fields that line names SHALL be one concept, each value set compared case-folded with the first, the spec's first.
A layer holding no value set for the concept SHALL be left out.
#### Scenario: A status the API does not know
- **WHEN** the spec lists `open`, `paid`, `closed` and the API schema lists `open`, `paid`
- **THEN** the finding names both sources and `closed`
#### Scenario: A layer without the concept
- **WHEN** the schema holds `orders.status` as plain text and the entity and the spec list the same values
- **THEN** nothing is reported
