# orders Specification

## Purpose
Holds the orders.

## Requirements

### Requirement: An order is cancelled
A buyer SHALL cancel an order.
#### Scenario: A cancellation
- **WHEN** the buyer cancels it with `DELETE /orders/{id}`
- **THEN** `GET /orders` no longer lists it
