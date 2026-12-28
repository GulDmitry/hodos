## MODIFIED Requirements

### Requirement: A generated summary is served only while it is fresh
A summary a model wrote SHALL be kept with its source's hash in the file the key `index-summaries` names,
`.hodos/summaries.json` by default (`GeneratedSummary`, `SummariesFile`). The `nav` arm `flat+generated` alone SHALL serve
it, while that hash is the source's; otherwise the extracted one SHALL be served. `hodos index`, the verbs and MCP SHALL
serve the extracted line ([0029](../../../../../../docs/decisions/0029-the-flat-index-stays-the-default-every-shape-a-nav-arm.md)).
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated and the arm is `flat+generated`
- **THEN** the arm's index holds its extracted summary
#### Scenario: No generated summary
- **WHEN** no summary was generated and the arm is `flat+generated`
- **THEN** the arm's index holds the extracted summaries alone
#### Scenario: A kept file beside the shipped index
- **WHEN** a kept file holds a fresh line and `hodos index` runs
- **THEN** its output holds the extracted summary, equal byte for byte to the output without the file

### Requirement: Kept queries are searched while fresh
A kept line and its queries SHALL join a requirement's summary field in the postings of the `nav` arm
`flat+shortlist-expanded` alone, while the requirement's text is the one they were written for (`Summaries`, `Postings`).
Reading them SHALL call no model. `hodos index`, `hodos search` and MCP SHALL search the extracted postings.
#### Scenario: A word of a kept query
- **WHEN** a requirement's kept queries hold `zebra crossing`, the arm is `flat+shortlist-expanded` and the task is `zebra`
- **THEN** that requirement ranks first in the shortlist
#### Scenario: The requirement changed
- **WHEN** a requirement's text changed after its queries were written and the task is a word of them alone
- **THEN** the shortlist is empty
#### Scenario: A kept file
- **WHEN** `hodos index` runs twice over a tree with a kept file
- **THEN** no model is called, both outputs are equal byte for byte, and they equal the output without the file
#### Scenario: A kept query on the shipped search
- **WHEN** a requirement's kept queries hold `zebra crossing` and `hodos search zebra` runs
- **THEN** the result is empty
