# nav Specification

## Purpose
Holds how a model's walk through a specification is run, scored and compared across arms; read it before changing a case or a score.

## Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and the tools of one arm. The arms are raw files with a text search, the spec's
own index with `open(link)`, the flat index with `open`, that plus `search`, that plus `neighbours`, or the gold as the oracle.
A tool SHALL return only what the [index](../index/spec.md) verb of that name returns; a link no opened page holds SHALL be refused.
The model SHALL end the run by naming the requirements the task needs.
#### Scenario: A link of an opened page
- **WHEN** the arm is the spec's own index and the model opens `check/spec.md`, a link the index holds
- **THEN** it receives that document
#### Scenario: A path the model made up
- **WHEN** the model opens `specs/secrets.md`, a link no opened page holds
- **THEN** it receives a refusal naming the link, and the hop is counted
#### Scenario: A tool outside the arm
- **WHEN** the arm is the flat index with `open` and the model calls `search`
- **THEN** it receives a refusal naming the tool, and the hop is counted

### Requirement: A case names a task and its gold requirements
A case SHALL be a YAML file holding an id, a task in one sentence and the identifiers of the requirements the task needs.
A control case SHALL hold no gold: the right answer names nothing.
A case naming a requirement the tree does not hold SHALL fail the run before any model is called.
#### Scenario: A case with a stale requirement
- **WHEN** a case names the requirement `check#Every anchor reaches a heading` and the spec no longer holds it
- **THEN** the run stops naming the case and the requirement, and no model is called

### Requirement: A run is scored per case
Each case SHALL be scored on requirement-level recall, precision and F1 against its gold, and on the tokens read. It SHALL also be
scored on the tokens read before the first gold, the hops and the share of opened nodes that are gold; a control case on whether
nothing was named.
No model SHALL judge a run. The report SHALL hold one row per case and the totals; the same transcript SHALL give the same score.
#### Scenario: Half of the gold found with one extra
- **WHEN** the gold holds two requirements and the model names one of them and one other
- **THEN** recall is 0.5 and precision is 0.5
#### Scenario: Nothing named
- **WHEN** the model ends the run naming no requirement
- **THEN** recall is 0 and precision is 0
#### Scenario: A control case answered
- **WHEN** a control case's run names one requirement
- **THEN** the case is scored as not abstained

### Requirement: A run ends within its limits and says which ending
A run SHALL stop at the hop limit or the token limit its configuration names, each with a default.
Its ending SHALL be one of: answered, hop limit, token limit, model failure with its cause.
#### Scenario: A model that keeps opening pages
- **WHEN** the hop limit is 12 and the model opens a thirteenth page
- **THEN** the run ends as `hop limit` and is scored on what it named, which is nothing

### Requirement: A model is called through a port
Every model call SHALL go through one port of `core`; a vendor's driver SHALL live in `adapter` and be chosen by configuration
([0004](../../../docs/decisions/0004-model-calls-go-through-a-port.md)).
A local model SHALL be reached through an OpenAI-compatible endpoint named by configuration.
A credential SHALL be read from the environment variable the configuration names and SHALL NOT be written to a file or a log.
#### Scenario: A vendor not configured
- **WHEN** the configuration names no model
- **THEN** `hodos nav` exits 2 naming the missing key, and no model is called
#### Scenario: A local model
- **WHEN** the configuration names an endpoint `http://localhost:11434/v1` and a model
- **THEN** the run calls that endpoint and no other host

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
A corpus the configuration marks private SHALL be sent only to a model driver the configuration marks local.
Its report SHALL hold totals only: no case, id, path or text.
#### Scenario: A hosted model and a private corpus
- **WHEN** the corpus is marked private and the configured model is a hosted vendor's
- **THEN** `hodos nav` exits 2 naming both keys, and no model is called

### Requirement: A measurement names what it ran on
A published measurement SHALL name each corpus at a commit or as private, the hodos commit, the models, the seeds and the date.
#### Scenario: A report without a commit
- **WHEN** a measurement names a public repository without its commit
- **THEN** it is not published until it names it
