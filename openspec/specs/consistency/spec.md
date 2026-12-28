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
A term SHALL be scoped by its store folder `<layer>/<store>/`: one name defined in two stores SHALL NOT be reported.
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
#### Scenario: One word in two contexts
- **WHEN** `business/billing/glossary.md` and `business/shipping/glossary.md` define `ledger` differently
- **THEN** nothing is reported; two files of `business/billing` doing so give one finding

### Requirement: No superseded decision is cited
`hodos check supersession` SHALL report a mention of a decision a `supersedes` edge points at (`SupersessionGate`); a
cycle of such edges is the `cycles` gate's.
A mention inside the superseding decision itself, on a line also citing it, or dated by its profile SHALL NOT be reported;
a dated mention is exempt whatever its date, the gate comparing no date with the superseding decision's.
A profile giving no decision node SHALL give one notice and no finding.
#### Scenario: A citation of a replaced decision
- **WHEN** decision `D7` supersedes `D3` and a requirement cites `D3`
- **THEN** the finding names the requirement, `D3` and `D7`
#### Scenario: The successor names its predecessor
- **WHEN** `D7` supersedes `D3` and `D7` itself mentions `D3`
- **THEN** nothing is reported
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** nothing is reported by this gate: the `cycles` gate names the cycle
#### Scenario: Beside its successor
- **WHEN** `D7` supersedes `D3` and one line of a requirement cites both
- **THEN** nothing is reported for that line
#### Scenario: A dated answer
- **WHEN** `D7` supersedes `D3` and a line reads `answered on 2026-11-02 (D3)` under a pattern dating it
- **THEN** nothing is reported: the line states what held at its date

### Requirement: Every state a scenario names is declared and reachable
`hodos check states` SHALL report an undeclared state a scenario names, a dead end and a state no initial one reaches
(`StatesGate`). A dead end SHALL be a non-terminal state with no transition out; a state SHALL be reached through a chain of
transitions.
A profile giving no state node SHALL give one notice and no finding.
#### Scenario: A state nobody declared
- **WHEN** an order declares `open`, `paid`, `closed` and a scenario says the order becomes `archived`
- **THEN** the finding names the scenario and `archived`
#### Scenario: A dead end
- **WHEN** `shipped` is no terminal state of the order and no transition leaves it
- **THEN** the finding names `shipped`
#### Scenario: A state out of reach
- **WHEN** `open` is the order's one initial state and no chain of transitions from it reaches `lost`
- **THEN** the finding names `lost`
#### Scenario: A profile without states
- **WHEN** the profile declares no state node rule
- **THEN** nothing is reported and one notice says so

### Requirement: A clause names a state
A clause SHALL name a state by a code span after its entity's name, the case ignored, before the next entity's name on
that line (`StateNames`). A THEN negating it, by `not`, `never`, `no longer`, `cannot`, `nor` or `n't` before the span,
SHALL set no state; `states` still sees the name.
A state node SHALL carry the fields `entity`, `title` and `kind`, holding `initial` or `terminal`; a transition node the
fields `entity`, `from` and `to` (`Machines`).
#### Scenario: Two entities in one clause
- **WHEN** the order and the invoice declare states and a WHEN reads ``the invoice of the Order is `closed` ``
- **THEN** it names the order's state `closed` and no state of the invoice
#### Scenario: A negated outcome
- **WHEN** two scenarios hold one WHEN, one THEN sets the order `paid` and the other reads ``the order is not `closed` ``
- **THEN** `outcomes` reports nothing

### Requirement: The same situation has one outcome
`hodos check outcomes` SHALL report two scenarios in one situation setting one entity to two states (`OutcomesGate`).
A situation SHALL be the fields `given` and `when`, their mentions replaced by the nodes they resolve to and normalised as
a clause is (`Situations`); a clause holding a mention that resolves to no node SHALL leave its scenario out.
A precedence SHALL NOT silence a finding, an exemption with its reason SHALL. A profile giving no state node SHALL give one
notice and no finding.
#### Scenario: Two outcomes for one trigger
- **WHEN** two scenarios hold the same GIVEN and WHEN, one THEN sets the order `paid` and the other `closed`
- **THEN** one finding, at the later scenario, names both scenarios and the order
#### Scenario: Two triggers
- **WHEN** two scenarios hold the same GIVEN, the WHEN `the buyer pays` and `the buyer cancels`, and set the order to two states
- **THEN** nothing is reported
#### Scenario: An alias in one trigger
- **WHEN** two scenarios set the order to two states and differ only in naming one term by its name and by its alias
- **THEN** one finding names both scenarios and the order
#### Scenario: A term that does not resolve
- **WHEN** two scenarios hold one WHEN naming a term that resolves to no node, and set the order to two states
- **THEN** nothing is reported
#### Scenario: One word, two nodes
- **WHEN** two scenarios hold one WHEN whose word `ledger` resolves to a term of each one's capability, and set the order to two states
- **THEN** nothing is reported

### Requirement: Every operation is specified and every named operation exists
`operations` SHALL report an operation no requirement specifies and a named one no API holds (`OperationsGate`).
A requirement SHALL name one by a code span of its own lines or of its scenarios' holding a method and a path (`LayerTree`).
`layers.openapi` SHALL hold the globs of the API descriptions, none by default, in either place of the configuration (`ConfigurationReader`).
One only a requirement a pending change removes names SHALL be left to `removed` (`PendingRemovals`).
#### Scenario: An endpoint nobody specified
- **WHEN** the API description holds `DELETE /orders/{id}` and no requirement specifies it
- **THEN** the finding names the contract file and the operation
#### Scenario: An endpoint no contract holds
- **WHEN** a requirement names `POST /refunds` and no API description holds it
- **THEN** the finding names the requirement and the operation
#### Scenario: An endpoint a scenario names
- **WHEN** only a scenario of a requirement names `GET /orders`
- **THEN** the requirement specifies the operation
#### Scenario: No API description
- **WHEN** no glob of `layers.openapi` matches a file
- **THEN** nothing is reported and one notice says so
#### Scenario: An endpoint going with its removed requirement
- **WHEN** a pending change removes the requirement naming `GET /exports` and no API description holds it
- **THEN** nothing is reported

### Requirement: Every field a spec names agrees with the schema and the entity
`hodos check fields` SHALL report a field a layer lacks or contradicts (`FieldsGate`).
A layer SHALL contradict it by another type family or nullability.
A requirement SHALL name a field by a code span `<table>.<column>` of a table the layer holds; its line makes the field
optional by `may be empty`, required by `required` (`StatedNullability`).
The key `layers` SHALL hold `migrations` and `entities`, globs, none by default; with neither read, one notice.
#### Scenario: A field no layer holds
- **WHEN** a requirement names `orders.memo` and neither the schema nor the entity holds it
- **THEN** the finding names the requirement and the field
#### Scenario: A field optional in the spec and required in the schema
- **WHEN** a requirement says the order's `note` may be empty and the schema declares it `NOT NULL`
- **THEN** the finding names the requirement, the column and both nullabilities
#### Scenario: Two type families
- **WHEN** the schema holds `orders.total` as `NUMERIC` and the entity as a `String`
- **THEN** the finding names both sources and both families

### Requirement: One concept has one set of values in every layer
`hodos check enums` SHALL report a value set two layers hold differently (`EnumsGate`). The layers are spec, schema,
entity, API schema and copy. A requirement line SHALL list the spec's values as the code spans after `one of` (`StatedValues`); the
fields it names are one concept, each set compared case-folded with the spec's. A layer without the concept SHALL be
left out.
`enums.catalogs` SHALL map a concept to a key prefix, its values the next key segments (`CatalogLayer`).
#### Scenario: A status the API does not know
- **WHEN** the spec lists `open`, `paid`, `closed` and the API schema lists `open`, `paid`
- **THEN** the finding names both sources and `closed`
#### Scenario: A layer without the concept
- **WHEN** the schema holds `orders.status` as plain text and the entity and the spec list the same values
- **THEN** nothing is reported
#### Scenario: A status the copy lacks
- **WHEN** `enums.catalogs` maps `orders.status` to `order.status`, the catalog holds `order.status.open` and
  `order.status.paid`, and the spec lists `open`, `paid`, `closed`
- **THEN** the finding names the catalog and `closed`

### Requirement: A removed requirement leaves nothing alive
`hodos check removed` SHALL report an operation, field or copy key still realizing a requirement a change removed.
A node SHALL realize it by a resolved `specifies` edge; an archived change SHALL be left out (`RemovedGate`).
`layers.asyncapi` SHALL give a node `#message:<address>` per channel (`AsyncApiLayer`), `layers.proto` one
`#operation:/<package>.<Service>/<Method>` per rpc of a descriptor set (`ProtoLayer`).
#### Scenario: An endpoint outliving its requirement
- **WHEN** a change removed the requirement an operation realizes and the contract still holds the operation
- **THEN** the finding names the removed requirement and the operation
#### Scenario: An endpoint gone with its requirement
- **WHEN** a change removed the requirement and the contract no longer holds its operation
- **THEN** nothing is reported
#### Scenario: A message contract
- **WHEN** a message contract declares a channel
- **THEN** the graph gains one message node with its span

### Requirement: Every UI state has its text in every locale
`hodos check copy` SHALL report a UI state a requirement names lacking its copy key in a locale (`CopyGate`).
A state SHALL come from `layers.routes` (`RouteInventory`), keys from `layers.catalogs` (`CatalogLayer`), locales
from `locales`.
#### Scenario: A message missing in one language
- **WHEN** the locales are `en` and `de` and the state `payment-failed` has a key only in `en`
- **THEN** the finding names the state and `de`
#### Scenario: A message in every language
- **WHEN** a state has a key in every configured locale
- **THEN** nothing is reported
#### Scenario: A key no state uses
- **WHEN** a catalog holds a key no state uses
- **THEN** nothing is reported by this gate
#### Scenario: A catalog's locale
- **WHEN** a catalog is named `messages_de_CH.properties`
- **THEN** its keys are in the locale `de_CH`

### Requirement: A user rule is a shape over the exported graph
`hodos check rules` SHALL report every violation of the SHACL shapes of the files the key `rules` names, at its node's span
(`RulesGate`, `JenaShapes`).
The graph SHALL be RDF in the namespace `urn:hodos:graph:`: a node typed by its kind, each field a literal, each resolved
edge a triple named by its kind (`GraphRdf`).
With no shape named the gate SHALL report nothing and load no RDF class; a shape file that does not parse SHALL exit 2.
#### Scenario: A team's own rule
- **WHEN** a shape says every requirement mentions a term and one requirement mentions none
- **THEN** the finding names the requirement and the shape
#### Scenario: No shape named
- **WHEN** the key `rules` names no file
- **THEN** the gate reports nothing and builds no RDF runner
#### Scenario: A shape file that does not parse
- **WHEN** a shape file is not valid Turtle
- **THEN** the run exits 2 naming the file

### Requirement: A model check advises until its precision is measured
`hodos check meaning` SHALL ask a model only on undecided pairs sharing two resolved nodes or more (`ModelCheck`,
`Pairs`). Its findings SHALL be advisory, outside `hodos check`; `gating` naming `meaning` under `meaning.floor` SHALL
exit 2 (`Gating`, [0010](../../../docs/decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
Recall (`Mutants`) and precision SHALL be stored per model and prompt version (`PrecisionFile`).
#### Scenario: A check set gating too early
- **WHEN** the floor is 0.9, the stored precision is 0.62 and the configuration sets the check gating
- **THEN** the run exits 2 naming the check, 0.62 and 0.9
#### Scenario: A prompt changed
- **WHEN** the prompt version differs from the one its stored precision names
- **THEN** the check runs as advisory whatever the configuration says
#### Scenario: A pair sharing too little
- **WHEN** two requirements share fewer than two resolved nodes
- **THEN** the pair is not sent to the model
#### Scenario: A pair already decided
- **WHEN** a `duplicates` or `outcomes` finding names a pair
- **THEN** the pair is not sent to the model

#### Scenario: A finding of the model check
- **WHEN** the check reports a finding
- **THEN** the finding is marked advisory and the exit code is 0

### Requirement: Every cited command exists
`hodos check commands` SHALL report each target a cited command line names that no build file of the tree declares,
one finding naming the file, the line and the target (`CommandsGate`, `TextTargets`). A command line SHALL be a code
span or a line of a shell fenced block. A target holding a `<placeholder>` and a line of no known runner SHALL be
skipped; a tree holding no build file SHALL give one notice. The key `commands.known` SHALL name a target a plugin
brings, each with its reason.
#### Scenario: A task no build script registers
- **WHEN** a page cites the Gradle task publishDocs in a code span and no build script registers it
- **THEN** one finding names the page, its line and the task
#### Scenario: A placeholder target
- **WHEN** a page cites `make <target>`
- **THEN** nothing is reported

### Requirement: Every requirement id the code names is defined
`hodos check anchors` SHALL report each id a `code-mentions` pattern finds in the source roots that no node or more
than one node declares, one finding naming the source file, the line and the id (`AnchorsGate`, `JavaMentions`). A
profile declaring no code mention SHALL give one notice.
#### Scenario: An id no spec defines
- **WHEN** a comment in `Checkout.java` names `ABC-99` and no spec declares it
- **THEN** one finding names `Checkout.java`, the comment's line and `ABC-99`
#### Scenario: A defined id
- **WHEN** a comment names `ABC-42` and one requirement declares it
- **THEN** nothing is reported and the type holding the comment realizes that requirement

### Requirement: No edge kind forms a cycle
`hodos check cycles` SHALL report each strongly connected component of resolved edges of one kind, every kind but
`links` and `mentions`, that holds a cycle (`CyclesGate`). The finding names the kind and every id sorted, at the first
id's span; cycles sharing a node are one component. A `depends-on` component of containers only SHALL be advisory.
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names `supersedes`, `D3` and `D7`
#### Scenario: Pages linking each other
- **WHEN** two pages link each other
- **THEN** nothing is reported
#### Scenario: Two containers calling each other
- **WHEN** `Shop/Web` depends on `Shop/Api` and `Shop/Api` on `Shop/Web`
- **THEN** one advisory finding names `depends-on`, `Shop/Api` and `Shop/Web`
#### Scenario: Two cycles sharing a node
- **WHEN** `A` and `B` supersede each other and `A`, `C` and `D` supersede each other in a ring
- **THEN** one finding names `supersedes`, `A`, `B`, `C` and `D`

### Requirement: No page holds an unresolved marker
`hodos check markers` SHALL report each marker of the configured list found as a whole token of prose outside code,
one finding naming the file, the line and the id of the node holding it (`MarkersGate`). The key `markers` SHALL
replace the profile's list; an empty list SHALL give one notice.
#### Scenario: A marker in a requirement
- **WHEN** a requirement's text holds `TBD`
- **THEN** one finding names its file, its line and the requirement's id
#### Scenario: A marker written as code
- **WHEN** a page writes `TBD` inside a code span
- **THEN** nothing is reported

### Requirement: A build target is declared as its build file reads
A target SHALL be declared only as a build file's text reads, no build tool started (`TextTargets`,
`BuildDeclarations`). A `make` target is a rule of the Makefile and an `npm run` script a key of `scripts`. A Gradle
task is one a build script registers or Gradle's own, a project path an included project. A file under `build/`,
`out/`, `node_modules/` or a hidden folder SHALL declare none. A line naming another folder or a runner whose build
file the tree lacks SHALL name no target.
#### Scenario: A command run in another folder
- **WHEN** a page cites `make -C sub build` or `./gradlew build` in a tree holding only a Makefile
- **THEN** the line names no target
#### Scenario: A task registered under the build folder
- **WHEN** only `build/tmp/copy.gradle` registers the cited task `publish`
- **THEN** `publish` is not declared

### Requirement: An entity with states and no transition holds a value set
An entity whose layer gave states and no transition SHALL be read as a value set: its states SHALL give no dead end or
reach finding, and the run one notice naming the entity (`StatesGate`, `Machines`).
#### Scenario: A value set read as states
- **WHEN** the entity `order` has the states `open` and `paid` and no transition
- **THEN** no finding is reported and one notice says its states read as a value set

### Requirement: A concept is compared across mounts
With two mounts or more, one table and column read from two mounts SHALL be one concept (`Realisations`). Its value
sets SHALL agree, case folded, or `enums` reports the difference naming both mounts (`EnumsGate`); its type families
SHALL agree, or `fields` reports both (`FieldsGate`).
#### Scenario: A status the front end lacks
- **WHEN** mount `api` holds `order.status` as `open`, `paid`, `closed` and mount `web` as `open`, `paid`
- **THEN** the finding names mount `web`, mount `api` and `closed` missing
#### Scenario: One table in two mounts
- **WHEN** mount `api` holds `orders.total` as integer and mount `legacy` as text
- **THEN** the finding is `field `orders.total` is integer in mount `api` and text in mount `legacy``

### Requirement: SHALL against SHALL NOT is a contradiction without a model call
A pair where one requirement says `SHALL` and the other `SHALL NOT`, both followed by the same words up to the end of
the sentence or line, is a contradiction without a model call. A pair whose words differ goes to the model. The
finding of this rule SHALL be advisory whatever `gating` says (`ModelCheck`; unmeasured: its precision against
the 0010 labels is not yet read).
#### Scenario: SHALL against SHALL NOT
- **WHEN** two undecided requirements on the same two nodes say `SHALL` and `SHALL NOT` before the same words
- **THEN** the pair is reported as an advisory contradiction and the model is not called
#### Scenario: Another verb on the same targets
- **WHEN** two undecided requirements on the same two nodes say `SHALL hold` and `SHALL NOT delete`
- **THEN** the pair goes to the model
