## ADDED Requirements

### Requirement: The driver marks its prompt cacheable
The model driver SHALL mark the system block `cache_control` `ephemeral` and SHALL read `cache_creation_input_tokens`
and `cache_read_input_tokens` of the answer into the turn (`MessagesJson`); the bench report SHALL give cache-written and
cache-read tokens apart (`NavReportJson`).
#### Scenario: Cached tokens in an answer
- **WHEN** an answer's usage holds 500 cache-creation and 900 cache-read tokens
- **THEN** the turn counts them apart from its input tokens and the report names both
