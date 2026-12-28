## ADDED Requirements

### Requirement: A drafted requirement names only what it cites
`hodos org draft` SHALL refuse, naming the gate `citation`, a requirement whose body names in backticks an identifier that no
fact it cites equals or ends with after a colon; the refused text SHALL not reach the gates (`Citations`, `Drafts`).
#### Scenario: An invented operation
- **WHEN** a body names `DELETE /orders` and cites only `#operation:GET /orders`
- **THEN** it is refused by `citation` naming `DELETE /orders`, and the page the gates judge lacks it
