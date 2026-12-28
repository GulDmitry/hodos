## MODIFIED Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and one arm's tools (`NavRun`, `ArmTools`). The arms are raw files with a
text search, the tree's page the key `index` names with `open(link)`, the flat index with `open`, it plus
`search`, it plus `neighbours`, or the gold as the oracle. A tool SHALL return only what the [index](../../../../../specs/index/spec.md)
verb of that name returns; a link no opened page holds SHALL be refused. The model SHALL end the run by calling `answer`.
#### Scenario: A link of an opened page
- **WHEN** the arm is the spec's own index and the model opens `check/spec.md`, a link the index holds
- **THEN** it receives that document
#### Scenario: A path the model made up
- **WHEN** the model opens `specs/secrets.md`, a link no opened page holds
- **THEN** it receives a refusal naming the link, and the hop is counted
#### Scenario: A tool outside the arm
- **WHEN** the arm is the flat index with `open` and the model calls `search`
- **THEN** it receives a refusal naming the tool, and the hop is counted
#### Scenario: An index page the tree lacks
- **WHEN** the arm is the spec's own index and the key `index` names `specs/README.md`, a page the tree does not hold
- **THEN** the run stops naming the page, and no model is called

### Requirement: A run ends within its limits and says which ending
A run SHALL stop at its hop, token or time limit (`NavRun`). The limits are keys under `nav` in the configuration, by default
12 hops, 40000 tokens read and 600 seconds, all unmeasured. Text passing the token limit SHALL not be read.
Its ending SHALL be one of: answered, hop limit, token limit, model failure with its cause, or stalled past the time limit.
A model call SHALL be cut off when the time left runs out. A stalled run SHALL count as a miss and SHALL NOT be retried.
#### Scenario: A model that keeps opening pages
- **WHEN** the hop limit is 12 and the model opens a thirteenth page
- **THEN** the run ends as `hop limit` and is scored on what it named, which is nothing
#### Scenario: A failing model
- **WHEN** the model port fails
- **THEN** the run ends as `model failure` naming the cause
#### Scenario: A model past the time limit
- **WHEN** a turn returns 601 seconds after the run began and the time limit is 600
- **THEN** the run ends as `stalled` and the model is not asked again
#### Scenario: A model call that hangs
- **WHEN** the time limit is 600 and a call begun at second 100 has not answered
- **THEN** the call is given 500 seconds, is cut off after them, and the run ends as `stalled`

### Requirement: A model is called through a port
Every model call SHALL go through one port of `core` (`Model`); a vendor's driver SHALL live in `adapter` and be chosen by configuration
([0004](../../../../../../docs/decisions/0004-model-calls-go-through-a-port.md)).
A local model SHALL be reached through an OpenAI-compatible endpoint named by configuration (`OpenAiCompatibleModel`).
A credential SHALL be read from the environment variable the configuration names and SHALL NOT be written to a file or a log.
#### Scenario: A vendor not configured
- **WHEN** the configuration names no model
- **THEN** `hodos nav` exits 2 naming the missing key, and no model is called
#### Scenario: A local model
- **WHEN** the configuration names an endpoint `http://localhost:11434/v1` and a model
- **THEN** the run calls that endpoint and no other host
#### Scenario: A tool call answered
- **WHEN** the endpoint answers with a tool call
- **THEN** the port returns it as the run's next step
#### Scenario: An endpoint failing
- **WHEN** the endpoint answers 500 with a body echoing the key
- **THEN** the port fails naming the status, and the key appears in no message
