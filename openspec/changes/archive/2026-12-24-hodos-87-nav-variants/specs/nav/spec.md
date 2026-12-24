## MODIFIED Requirements

### Requirement: A run gives the model a task and the tools of its arm
`hodos nav` SHALL give the model a case's task and one arm's tools (`NavRun`, `ArmTools`). The arms are raw files with
`grep`, the page the key `index` names with `open(link)`, the flat index with `open`, it plus `search`, it plus
`neighbours`, every verb (`tools`), raw files and every verb (`mixed`), or the gold (`oracle`). A tool SHALL return only
what the [index](../../../../../specs/index/spec.md) verb of its name returns; a link no opened page holds SHALL be refused. The model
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

### Requirement: A run is scored per case
Each case SHALL be scored on recall, precision and F1 against its gold (`Scorer`). It SHALL also be
scored on the tokens read, those read up to the first gold, the hops, the share of opened nodes that are gold and the
wrong-tool calls, a listed tool refusing (`NavRun`); a control case on whether it answered naming nothing. No model SHALL
judge a run; one transcript SHALL give one score. `hodos nav run` SHALL print a row per case and the totals, controls
apart (`NavRunCommand`, `Report`).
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

### Requirement: A bench's configuration is checked before it runs
The key `nav.arms` SHALL default to the oracle arm alone. An empty or repeated arm list, or a price or ceiling under `nav`
not above 0, SHALL fail naming its key (`NavKeys`). An arm MAY take one variant, written `<arm>+<variant>` (`Variant`):
`prefixed`, `described-today`, `described-example`, `cap-1000`, `cap-4000` or `tree-argument`. An unknown variant SHALL
fail naming the key; one on an arm serving no verb SHALL stop the bench naming the arm (`ArmTools`).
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
