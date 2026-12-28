# orders Specification

## Purpose
Holds the orders.

## Requirements

### Requirement: Orders are listed
`GET /orders` SHALL list the orders and `POST /refunds` SHALL refund one.
#### Scenario: A list
- **WHEN** a buyer lists the orders
- **THEN** each order is named
