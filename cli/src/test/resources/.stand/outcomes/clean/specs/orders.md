# Orders

## Requirement: An order is paid before it closes
An order SHALL be paid before it closes.

### Scenario: A payment
- **GIVEN** the order is `open`
- **WHEN** the buyer pays
- **THEN** the order becomes `paid`

### Scenario: A cancellation
- **GIVEN** the order is `open`
- **WHEN** the buyer cancels
- **THEN** the order becomes `closed`
