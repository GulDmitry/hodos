## ADDED Requirements

### Requirement: The printed index takes a shape
`hodos index --shape` SHALL print the flat index in one shape, `full` by default (`IndexShape`, `IndexCommand`).
`ids` is the id alone; `grouped` one heading a capability, then each slug and summary. `terms` drops the summary's words
its id holds, a code span whole; `capability-prefix` starts the summary with its capability and a colon.
An unknown shape SHALL exit 2 naming every shape. A shape becomes a default only once `nav` measured it.
#### Scenario: The ids alone
- **WHEN** `hodos index --shape ids` runs over a tree of one requirement
- **THEN** it prints that requirement's id alone on one line
#### Scenario: Two requirements of one capability grouped
- **WHEN** the shape is `grouped` and two requirements share the capability `check`
- **THEN** the index holds `## check#requirement:`, then each requirement's slug and summary
#### Scenario: A summary repeating its id
- **WHEN** the shape is `terms` and `check#requirement:links-reach-files` sums up `A link SHALL reach files in` a code span
- **THEN** its line drops `reach` and `files` and keeps the code span whole
#### Scenario: An unknown shape
- **WHEN** `hodos index --shape` names a shape hodos lacks
- **THEN** the exit code is 2 and standard error names `full`, `ids`, `grouped`, `terms` and `capability-prefix`

### Requirement: Kept queries are searched while fresh
A kept line and its queries SHALL join a requirement's summary field in the postings while the requirement's text is
the one they were written for (`Summaries`, `Postings`, `Indexing`). Reading them SHALL call no model.
#### Scenario: A word of a kept query
- **WHEN** a requirement's kept queries hold `zebra crossing` and the query is `zebra`
- **THEN** that requirement ranks first
#### Scenario: The requirement changed
- **WHEN** a requirement's text changed after its queries were written and the query is a word of them alone
- **THEN** the result is empty
#### Scenario: A kept file
- **WHEN** `hodos index` runs twice over a tree with a kept file
- **THEN** no model is called and both outputs are equal byte for byte

### Requirement: The model writes a requirement's line and queries once
`hodos index --write` SHALL ask the model port for one line and up to six queries per requirement with no fresh kept
entry (`IndexWrite`, `SummaryWriter`). It SHALL keep each with its source's hash and the model's name, sorted by id, in
the file the key `index-summaries` names (`SummariesFile`). A failing call SHALL stop the asking and name its requirement.
No model configured SHALL exit 2 naming the key `model`; a blank key `index-summaries` SHALL fail naming it.
#### Scenario: An unchanged tree
- **WHEN** `hodos index --write` runs over a tree whose every requirement has a fresh kept entry
- **THEN** no model is called and the file's bytes stay the same
#### Scenario: One requirement changed
- **WHEN** one of two kept requirements changed
- **THEN** one model call is made and both entries are kept
#### Scenario: No model
- **WHEN** `hodos index --write` runs and the configuration names no model
- **THEN** the exit code is 2, standard error names the key `model`, and no file is written
#### Scenario: A failing model
- **WHEN** the model fails on the first of two requirements
- **THEN** one call is made, nothing is kept and the failure names the first requirement
#### Scenario: A blank path
- **WHEN** the key `index-summaries` holds a blank path
- **THEN** reading the configuration fails naming the key `index-summaries`

## MODIFIED Requirements

### Requirement: A generated summary is served only while it is fresh
A summary a model wrote SHALL be served only while it is fresh (`GeneratedSummary`, `Summaries`). It is stored with its
source's hash in the file the key `index-summaries` names, `.hodos/summaries.json` by default (`SummariesFile`), and
served while that hash is the source's; otherwise the extracted one SHALL be served.
#### Scenario: The requirement changed
- **WHEN** a requirement's text changes after its summary was generated
- **THEN** the flat index holds its extracted summary
#### Scenario: No generated summary
- **WHEN** no summary was generated
- **THEN** the flat index holds the extracted summaries alone
