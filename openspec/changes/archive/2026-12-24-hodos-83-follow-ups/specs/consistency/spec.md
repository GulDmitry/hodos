## MODIFIED Requirements

### Requirement: No superseded decision is cited
`hodos check supersession` SHALL report a mention of a decision a `supersedes` edge points at, and a cycle of such edges (`SupersessionGate`).
A mention inside the superseding decision itself, on a line also citing it, or dated by its profile SHALL NOT be reported.
A profile giving no decision node SHALL give one notice and no finding.
#### Scenario: A citation of a replaced decision
- **WHEN** decision `D7` supersedes `D3` and a requirement cites `D3`
- **THEN** the finding names the requirement, `D3` and `D7`
#### Scenario: The successor names its predecessor
- **WHEN** `D7` supersedes `D3` and `D7` itself mentions `D3`
- **THEN** nothing is reported
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names the cycle
#### Scenario: Beside its successor
- **WHEN** `D7` supersedes `D3` and one line of a requirement cites both
- **THEN** nothing is reported for that line
#### Scenario: A dated answer
- **WHEN** `D7` supersedes `D3` and a line reads `answered on 2026-11-02 (D3)` under a pattern dating it
- **THEN** nothing is reported: the line states what held at its date

### Requirement: One concept has one set of values in every layer
`hodos check enums` SHALL report a value set two layers hold differently (`EnumsGate`). The layers are spec, schema,
entity, API schema and copy. A requirement line SHALL list the spec's values as the code spans after `one of` (`StatedValues`); the
fields it names are one concept, each set compared case-folded with the spec's. A layer without the concept SHALL be
left out.
`enums.catalogs` SHALL map a concept to a key prefix, its values the next key segments (`CatalogLayer`).
#### Scenario: A status the API does not know
- **WHEN** the spec lists `open`, `paid`, `closed` and the API schema lists `open`, `paid`
- **THEN** the finding names both sources and `closed`
#### Scenario: A layer without the concept
- **WHEN** the schema holds `orders.status` as plain text and the entity and the spec list the same values
- **THEN** nothing is reported
#### Scenario: A status the copy lacks
- **WHEN** `enums.catalogs` maps `orders.status` to `order.status`, the catalog holds `order.status.open` and
  `order.status.paid`, and the spec lists `open`, `paid`, `closed`
- **THEN** the finding names the catalog and `closed`
