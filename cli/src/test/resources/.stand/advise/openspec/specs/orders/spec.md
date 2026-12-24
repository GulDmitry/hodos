# orders Specification

## Purpose
Holds how an order is placed and paid.

## Requirements

### Requirement: An order is placed
An order SHALL be placed by its buyer. Its total is fixed then, and its lines too.
#### Scenario: A buyer places an order
- **WHEN** a buyer places an order
- **THEN** the order is open

### Requirement: An order is paid
An order SHALL be paid once.
#### Scenario: A paid order
- **WHEN** a buyer pays an open order
- **THEN** the order is paid
