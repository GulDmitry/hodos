# nav Specification

## Purpose
Holds how a model's walk through a specification is run, scored and compared across arms; read it before changing a case or a score.

## Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and one arm's tools (`NavRun`, `ArmTools`). The arms are raw files with a
text search, the tree's page the key `index` names with `open(link)`, the flat index with `open`, it plus
`search`, it plus `neighbours`, or the gold as the oracle. A tool SHALL return only what the [index](../index/spec.md)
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

### Requirement: A case names a task and its gold requirements
A case SHALL be a YAML file naming a task and its gold (`CaseReader`). It SHALL hold an id, a task of one
sentence and the identifiers of the requirements the task needs. A control case SHALL hold no gold, and a case with no gold
SHALL be a control: the right answer names nothing.
A case naming a requirement the tree does not hold SHALL fail the run before any model is called (`NavRun`).
#### Scenario: A case with a stale requirement
- **WHEN** a case names the requirement `check#Every anchor reaches a heading` and the spec no longer holds it
- **THEN** the run stops naming the case and the requirement, and no model is called
#### Scenario: A control case
- **WHEN** a case holds an empty gold list and `class: control`
- **THEN** it is read as a control case
#### Scenario: No gold and no control mark
- **WHEN** a case holds an empty gold list and another class
- **THEN** reading fails naming the case

### Requirement: A run is scored per case
Each case SHALL be scored on recall, precision and F1 against its gold (`Scorer`). It SHALL also be
scored on the tokens read, those read up to the first gold, the hops and the share of opened nodes that are gold; a control case
on whether it answered naming nothing. No model SHALL judge a run; one transcript SHALL give one score. `hodos nav run` SHALL
print a row per case and the totals, controls apart (`NavRunCommand`, `Report`).
#### Scenario: Half of the gold found with one extra
- **WHEN** the gold holds two requirements and the model names one of them and one other
- **THEN** recall is 0.5 and precision is 0.5
#### Scenario: Nothing named
- **WHEN** the model ends the run naming no requirement
- **THEN** recall is 0 and precision is 0
#### Scenario: A control case answered
- **WHEN** a control case's run names one requirement
- **THEN** the case is scored as not abstained
#### Scenario: One transcript scored twice
- **WHEN** one transcript is scored twice
- **THEN** both scores are equal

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
Every model call SHALL go through the port `Model`; a driver SHALL live in `adapter`, chosen by the key `model`
([0004](../../../docs/decisions/0004-model-calls-go-through-a-port.md), `ModelDrivers`).
A local model SHALL answer through an OpenAI-compatible endpoint (`OpenAiCompatibleModel`), a hosted one through its
vendor's driver, never marked local (`MessagesModel`). A credential SHALL come from the environment variable the
configuration names, never written to a file or a log.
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
#### Scenario: A key variable unset
- **WHEN** the configuration names the vendor's driver and its key variable is unset
- **THEN** `hodos nav` exits 2 naming the variable, and no model is called
#### Scenario: A hosted driver marked local
- **WHEN** the configuration names the driver `anthropic-messages` and `local: true`
- **THEN** `hodos nav` exits 2 naming the key `model.local`, and no model is called
#### Scenario: A hosted model over plain http
- **WHEN** the model is not marked local and the key `model.endpoint` holds an `http` address
- **THEN** `hodos nav` exits 2 naming the endpoint, and no key is sent

### Requirement: Cases are drafted from archived changes
`hodos nav draft` SHALL write one case per archived change: its task from the proposal, its gold from the requirements the change touched.
The task text SHALL hold no title or identifier of a gold requirement, and the case SHALL name the commit before the change.
A drafted case SHALL be marked as a draft until a human accepts it.
#### Scenario: An archived change touching two requirements
- **WHEN** an archived change modified one requirement and added another
- **THEN** the drafted case names both as gold and is marked a draft
#### Scenario: A proposal quoting a requirement's title
- **WHEN** the proposal's first sentence holds the title of a requirement the change touched
- **THEN** the drafted task holds the sentence without that title

### Requirement: Arms are compared by paired differences
`hodos nav bench` SHALL run every case under every configured arm and model with three seeds or more, and SHALL report each arm's
difference to the baseline arm paired by case, with a standard error clustered by repository. It SHALL store every transcript.
#### Scenario: Two arms over ten cases
- **WHEN** two arms run ten cases with three seeds each
- **THEN** the report holds each arm's means and one paired difference with its clustered standard error

### Requirement: A lint is judged by an ablation
`hodos nav ablate` SHALL inject one defect class into a clean corpus, run the benchmark on both and report the paired change.
The threshold that makes a lint gating SHALL be written down before the run.
#### Scenario: Injected duplicate titles
- **WHEN** duplicate titles are injected into a tenth of the requirements
- **THEN** the report holds the paired change of precision against the clean corpus and the threshold named beforehand

### Requirement: A private corpus stays on the machine
A corpus the configuration marks private with the key `corpus.private` SHALL be sent only to a model driver it marks
local (`ModelDrivers`).
Its report SHALL hold totals only: no case, id, path or text.
#### Scenario: A hosted model and a private corpus
- **WHEN** the corpus is marked private and the configured model is a hosted vendor's
- **THEN** `hodos nav` exits 2 naming both keys, and no model is called

### Requirement: A measurement names what it ran on
A published measurement SHALL name each corpus at a commit or as private, the hodos commit, the models, the seeds and the date.
#### Scenario: A report without a commit
- **WHEN** a measurement names a public repository without its commit
- **THEN** it is not published until it names it

### Requirement: A case says what it tests
A case SHALL say what it tests (`CaseReader`). Its class SHALL be `single`, `several`, `distractor` or `control`, and it SHALL
name either `owes`, the hodos requirement it tests, or `gap`, what the specification lacks. It MAY name its corpus and commit;
it SHALL be a draft unless it says `draft: false`.
#### Scenario: Neither owes nor gap
- **WHEN** a case names neither `owes` nor `gap`
- **THEN** reading fails naming the case
