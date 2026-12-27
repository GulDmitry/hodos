# advise Specification

## Purpose
Holds the recommendations hodos derives for restructuring a specification and the evidence each must name; read it before changing one.

## Requirements

### Requirement: A recommendation is derived from findings and graph metrics
`hodos advise` SHALL derive every recommendation from gate findings and graph counts, calling no model (`Recommender`).
The same tree SHALL give the same recommendations in the same order: by findings cleared, most first, then by kind, then by
targets (`Advice`). It SHALL read unexempted findings, frozen ones too; a graph count follows the same exemptions, as a `size`
finding for shared lines and a `navigability` one for depth (`AdviseCommand`). A gate's notice SHALL go to standard error.
#### Scenario: The same tree twice
- **WHEN** `hodos advise` runs twice over an unchanged tree
- **THEN** both runs print the same recommendations in the same order
#### Scenario: A frozen finding
- **WHEN** a page past its budget is frozen in `hodos-baseline.json`
- **THEN** `hodos advise` still names it
#### Scenario: A deep requirement on an exempt page
- **WHEN** `hodos.yml` exempts `b.md` from `navigability` and a requirement there is two links from the entry page
- **THEN** no `flatten-index` names it
#### Scenario: A root matching no document
- **WHEN** `hodos.yml` names the root `missing.md` and no such document exists
- **THEN** standard error says that root matches no document

### Requirement: A recommendation names its evidence or says unmeasured
Every recommendation kind SHALL name the research or measurement its benefit rests on, or `unmeasured` and the experiment
settling it (`Evidence`). An unmeasured kind SHALL be printed under its own heading, after the measured ones.
#### Scenario: A kind with no measurement
- **WHEN** a recommendation kind has no recorded measurement
- **THEN** it is printed as `unmeasured`, naming its experiment, below every measured recommendation

### Requirement: A recommendation says what to change and what it clears
A recommendation SHALL name its kind, the nodes or files to change, the change in one sentence and what it clears
(`Recommendation`). `--format json` SHALL print the same as one JSON document (`AdviceJson`). `hodos review` SHALL print
each finding `hodos check` reports with the recommendations clearing it beside it, then the others, as text or JSON, and
exit as `hodos check`, analysing nothing of its own (`Reviews`, `ReviewJson`, `ReviewCommand`).
#### Scenario: A page with nine ambiguous references
- **WHEN** nine `ambiguous-reference` findings share one cause
- **THEN** one recommendation names the page, the change and those nine findings
#### Scenario: A finding and its advice in one run
- **WHEN** `hodos review` runs over a tree holding a page past its budget with two parts apart
- **THEN** the page's `size` finding is printed with its `split-node` beside it and the exit code is 1

### Requirement: Advise never edits a file
`hodos advise` SHALL write nothing to the tree and SHALL exit 0 whatever it recommends, 2 when it could not run (`AdviseCommand`).
#### Scenario: A tree with recommendations
- **WHEN** `hodos advise` prints four recommendations
- **THEN** no file of the tree has changed and the exit code is 0

### Requirement: An oversized or unaddressable node is advised to split
An oversized node, and requirements `open` cannot return alone, SHALL get a `split-node` naming where to divide
(`SplitNodeRecommender`). Requirements on the same lines are the ones `open` cannot return alone. A page divides
at its parts, two or more on lines of their own; a page with fewer gets no `split-node`, its size finding standing alone. Parts with
headings of their own are advised to move to pages of their own; parts without are advised a heading each.
#### Scenario: A page holding forty decisions under one heading
- **WHEN** a page past its budget holds forty decision tables and no heading per decision
- **THEN** the recommendation names the page and one anchor per decision
#### Scenario: A page without two parts apart
- **WHEN** a page past its budget holds no part, one part, or parts sharing lines
- **THEN** no `split-node` names the page

### Requirement: A node divides at its own sentences
A node but a page SHALL divide at its own sentences (`OwnSentences`). Its headings and the lines of nodes nested in it are left
out; in a table row only the statement, its cell of the most words, is read.
#### Scenario: A requirement with scenarios past the node budget
- **WHEN** a requirement holding two scenarios passes the node budget
- **THEN** the recommendation names the sentences of its own text it divides at, none of its scenarios'
#### Scenario: A requirement of a heading and one sentence
- **WHEN** a requirement holding its heading and a one-sentence statement passes the node budget
- **THEN** no `split-node` names it
#### Scenario: A requirement row past the node budget
- **WHEN** a requirement row of an id cell, a statement and a status cell passes the node budget
- **THEN** the recommendation names the row and the sentences of its statement it divides at

### Requirement: An ambiguous short reference is advised to be qualified
A reference that resolves only by its scope while another scope declares the same short id SHALL give a `qualify-reference`
recommendation naming the qualified form (`QualifyReferenceRecommender`). Its qualifier is the scope's declared alias
(`SpecTree.aliases`), else the shortest trailing folders no other declaring path holds, else the file's path from its
folder. The owner SHALL be the file declaring the target; a qualified mention SHALL give none, an ambiguous one a form
per candidate.
#### Scenario: A section number two folders share
- **WHEN** `billing` and `shipping` both declare section 7 and a decision record mentions `§7` forty times
- **THEN** the recommendation names the record, the count and the form `billing §7`
#### Scenario: A section number two files of one folder share
- **WHEN** `billing/spec.md` and `billing/rules.md` both declare section 7 and a record mentions the first's
- **THEN** the form is `billing/spec §7`
#### Scenario: A namespaced section number, mentioned bare and qualified
- **WHEN** the folders `billing` and `shipping` declare `section:2`, `billing/01-overview.md` mentions `§2` and
  `shipping/01-overview.md` mentions `Ledger §2`
- **THEN** one recommendation names `billing/01-overview.md` and the form `billing §2`
#### Scenario: An alias
- **WHEN** `billing` and `shipping` declare `section:2`, `billing/01-overview.md` mentions `§2` bare and `billing`'s
  manifest declares the alias `Ledger`
- **THEN** the form is `Ledger §2`
#### Scenario: An ambiguity
- **WHEN** `glossary.md` mentions `§2` twice and `billing` and `shipping` both declare it
- **THEN** one recommendation names the glossary, the count 2 and one form for each folder

### Requirement: An id outside its owner is advised to move
Every `range-owner` finding SHALL give a `move-to-owner` recommendation naming the id, where it stands and the file that owns it
(`MoveToOwnerRecommender`).
#### Scenario: A split range
- **WHEN** `R31` to `R35` are declared outside the file the manifest gives them to
- **THEN** one recommendation names the five ids and both files

### Requirement: A fact kept in several places is advised to keep one source
Two index tables listing the same nodes, a term defined in more than one file, and a column restating a fact the graph holds
SHALL each give a `one-source` recommendation (`OneSourceRecommender`, `CopiedTables`, `CountColumns`). It SHALL name the
copies and the one to keep or to generate from.
#### Scenario: Two routing tables
- **WHEN** two pages each hold a table linking the same twelve parts
- **THEN** the recommendation names both tables and says which one the other is generated from
#### Scenario: A count column that drifted
- **WHEN** an index row says a part holds 12 requirements and the graph counts 19
- **THEN** the recommendation names the column and says to generate it

### Requirement: Colliding names are advised to be renamed or scoped
One prefix or name used for two node kinds SHALL give a `rename-collision` recommendation (`RenameCollisionRecommender`). An
id shape declared in several files and never mentioned across them SHALL give a `declare-local-scope` recommendation
(`DeclareLocalScopeRecommender`), unless the profile already declares each of its ids private to its file.
#### Scenario: One letter, two meanings
- **WHEN** `K2` names both a term and a decision
- **THEN** the recommendation names both declarations and asks for one new prefix
#### Scenario: Step numbers local to each change
- **WHEN** thirty change files each declare `T1` to `T5` and no file mentions another's
- **THEN** the recommendation is to declare `T` private to a change file
#### Scenario: Step numbers the profile already keeps in their file
- **WHEN** two change files each declare `T1` in a namespace whose scope is the change file
- **THEN** no `declare-local-scope` names `T`

### Requirement: A deep path to content is advised to be flattened
Every `navigability` depth finding SHALL count towards one `flatten-index` per entry page (`FlattenIndexRecommender`). It
names the configured `index` as the entry page and the requirements the findings name; where `index` names several
store indexes, the entry page is the index of the requirement's own store.
#### Scenario: Three hops to a requirement
- **WHEN** the `navigability` gate finds a requirement three links from the entry page
- **THEN** the recommendation names the entry page and the requirement and clears that finding
#### Scenario: A requirement under one of two store indexes
- **WHEN** `index` is `business/*/index.md` and a requirement of `business/a` lies three links deep
- **THEN** the recommendation names `business/a/index.md` and the requirement

### Requirement: A relation written as prose is advised to become an id list
A field holding ids among other words SHALL give a `typed-field` recommendation (`TypedFieldRecommender`). Under a
third ids, a field is prose and gives none. A requirement
with no `tests` edge SHALL give an `acceptance-link` one when the profile reads tests (`AcceptanceLinkRecommender`). Both
are unmeasured until their ablation is recorded.
#### Scenario: A field mixing ids and prose
- **WHEN** a decision's `Applied in` field reads `mostly R3, and parts of R4`
- **THEN** the recommendation names the field and the list `R3, R4`, under the unmeasured heading
#### Scenario: A requirement no test accepts
- **WHEN** a page holds two requirements and a test accepts only the first
- **THEN** an `acceptance-link` recommendation names the page and the second, under the unmeasured heading
#### Scenario: Prose
- **WHEN** a decision's `Why` field holds one id among twelve other words
- **THEN** nothing is recommended

### Requirement: A recommendation becomes measured only by a recorded ablation
A kind SHALL name a measurement only from its recorded `nav` ablation (`Advice`, `Measured`). The record,
`docs/measurements/advise/<kind>.yml`, holds the paired change and its standard error; a change within its error is no
effect, and one whose whole error interval lies below zero SHALL be printed `harmful`, not measured. The ablation applies
`flatten-index` alone, in memory (`RecommendationAblation`).
#### Scenario: An ablation is recorded
- **WHEN** the ablation of `split-node` is recorded with a paired change above its standard error
- **THEN** `split-node` is printed among the measured kinds, naming that record
#### Scenario: An ablation with no effect
- **WHEN** the recorded change of `typed-field` is within its standard error
- **THEN** `typed-field` is printed as measured with no effect
#### Scenario: An ablation that harms
- **WHEN** the recorded change of `split-node` is -0.05 with a standard error of 0.03
- **THEN** `split-node` is printed under `harmful`, after the unmeasured kinds
#### Scenario: A flattened index
- **WHEN** the `flatten-index` ablation applies to an entry page and two requirements of one page
- **THEN** the entry page gains one link to that page

### Requirement: A measurement record names what it ran on
A record SHALL name what it ran on (`MeasurementRecords`): its kind, change, error, each corpus at a commit or `private`,
the hodos commit, models, seeds and date. One missing a key SHALL be refused naming it.
#### Scenario: A record without its hodos commit
- **WHEN** a record names no `hodos` commit
- **THEN** reading it fails naming `hodos`

### Requirement: A fact page past its budget is advised to split by aggregate
A `size` finding on a page whose fact rows name two aggregates or more SHALL get a `split-by-aggregate` naming the
page and each aggregate with its fact count, the largest first (`SplitByAggregateRecommender`). It is unmeasured.
#### Scenario: A page of two aggregates
- **WHEN** `business/ordering/cart/facts.md` passes its budget and lists two facts of `Order` and one of `Invoice`
- **THEN** the recommendation is to split it by aggregate: `Order` (2 facts), `Invoice` (1 facts)

### Requirement: A capability's unspecified facts are advised to be specified
A capability whose fact page lists facts no requirement of its folder specifies SHALL get an `intent-coverage` naming
its spec, its fact page and the count of such facts of all (`IntentCoverageRecommender`). It is unmeasured.
#### Scenario: One fact of two unspecified
- **WHEN** a capability's fact page lists two operations and one requirement specifies one
- **THEN** the recommendation asks for requirements specifying the 1 of 2 facts

### Requirement: A deployment term in a business requirement is advised to move
A `layers` finding SHALL get a `move-between-layers` naming the sentence and the infrastructure store of the system
whose container the named instance runs (`MoveBetweenLayersRecommender`). It is unmeasured.
#### Scenario: A host in a business requirement
- **WHEN** a business requirement names the host `host1` and an instance on `host1` runs `Shop/Api`
- **THEN** the recommendation is to move the sentence to the store `infrastructure/shop`

### Requirement: A requirement of two subjects is advised to split
A requirement whose SHALL clauses sit on different subjects SHALL get a `split-subjects` naming the requirement and its
subjects (`SplitSubjectsRecommender`). Clauses split at stops, commas, `and` and `but`; a pronoun subject is ignored.
It is advisory and unmeasured, so `Recommenders.all` SHALL NOT hold it until its `nav` ablation is recorded.
#### Scenario: Two subjects
- **WHEN** a requirement says "The cache SHALL expire. The index SHALL rebuild."
- **THEN** the recommendation names the subjects `cache` and `index`
#### Scenario: The kind is off by default
- **WHEN** `hodos advise` runs over a tree with a two-subject requirement
- **THEN** no `split-subjects` is printed
