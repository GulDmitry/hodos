## ADDED Requirements

### Requirement: Columns and entity fields are nodes
Columns and entity fields SHALL be nodes (`SqlLayer`, `EntityLayer`).
Each id SHALL be `#field:<layer>:<table>.<column>`, migrations applied in version order, with its `type` family and
`nullable` (`FieldFact`).
#### Scenario: Migrations in version order
- **WHEN** `V2__notes.sql` adds `orders.note` `NOT NULL` and `V10__notes.sql` drops its `NOT NULL`
- **THEN** the graph holds `#field:schema:orders.note` nullable, at its line in `V2__notes.sql`
