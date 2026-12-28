# invoice draft requirements

### Requirement: Place an order
The system SHALL keep a placed order in the checkout process.
Specifies: `process:checkout` `invoice.number` `GET /orders` `POST /orders` `POST /orders/{id}/cancel`

#### Scenario: order placed
- **WHEN** a customer places an order
- **THEN** the order is listed
