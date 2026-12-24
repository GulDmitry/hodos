## MODIFIED Requirements

### Requirement: A generated summary is served only while it is fresh
A summary a model wrote SHALL be stored with its source's hash and served only while that hash is the source's
(`GeneratedSummary`, `Summaries`, read from `.hodos/summaries.json` by `SummariesFile`); otherwise the extracted one
SHALL be served.
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated
- **THEN** the flat index holds its extracted summary
#### Scenario: No generated summary
- **WHEN** no summary was generated
- **THEN** the flat index holds the extracted summaries alone
