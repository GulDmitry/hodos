## MODIFIED Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and one arm's tools (`NavRun`, `ArmTools`). The arms are raw files with a
text search, the spec's own index with `open(link)`, the flat index with `open`, that plus `search`, that plus `neighbours`, or the
gold as the oracle. A tool SHALL return only what the [index](../../../../../specs/index/spec.md) verb of that name returns; a link no opened page
holds SHALL be refused. The model SHALL end the run by calling `answer` with the requirements the task needs.
#### Scenario: A link of an opened page
- **WHEN** the arm is the spec's own index and the model opens `check/spec.md`, a link the index holds
- **THEN** it receives that document
#### Scenario: A path the model made up
- **WHEN** the model opens `specs/secrets.md`, a link no opened page holds
- **THEN** it receives a refusal naming the link, and the hop is counted
#### Scenario: A tool outside the arm
- **WHEN** the arm is the flat index with `open` and the model calls `search`
- **THEN** it receives a refusal naming the tool, and the hop is counted

### Requirement: A run ends within its limits and says which ending
A run SHALL stop at its hop, token or time limit (`NavRun`). The limits are keys under `nav` in the configuration, by default
12 hops, 40000 tokens read and 600 seconds, all unmeasured. Context or an answer passing the token limit SHALL not be read.
Its ending SHALL be one of: answered, hop limit, token limit, model failure with its cause, or stalled past the time limit.
A stalled run SHALL count as a miss and SHALL NOT be retried.
#### Scenario: A model that keeps opening pages
- **WHEN** the hop limit is 12 and the model opens a thirteenth page
- **THEN** the run ends as `hop limit` and is scored on what it named, which is nothing
#### Scenario: A failing model
- **WHEN** the model port fails
- **THEN** the run ends as `model failure` naming the cause
#### Scenario: A model past the time limit
- **WHEN** a turn returns 601 seconds after the run began and the time limit is 600
- **THEN** the run ends as `stalled` and the model is not asked again
