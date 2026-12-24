# orders Specification

## Purpose
Holds the orders.

## Requirements

### Requirement: Orders are listed
`GET /orders` SHALL list the orders.
#### Scenario: A list
- **WHEN** a buyer lists the orders
- **THEN** each order is named

### Requirement: Orders are exported
`GET /exports` SHALL export the orders and `orders/exported` SHALL announce each export.
#### Scenario: An export
- **WHEN** a buyer exports the orders
- **THEN** one file holds every order
