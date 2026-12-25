# checkout draft requirements

### Requirement: Place an order
The system SHALL keep a placed order in the checkout process.
Specifies: `process:checkout` `invoice.number` `GET /orders` `POST /orders` `POST /orders/{id}/cancel`

#### Scenario: order placed
- **WHEN** a customer places an order
- **THEN** the order is listed

### Requirement: Cancel an order
<!-- hodos:draft -->
<!-- hodos:cites `#operation:POST /orders/{id}/cancel` -->
The system SHALL cancel an order on request.

#### Scenario: order cancelled
- **WHEN** a customer cancels an order
- **THEN** the order is cancelled
