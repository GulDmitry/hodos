## MODIFIED Requirements

### Requirement: Every field a spec names agrees with the schema and the entity
`hodos check fields` SHALL report a field a layer lacks or contradicts (`FieldsGate`).
A layer SHALL contradict it by another type family or nullability.
A requirement SHALL name a field by a code span `<table>.<column>` of a table the layer holds; its line makes the field
optional by `may be empty`, required by `required` (`StatedNullability`).
The key `layers` SHALL hold `migrations` and `entities`, globs, none by default; with neither read, one notice.
#### Scenario: A field no layer holds
- **WHEN** a requirement names `orders.memo` and neither the schema nor the entity holds it
- **THEN** the finding names the requirement and the field
#### Scenario: A field optional in the spec and required in the schema
- **WHEN** a requirement says the order's `note` may be empty and the schema declares it `NOT NULL`
- **THEN** the finding names the requirement, the column and both nullabilities
#### Scenario: Two type families
- **WHEN** the schema holds `orders.total` as `NUMERIC` and the entity as a `String`
- **THEN** the finding names both sources and both families
