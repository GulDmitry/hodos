# orders Specification

## Purpose
Holds the orders.

## Requirements

### Requirement: An order has a status
The `orders.status` and the `Order.status` of an order are one of `open`, `paid`, `closed`.
#### Scenario: A paid order
- **WHEN** a buyer pays an order
- **THEN** the order is paid
