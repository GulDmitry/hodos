## ADDED Requirements

### Requirement: A model call asks for a bounded answer
Every model call SHALL ask for at most 4096 output tokens, one constant for every driver (`ModelEndpoint`), so one runaway
answer cannot fill a local model's context.
#### Scenario: A local model called
- **WHEN** a local model is called
- **THEN** the request asks for at most 4096 output tokens
