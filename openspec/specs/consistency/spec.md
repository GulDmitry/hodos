# consistency Specification

## Purpose
Holds the gates that find contradictions and gaps in a specification and between it and its API, data and UI layers; read it first.

## Requirements

### Requirement: Every reference resolves to exactly one node
`hodos check references` SHALL report every `dangling-reference` and `ambiguous-reference` the graph holds, each at its mention's span (`ReferencesGate`).
An ambiguous reference SHALL be one finding naming the file of every declaration it sees.
A reference any mention rule's `allow` list names SHALL NOT be reported, whatever its namespace.
#### Scenario: An id nothing declares
- **WHEN** a requirement mentions `R99` and no node declares it
- **THEN** the finding names the mention's file and line and `R99`
#### Scenario: An id two nodes declare
- **WHEN** a mention of `D4` sees two declarations
- **THEN** one finding lists both declarations
#### Scenario: An id on the allow list
- **WHEN** a mention rule's `allow` names `R99` and a requirement mentions `R99`, which no node declares
- **THEN** nothing is reported

### Requirement: No requirement is stated twice
`hodos check duplicates` SHALL report two requirements stating the same clauses under one title or over the same
scenarios' clauses, none being the same, and two of one capability sharing a title (`DuplicatesGate`).
A clause SHALL be a sentence of a requirement's own lines outside heading and code, normalised for case, spacing and
punctuation (`Clauses`); a table cell holding its id or a field SHALL be no clause.
A requirement without a clause SHALL be compared by its title alone.
#### Scenario: The same rule in two capabilities
- **WHEN** two requirements differ only in case, spacing and punctuation
- **THEN** one finding names both
#### Scenario: One title twice in a capability
- **WHEN** two requirements of one capability share a title
- **THEN** one finding names both
#### Scenario: One title in two capabilities
- **WHEN** two requirements share a title in two capabilities and differ in text
- **THEN** nothing is reported
#### Scenario: One lead under two titles
- **WHEN** two requirements hold only `The CLI SHALL support --json`, titled `Fork outputs JSON` and `Init outputs JSON`,
  each with its own scenarios
- **THEN** nothing is reported

### Requirement: Every marked term is defined
`hodos check terms` SHALL report a term the text marks, in the way the profile declares, that resolves to no term node (`TermsGate`).
A term is marked by a mention rule into the namespace `term`; hodos SHALL NOT infer an unmarked use.
A term SHALL match whatever the case of its first letter, and only of that letter (`TermName`).
A term defined only outside the mention's reach SHALL be reported naming the files defining it.
A profile giving no term node SHALL give one notice and no finding.
#### Scenario: A term the glossary lacks
- **WHEN** a requirement marks the term `settlement` and the glossary defines none of that name or alias
- **THEN** the finding names the requirement and `settlement`
#### Scenario: A marked alias
- **WHEN** the marked word is an alias of a defined term
- **THEN** nothing is reported
#### Scenario: A term opening a sentence
- **WHEN** a sentence opens with the marked term `Settlement` and the glossary defines `settlement`
- **THEN** the mention binds to `settlement` and nothing is reported
#### Scenario: An acronym in another case
- **WHEN** the text marks `Api` and the glossary defines only `API`
- **THEN** the finding names the requirement and `Api`
#### Scenario: A term out of its reach
- **WHEN** a requirement of `billing` marks `parcel` and only `shipping`'s glossary, reaching `shipping` alone, defines it
- **THEN** the finding names the requirement, `parcel` and `shipping`'s glossary
#### Scenario: A profile without a glossary
- **WHEN** the profile declares no term node rule
- **THEN** nothing is reported and standard error says so once

### Requirement: One term has one meaning
`hodos check terms` SHALL report a name or alias two term nodes share, the case of its first letter ignored, and a term
defined twice with different text (`TermMeanings`).
A term's text SHALL be its field `definition`; two definitions equal but for surrounding space SHALL NOT be reported.
#### Scenario: An alias of two terms
- **WHEN** `order` is the name of one term and an alias of another
- **THEN** one finding names both terms
#### Scenario: Two names differing in their first letter's case
- **WHEN** the glossary defines both `Order` and `order`
- **THEN** one finding names both terms
#### Scenario: A term defined in two files
- **WHEN** one term is defined in two files with different text
- **THEN** one finding names both definitions
#### Scenario: A term defined twice alike
- **WHEN** one term is defined twice with the same text
- **THEN** nothing is reported by this gate

### Requirement: No superseded decision is cited
`hodos check supersession` SHALL report a mention of a decision a `supersedes` edge points at, and a cycle of such edges (`SupersessionGate`).
A mention inside the superseding decision itself SHALL NOT be reported.
A profile giving no decision node SHALL give one notice and no finding.
#### Scenario: A citation of a replaced decision
- **WHEN** decision `D7` supersedes `D3` and a requirement cites `D3`
- **THEN** the finding names the requirement, `D3` and `D7`
#### Scenario: The successor names its predecessor
- **WHEN** `D7` supersedes `D3` and `D7` itself mentions `D3`
- **THEN** nothing is reported
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names the cycle

### Requirement: Every state a scenario names is declared and reachable
`hodos check states` SHALL report a state a scenario names outside its entity's declared set, a non-terminal state with no
outbound transition and a state no chain of transitions from the initial one reaches.
#### Scenario: A state nobody declared
- **WHEN** an order declares `open`, `paid`, `closed` and a scenario says the order becomes `archived`
- **THEN** the finding names the scenario and `archived`

### Requirement: The same situation has one outcome
`hodos check outcomes` SHALL report two scenarios whose resolved precondition and trigger are equal and whose THEN assign
different values to one node.
#### Scenario: Two outcomes for one trigger
- **WHEN** two scenarios hold the same GIVEN and WHEN, one THEN sets the order `paid` and the other `closed`
- **THEN** one finding names both scenarios and the order's state

### Requirement: Every operation is specified and every named operation exists
`hodos check operations` SHALL report an operation of an API or message contract no requirement specifies, and an operation a
requirement names that no contract holds.
#### Scenario: An endpoint nobody specified
- **WHEN** the API description holds `DELETE /orders/{id}` and no requirement specifies it
- **THEN** the finding names the contract file and the operation

### Requirement: Every field a spec names agrees with the schema and the entity
`hodos check fields` SHALL report a field a requirement names that the schema or the entity lacks, or holds with another type
family or nullability.
#### Scenario: A field optional in the spec and required in the schema
- **WHEN** a requirement says the order's `note` may be empty and the schema declares it `NOT NULL`
- **THEN** the finding names the requirement, the column and both nullabilities

### Requirement: One concept has one set of values in every layer
`hodos check enums` SHALL report a value set that differs between the spec, the schema, the entity, the API schema and the copy keys.
#### Scenario: A status the API does not know
- **WHEN** the spec lists `open`, `paid`, `closed` and the API schema lists `open`, `paid`
- **THEN** the finding names both sources and `closed`

### Requirement: A removed requirement leaves nothing alive
`hodos check removed` SHALL report an operation, field or copy key still realizing a requirement a change removed.
#### Scenario: An endpoint outliving its requirement
- **WHEN** a change removed the requirement an operation realizes and the contract still holds the operation
- **THEN** the finding names the removed requirement and the operation

### Requirement: Every UI state has its text in every locale
`hodos check copy` SHALL report a UI state a requirement names that lacks a copy key in a configured locale.
#### Scenario: A message missing in one language
- **WHEN** the locales are `en` and `de` and the state `payment-failed` has a key only in `en`
- **THEN** the finding names the state and `de`

### Requirement: A user rule is a shape over the exported graph
`hodos check rules` SHALL export the graph as RDF and report every violation of the SHACL shapes the configuration names.
#### Scenario: A team's own rule
- **WHEN** a shape says every requirement mentions a term and one requirement mentions none
- **THEN** the finding names the requirement and the shape

### Requirement: A model check advises until its precision is measured
A check calling a model SHALL run only on pairs the deterministic gates cannot decide that share two resolved nodes or more.
It SHALL exit 0, and SHALL be refused as gating while its stored precision is under the configured floor
([0010](../../../docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
Recall from seeded mutants and precision from a labelled sample SHALL be stored per model and prompt version.
#### Scenario: A check set gating too early
- **WHEN** the floor is 0.9, the stored precision is 0.62 and the configuration sets the check gating
- **THEN** the run exits 2 naming the check, 0.62 and 0.9
#### Scenario: A prompt changed
- **WHEN** the prompt version differs from the one its stored precision names
- **THEN** the check runs as advisory whatever the configuration says
