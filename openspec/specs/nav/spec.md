# nav Specification

## Purpose
Holds how a model's walk through a specification is run, scored and compared across arms; read it before changing a case or a score.

## Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and one arm's tools (`NavRun`, `ArmTools`). The arms are raw files with
`grep`, the page the key `index` names with `open(link)`, the flat index with `open`, it plus `search`, it plus
`neighbours`, every verb (`tools`), raw files and every verb (`mixed`), or the gold (`oracle`). A tool SHALL return only
what the [index](../index/spec.md) verb of its name returns; a link no opened page holds SHALL be refused. The model
SHALL end with `answer`.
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
#### Scenario: Every verb
- **WHEN** the arm is `tools`
- **THEN** it lists `index`, `route`, `search`, `open` and `neighbours` in that order, and gives no context beside the
  task
#### Scenario: Raw files beside the verbs
- **WHEN** the arm is `mixed`
- **THEN** it lists `grep` and `read`, then every verb, and answers each
#### Scenario: A prefixed tool
- **WHEN** the arm is `tools+prefixed` and the model calls `spec_open`
- **THEN** it receives what `open` returns
#### Scenario: A described example
- **WHEN** the arm is `tools+described-example`
- **THEN** each tool's description is the verb's, ended by a call of it on the tree's first requirement
#### Scenario: A smaller cap
- **WHEN** the arm is `tools+cap-1000` and the model opens a node of 1500 tokens
- **THEN** the answer holds at most 1000 tokens and a continuation id
#### Scenario: A tree named
- **WHEN** the arm is `tools+tree-argument` over two trees and the model opens a node of the second naming it
- **THEN** it receives that node; naming the first, a refusal naming the id; naming no tree served, a refusal naming the
  trees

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
Each case SHALL be scored on recall, precision and F1 against its gold (`Scorer`). It SHALL also be scored on
the tokens read, those before the first gold, the hops, the share of opened nodes in its gold and the wrong-tool
calls, a listed tool refusing (`NavRun`). A control case is scored on whether it answered naming nothing. No model
SHALL judge a run; one transcript SHALL give one score. `hodos nav run` SHALL print a row per case and the totals,
controls apart (`NavRunCommand`, `Report`).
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
#### Scenario: A listed tool that cannot answer
- **WHEN** the arm is the flat index with `open` and the model opens an id no node has, calls `search`, then opens a node
- **THEN** the run counts one wrong-tool call
#### Scenario: Runs calling a verb
- **WHEN** one of two runs called a verb, by its name or prefixed
- **THEN** the totals give a share of runs calling a verb of 0.5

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
`hodos nav draft` SHALL write one case per archived change that added, modified or renamed a requirement (`Drafter`).
Its task SHALL be the proposal's sentence without a title or identifier the change touched; its gold, those requirements.
The case SHALL name the commit before the change, or the change's own when it added or renamed a gold requirement.
It SHALL be marked a draft until a human accepts it, and an existing case file SHALL be kept.
#### Scenario: An archived change touching two requirements
- **WHEN** an archived change modified one requirement and added another
- **THEN** the drafted case names both as gold and is marked a draft
#### Scenario: A proposal quoting a requirement's title
- **WHEN** the proposal's first sentence holds the title of a requirement the change touched
- **THEN** the drafted task holds the sentence without that title
#### Scenario: A change touching no requirement
- **WHEN** an archived change touched no requirement
- **THEN** no case is drafted for it
#### Scenario: A change not yet archived
- **WHEN** a change under work modified a requirement
- **THEN** no case is drafted for it
#### Scenario: A removed requirement
- **WHEN** an archived change modified one requirement and removed another
- **THEN** the drafted case names only the modified one as gold
#### Scenario: A change only modifying its gold
- **WHEN** an archived change modified a requirement and added none
- **THEN** the drafted case names the commit before the change
#### Scenario: A change renaming its gold
- **WHEN** an archived change renamed a requirement and added none
- **THEN** the drafted case names the change's own commit
#### Scenario: A proposal quoting a renamed requirement's old title
- **WHEN** the proposal's first sentence holds the old title of a requirement the change renamed
- **THEN** the drafted task holds the sentence without that old title

### Requirement: Arms are compared by paired differences
`hodos nav bench` SHALL run every case under each arm of the key `nav.arms` with `nav.seeds` seeds, three or more (`Bench`).
It SHALL report each arm's means and its difference to the first arm, paired by case, with a standard error clustered by
repository, marked when the clusters are fewer than fifty (`ClusteredError`).
A case of a corpus the bench does not hold SHALL run on the first tree as a control.
#### Scenario: Two arms over cases of two repositories
- **WHEN** two arms run a case of each of two repositories with three seeds each
- **THEN** the report holds each arm's means and one paired difference with its clustered standard error
#### Scenario: Two seeds
- **WHEN** the key `nav.seeds` is 2
- **THEN** `hodos nav bench` exits 2 naming the minimum of three
#### Scenario: A case of another repository
- **WHEN** a case of one repository runs against another repository's tree
- **THEN** it is scored as a control

### Requirement: hodos wins a comparison on precision and tokens
A comparison SHALL be one case set, the baseline arm `raw`, one hodos arm named before the run and one seed. `hodos nav score --against`
SHALL report precision as the paired difference of f1 and precision, and tokens as the paired difference of billed tokens,
each with its error. hodos SHALL win only when f1 and precision are not lower and billed tokens are lower. A comparison of
fewer than twenty cases SHALL say `few cases`; the weaker-model metric with no run SHALL read `unmeasured`.
#### Scenario: Fewer tokens, lower precision
- **WHEN** an arm bills fewer tokens than `raw` and its f1 is lower
- **THEN** the comparison reads `wins: no`
#### Scenario: Six cases
- **WHEN** a comparison holds six cases
- **THEN** its rows say `few cases`

### Requirement: A bench's configuration is checked before it runs
The key `nav.arms` SHALL default to the oracle arm alone. An empty or repeated arm list, or a price or ceiling under `nav`
not above 0, SHALL fail naming its key (`NavKeys`). An arm MAY take one `Variant`, written `<arm>+<variant>`; `plain`
serves no hop saver, `route-ids`, `open-many`, `with-index` one each, `instructed`, `entry-line` a hint first. An unknown
variant SHALL fail naming the key; one on an arm serving no verb SHALL stop the bench naming the arm (`ArmTools`).
#### Scenario: An arm named twice
- **WHEN** the key `nav.arms` names `flat` twice
- **THEN** reading the configuration fails naming the key `nav.arms`
#### Scenario: An arm and its variant
- **WHEN** the key `nav.arms` names `tools` and `tools+prefixed`
- **THEN** they are read as two arms, the second with the variant `prefixed`
#### Scenario: An unknown variant
- **WHEN** the key `nav.arms` names `tools+shiny`
- **THEN** reading the configuration fails naming the key `nav.arms`, `shiny` and every variant
#### Scenario: A variant on an arm serving no verb
- **WHEN** the key `nav.arms` names `raw+prefixed`
- **THEN** the bench stops naming the arm `raw`, and no model is called
#### Scenario: Three ids in one hop
- **WHEN** the arm `tools+open-many` opens three ids in one call
- **THEN** the answer holds the three nodes and the three count as opened
#### Scenario: The instructions before the task
- **WHEN** the arm `tools+instructed` starts a run
- **THEN** its context starts with the server's instructions

### Requirement: A private corpus stays on the machine
A corpus marked private by the key `corpus.private` SHALL be sent only to a model driver marked local, or to Claude
through the driver `claude-cli`, never to another hosted provider (`ModelDrivers`).
Its report SHALL hold totals only: no case, id, path or text.
#### Scenario: A hosted model and a private corpus
- **WHEN** the corpus is marked private and the configured model is a hosted vendor's other than `claude-cli`
- **THEN** `hodos nav` exits 2 naming both keys, and no model is called
#### Scenario: Claude and a private corpus
- **WHEN** the corpus is marked private and the configured driver is `claude-cli`
- **THEN** the model is built and called

### Requirement: A measurement names what it ran on
A published measurement SHALL name each corpus at a commit or as private, the hodos commit, the models, the seeds and the date.
#### Scenario: A report without a commit
- **WHEN** a measurement names a public repository without its commit
- **THEN** it is not published until it names it

### Requirement: A case says what it tests
A case SHALL say what it tests (`CaseReader`). Its class SHALL be `single`, `several`, `distractor` or `control`, and it SHALL
name either `owes`, the hodos requirement it tests, or `gap`, what the specification lacks. It MAY name its corpus and commit,
and `row`, the read-first row it stands for, which no run reads; it SHALL be a draft unless it says `draft: false`.
#### Scenario: Neither owes nor gap
- **WHEN** a case names neither `owes` nor `gap`
- **THEN** reading fails naming the case
#### Scenario: A read-first row
- **WHEN** a case names `row` beside its other keys
- **THEN** it is read as the same case without it

### Requirement: A bench is replayable and bounded
`hodos nav bench` SHALL store every transcript and log each run's seconds, tokens and cost (`TranscriptFile`, `RunLog`).
`hodos nav score` SHALL score stored transcripts with no model (`NavScoreCommand`).
The log SHALL hold the runs in the order of case, arm and seed (`Stand`).
The bench SHALL print its expected minutes and stop at three times them (`NavBenchCommand`).
A cost past a ceiling of `nav.ceiling` SHALL end the bench naming it; an unknown price leaves the cost unknown (`Spend`).
#### Scenario: A stored transcript
- **WHEN** the transcripts a bench stored are scored by `hodos nav score`
- **THEN** each gives the score the bench gave
#### Scenario: A spend ceiling
- **WHEN** the bench's cost passes the key `nav.ceiling.run` in its first of three runs
- **THEN** the bench ends naming the ceiling, the first run is stored as a model failure and the other two never start
#### Scenario: Runs at once
- **WHEN** two cases run under two arms with three seeds
- **THEN** the log holds the first case's runs of the first arm by seed, then of the second arm, then the second case's
#### Scenario: A control the bench made
- **WHEN** a case of a corpus the bench does not hold is benched and its transcript scored by `hodos nav score`
- **THEN** it is scored as a control
#### Scenario: A second bench
- **WHEN** a bench runs where an earlier one left a log and a transcript
- **THEN** the log holds only the new runs and the old transcript is gone
#### Scenario: No minutes
- **WHEN** `hodos nav bench` is given `--minutes 0` or `--parallel 0`
- **THEN** it exits 2 naming the option

### Requirement: A bench runs the cases and models it is given
`hodos nav bench --cases` SHALL run only the cases of those ids. Each `--model` folder SHALL run the bench once, the `model`
and `nav.price` of its `hodos.yml` in place of the first tree's, its transcripts and log under the folder's name
(`NavBenchCommand`).
#### Scenario: Chosen cases
- **WHEN** `hodos nav bench` is given `--cases` naming one of two cases, or an id no case has
- **THEN** the log holds the runs of that case alone, or the bench exits 2 naming the id
#### Scenario: Two models
- **WHEN** `hodos nav bench` is given two `--model` folders
- **THEN** each folder's model runs every case, its transcripts and log apart under the folder's name

### Requirement: A model call asks for a bounded answer
Every model call SHALL ask for at most 4096 output tokens, one constant for every driver (`ModelEndpoint`), the CLI told
it through its environment, so one runaway answer cannot fill a local model's context.
#### Scenario: A local model called
- **WHEN** a local model is called
- **THEN** the request asks for at most 4096 output tokens

### Requirement: A model answers through the Claude Code CLI at least cost
The driver `claude-cli` SHALL make each turn one tool-less `claude -p` call whose answer is the object its JSON schema
asks for, the conversation sent as labelled lines and nav's loop kept in hodos (`ClaudeCliModel`,
[0026](../../../docs/decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)). The value of the
keychain item the key `model.keychain` names SHALL reach only the CLI's environment, never a file, a log or a message.
#### Scenario: The CLI names a tool
- **WHEN** the CLI's answer object names `answer` with `ids`
- **THEN** the port returns that call as the run's next step, with the tokens the CLI reports
#### Scenario: Tools listed to the CLI
- **WHEN** a conversation lists tools
- **THEN** the system prompt says they are not session tools and are called through the `tool` field of the object
#### Scenario: The CLI answers prose
- **WHEN** the CLI answers without the object its schema asks for
- **THEN** the port fails naming the CLI
#### Scenario: A keychain item
- **WHEN** the key `model.keychain` names an item and the CLI fails echoing its value
- **THEN** the value reached the CLI's environment, and the failure message does not hold it

### Requirement: Raw files are the tree's pages, read whole or by grep
The raw tools SHALL read the tree's pages and no code file (`Pages`). `grep` SHALL list every line holding its text, the
case ignored, as `<path>:<line>: <line>`; `read` SHALL print a page and count every node it holds as opened.
#### Scenario: A grep in another case
- **WHEN** the model calls `grep` with `shall NAME` and a page holds two lines with `SHALL name`
- **THEN** the answer lists both lines, each after its path and line
#### Scenario: A code file in the tree
- **WHEN** the tree holds `specs/check/spec.md` and the code file `src/Links.java`
- **THEN** the pages are `specs/check/spec.md` alone

### Requirement: hodos's own stand holds its cases to rules
A rule test SHALL hold every case under `stand/cases/` to its rules (`StandCasesTest`). Each gold id SHALL resolve in its
corpus at its commit, and no task SHALL hold a gold's title or id. Every corpus SHALL have a control. Every case SHALL
name an `owes` requirement of hodos or a `gap`, and no two SHALL share a class and a gold set. A section of a
`docs/measurements/<topic>.md` page running `nav bench` SHALL link a folder `stand/measurements/` holds (`MeasurementStandTest`).
#### Scenario: Two cases pinning one gold set
- **WHEN** two cases that are no control hold the same class and the same gold
- **THEN** the gate fails
#### Scenario: A measurement with no stand folder
- **WHEN** a section of `docs/measurements.md` runs `nav bench` and links no folder `stand/measurements/` holds
- **THEN** the gate fails naming the section

### Requirement: A run's report is one JSON document on request
`hodos nav run --format json` SHALL print its report as one JSON document: `cases`, each with its id, control mark,
ending, accuracy and effort, then `totals` (`NavRunCommand`, `NavReportJson`).
#### Scenario: A report for a machine
- **WHEN** `hodos nav run --format json` scores two cases
- **THEN** standard output is one JSON document whose `cases` holds one entry per case, then the `totals`

### Requirement: A turn calling no tool is asked for one
A turn calling no tool SHALL be told to call a tool or end the run with `answer`, and SHALL count as a hop (`NavRun`).
#### Scenario: A turn calling no tool
- **WHEN** the hop limit is 1 and the model answers prose with no tool call
- **THEN** it is told to call a tool or end with `answer`, and the run ends as `hop limit` after one hop

### Requirement: A case id is held by one file
Every YAML file under the cases folder SHALL be one case; two files holding one id SHALL fail naming the id and both
files (`CaseReader`).
#### Scenario: One id in two files
- **WHEN** `a.yml` and `b.yml` both hold the case `a`
- **THEN** reading fails naming the case `a`, `a.yml` and `b.yml`

### Requirement: The CLI's keys belong to its driver
The keys `model.command` and `model.keychain` under a driver other than `claude-cli` SHALL be refused naming both keys
and the driver (`ModelDrivers`).
#### Scenario: A CLI key under an http driver
- **WHEN** the driver is `openai-compatible` and the key `model.command` names `claude`
- **THEN** the configuration is refused naming `model.command`, `model.keychain` and `openai-compatible`

### Requirement: A store arm compiles one tree's indexes by store
`nav.arms` SHALL take `one-index`, `two-layers` and `per-context`, each a slicing of one tree's flat index: whole, one a
layer, one a store, each slice served as its own flat index with `open` over the whole tree (`StoreArm`, `ArmTools`).
A tree of fewer than two stores, or of one layer for `two-layers`, SHALL be refused naming what it holds, no model
called, the command exiting 2.
#### Scenario: Three arms over one tree
- **WHEN** a tree holds `business/billing`, `business/claims` and `infrastructure/gateway`
- **THEN** each arm answers the same gold ids, from one, two and three indexes
#### Scenario: One store
- **WHEN** the arm is `per-context` and the tree holds only `business/billing`
- **THEN** the run exits 2 naming `per-context` and `business/billing`

### Requirement: A variant shapes the flat arm's index
The variants `ids`, `grouped`, `terms` and `capability-prefix` SHALL give the `flat` arm the index of that shape
(`Variant`, `ArmTools`). `index-4000` SHALL cap it at 4000 tokens; `generated` SHALL put each fresh kept line in place
of its extracted one. Such a variant, and every other shaping the index, on an arm but
`flat` SHALL stop the bench naming the variant and the arm.
#### Scenario: The ids alone
- **WHEN** the arm is `flat+ids`
- **THEN** its context is the ids-only index and it lists `open` alone
#### Scenario: A shape on another arm
- **WHEN** the arm is `search+ids`
- **THEN** the bench stops naming the variant `ids`, the arm `flat` and the arm `search`
#### Scenario: No fresh kept line
- **WHEN** the arm is `flat+generated` and no kept line is fresh
- **THEN** its context equals the `flat` arm's

### Requirement: A shortlist arm gives the lines ranked for the task
The variant `shortlist` SHALL give the `flat` arm the lines of the top 20 requirements by BM25 over the task's words,
equal scores ordered by canonical id, and list `open` and `search` (`Shortlist`, `VerbTools`). `shortlist-expanded`
SHALL rank so with the kept queries in the postings.
#### Scenario: A task word of one title
- **WHEN** the arm is `flat+shortlist` and the task names a word of one requirement's title alone
- **THEN** its context is that requirement's line, and it lists `open` and `search`
#### Scenario: Equal scores
- **WHEN** two lines score equally for the task
- **THEN** they are ordered by canonical id
#### Scenario: No task word in any line
- **WHEN** no line holds a word of the task
- **THEN** the shortlist is empty

### Requirement: A two-level arm opens a capability's lines on demand
The variant `two-level` SHALL give the `flat` arm one line per capability, its name and purpose, and list `open` and
`index`; `index` SHALL take `capability` and answer that capability's lines alone, an unknown name refused naming it
(`CapabilityLines`, `VerbTools`). A capability's name SHALL be the folder its id starts with, its purpose its summary or
else its `purpose` field.
#### Scenario: A capability asked
- **WHEN** the arm is `flat+two-level` and the model calls `index` with `check`
- **THEN** it receives the lines of `check`'s requirements and no other's
#### Scenario: An unknown capability
- **WHEN** `index` is called with `zebra` and no capability is named so
- **THEN** it receives a refusal naming `zebra`
#### Scenario: A capability as the compiler writes it
- **WHEN** `check#capability:check` holds no `title` field, no summary and the `purpose` `Holds the gates.`
- **THEN** its line is `check Holds the gates.`, and `index` with `check` is answered, not refused

### Requirement: A concern arm keeps one concern's lines
The variant `concern` SHALL give the `flat` arm the lines of the ids, one a line, in the file the key `nav.concern-ids`
names (`ConcernIdsFile`, `ArmTools`). No such key, or an id no node carries, SHALL stop the bench naming the key.
`concern-rule` SHALL keep the requirements whose text names no UI, data or implementation word (`ConcernRule`).
#### Scenario: Two of three named
- **WHEN** the arm is `flat+concern` and the file names two of three requirements
- **THEN** its context holds those two lines alone
#### Scenario: An id no node carries
- **WHEN** the file names `check#requirement:nope` and no node carries it
- **THEN** the bench stops naming the key `nav.concern-ids` and the id
#### Scenario: No concern file named
- **WHEN** the arm is `flat+concern` and the key `nav.concern-ids` names none
- **THEN** the bench stops naming the key `nav.concern-ids`
#### Scenario: A button
- **WHEN** a requirement reads `The page SHALL show a button.`
- **THEN** `concern-rule` leaves it out

### Requirement: Billed tokens weigh cached input apart
A run's usage SHALL keep fresh, cache-written and cache-read input tokens apart (`Usage`, `ClaudeCliJson`, `RunLog`).
Billed tokens SHALL be the fresh ones plus each cached one times its weight, `nav.price.cache-write` and
`nav.price.cache-read`, 1 by default (`Spending`, `Scorer`); the bench report and `hodos nav score` SHALL give each arm's
billed tokens (`BenchReport`, `NavScoreCommand`).
#### Scenario: Weighted cache
- **WHEN** a run read 100 fresh, 2000 cache-written and 5000 cache-read tokens, weighed 1.25 and 0.1
- **THEN** it billed 3100 tokens
#### Scenario: No weights
- **WHEN** the keys `nav.price.cache-write` and `nav.price.cache-read` are absent
- **THEN** billed tokens equal every input token
#### Scenario: Stored transcripts scored
- **WHEN** `hodos nav score` scores three stored runs of the arm `oracle`, each of 100 fresh tokens
- **THEN** it prints `oracle: 300 billed`

### Requirement: The driver marks its prompt cacheable
The model driver SHALL mark the system block `cache_control` `ephemeral` and SHALL read `cache_creation_input_tokens`
and `cache_read_input_tokens` of the answer into the turn (`MessagesJson`); the bench report SHALL give cache-written and
cache-read tokens apart (`NavReportJson`).
#### Scenario: Cached tokens in an answer
- **WHEN** an answer's usage holds 500 cache-creation and 900 cache-read tokens
- **THEN** the turn counts them apart from its input tokens and the report names both

### Requirement: Cases are drafted from edges
`hodos nav draft --edges <kinds>` SHALL write, besides one case per archived change, one draft case for each node that is
not a requirement and has edges of those kinds to requirements. The case's task SHALL be the node's title, holding no
title or id of a target, and its gold SHALL be the targets. A removed target and a node with no title SHALL draft nothing;
an unknown edge kind SHALL exit 2 naming it (`EdgeCases`).
#### Scenario: A decision governing two requirements
- **WHEN** a decision has `governs` edges to two requirements and `--edges governs` is given
- **THEN** one draft case holds both as gold
#### Scenario: An edge of another kind
- **WHEN** the only edge is `links` and `--edges governs` is given
- **THEN** no case is drafted
#### Scenario: A title naming its gold
- **WHEN** a decision's title holds the title of a requirement it governs
- **THEN** the drafted task holds the title without it

### Requirement: A model answer is kept by its input
When the key `model.answers` names a folder, hodos SHALL keep each model turn there under the hash of the model's name
and the whole conversation. It SHALL return a kept turn, with its original tokens, instead of calling the model
(`KeptModel`, `AnswerFolder`). A relative path reads from the folder of `hodos.yml`; the key belongs to `model` alone.
#### Scenario: One run repeats
- **WHEN** one run repeats over one answers folder
- **THEN** it reports `calls: 0 made` and every score and token figure is equal
#### Scenario: A message changes
- **WHEN** one message of a conversation changes, or the model's name does
- **THEN** that conversation is asked of the model again
#### Scenario: A kept entry is cut
- **WHEN** an entry of the folder is no valid JSON
- **THEN** the conversation is asked again and the entry is replaced

### Requirement: A kept answer costs no spend
`Spend` SHALL leave a kept turn out of the run's cost and of the keys `nav.ceiling.call` and `nav.ceiling.run`, and a
report SHALL end with the line `calls: <made> made, <kept> kept` when any call was asked.
#### Scenario: A resumed run
- **WHEN** a run resumes over answers a cut run kept
- **THEN** the kept answers add nothing to the spend and count as kept calls

### Requirement: An answer may name a requirement by its title
An answer entry that is no id of the corpus SHALL resolve to the requirement whose title it names exactly, case, spaces
and dashes ignored, for every arm alike (`AnswerIds`); an entry naming no such title stays as written.
#### Scenario: A title named
- **WHEN** an answer names a requirement's title instead of its id
- **THEN** the run scores that requirement's id
#### Scenario: An id held
- **WHEN** an answer names an id the corpus holds
- **THEN** the id is kept, though another requirement's title equals its tail
