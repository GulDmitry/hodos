## MODIFIED Requirements

### Requirement: A field table maps a field to a typed edge
A field rule SHALL turn the ids in a named field of a field table into edges of its kind, limited to its target kinds, carrying
its declared attributes (`FieldTables`). An attribute such as precedence SHALL be data on the edge and SHALL NOT change a
resolution.
#### Scenario: A decision naming what it replaces
- **WHEN** decision `D7` holds the field `Supersedes` with `D3` and the rule declares `precedence: newer-wins`
- **THEN** one `supersedes` edge runs from `D7` to `D3` carrying that attribute
#### Scenario: An id of another kind
- **WHEN** the field `Supersedes` targets decisions and names the requirement `R12`
- **THEN** no edge is built and one `field-target` finding names `Supersedes` and `R12`
#### Scenario: Three ids in one field
- **WHEN** the field `Supersedes` holds `D3, D4 and D5`
- **THEN** three edges are built, each with the span of its id
