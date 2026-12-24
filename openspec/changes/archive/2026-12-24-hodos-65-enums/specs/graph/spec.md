## MODIFIED Requirements

### Requirement: Columns and entity fields are nodes
Columns, entity fields and API properties SHALL be nodes (`SqlLayer`, `EntityLayer`, `SchemaFields`).
Each id SHALL be `#field:<layer>:<table>.<column>`, migrations applied in version order, with its `type` family,
`nullable` and the `values` its layer lists (`FieldFact`).
An entity or field no annotation names SHALL map to Spring Boot's default snake_case name (`PhysicalNames`).
#### Scenario: Migrations in version order
- **WHEN** `V2__notes.sql` adds `orders.note` `NOT NULL` and `V10__notes.sql` drops its `NOT NULL`
- **THEN** the graph holds `#field:schema:orders.note` nullable, at its line in `V2__notes.sql`
#### Scenario: A column holding a value set
- **WHEN** a migration declares `status ENUM('open', 'paid')`
- **THEN** the graph holds `#field:schema:orders.status` as text with the values `open` and `paid`
