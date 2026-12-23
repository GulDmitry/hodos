# advise Specification

## Purpose
Holds the recommendations hodos derives for restructuring a specification and the evidence each must name; read it before changing one.

## Requirements

### Requirement: A recommendation is derived from findings and graph metrics
`hodos advise` SHALL build every recommendation from the findings of the gates and from counts over the graph, and SHALL call no model.
The same tree SHALL give the same recommendations in the same order: by findings cleared, most first, then by id.
#### Scenario: The same tree twice
- **WHEN** `hodos advise` runs twice over an unchanged tree
- **THEN** both runs print the same recommendations in the same order

### Requirement: A recommendation names its evidence or says unmeasured
Every recommendation kind SHALL name the research section or the measurement its benefit rests on, or the word `unmeasured` with the
experiment that settles it. An unmeasured kind SHALL be printed under its own heading, after the measured ones.
#### Scenario: A kind with no measurement
- **WHEN** a recommendation kind has no recorded measurement
- **THEN** it is printed as `unmeasured`, naming its experiment, below every measured recommendation

### Requirement: A recommendation says what to change and what it clears
A recommendation SHALL name its kind, the nodes or files to change, the change in one sentence and the findings or the metric it
would clear. `--format json` SHALL print the same as one JSON document.
#### Scenario: A page with nine ambiguous references
- **WHEN** nine `ambiguous-reference` findings share one cause
- **THEN** one recommendation names the page, the change and those nine findings

### Requirement: Advise never edits a file
`hodos advise` SHALL write nothing to the tree and SHALL exit 0 whatever it recommends, 2 when it could not run.
#### Scenario: A tree with recommendations
- **WHEN** `hodos advise` prints four recommendations
- **THEN** no file of the tree has changed and the exit code is 0

### Requirement: An oversized or unaddressable node is advised to split
A node past its size budget, and a requirement `open` cannot return alone, SHALL give a `split-node` recommendation naming where
its text divides: its sub-headings, its rows or its sentences.
#### Scenario: A page holding forty decisions under one heading
- **WHEN** a page past its budget holds forty decision tables and no heading per decision
- **THEN** the recommendation names the page and one anchor per decision

### Requirement: An ambiguous short reference is advised to be qualified
A reference that resolves only by its scope while another scope declares the same short id SHALL give a `qualify-reference`
recommendation naming the qualified form.
#### Scenario: A section number two folders share
- **WHEN** `billing` and `shipping` both declare section 7 and a decision record mentions `§7` forty times
- **THEN** the recommendation names the record, the count and the form `Billing §7`

### Requirement: An id outside its owner is advised to move
Every `range-owner` finding SHALL give a `move-to-owner` recommendation naming the id, where it stands and the file that owns it.
#### Scenario: A split range
- **WHEN** `R31` to `R35` are declared outside the file the manifest gives them to
- **THEN** one recommendation names the five ids and both files

### Requirement: A fact kept in several places is advised to keep one source
Two index tables listing the same nodes, a term defined in more than one file, and a column restating a fact the graph holds
SHALL each give a `one-source` recommendation. It SHALL name the copies and the one to keep or to generate from.
#### Scenario: Two routing tables
- **WHEN** two pages each hold a table linking the same twelve parts
- **THEN** the recommendation names both tables and says which one the other is generated from
#### Scenario: A count column that drifted
- **WHEN** an index row says a part holds 12 requirements and the graph counts 19
- **THEN** the recommendation names the column and says to generate it

### Requirement: Colliding names are advised to be renamed or scoped
One prefix or name used for two node kinds SHALL give a `rename-collision` recommendation; an id shape declared in several files
and never mentioned across them SHALL give a `declare-local-scope` recommendation.
#### Scenario: One letter, two meanings
- **WHEN** `K2` names both a term and a decision
- **THEN** the recommendation names both declarations and asks for one new prefix
#### Scenario: Step numbers local to each change
- **WHEN** thirty change files each declare `T1` to `T5` and no file mentions another's
- **THEN** the recommendation is to declare `T` private to a change file

### Requirement: A deep path to content is advised to be flattened
A requirement more than one link from the entry page SHALL count towards a `flatten-index` recommendation naming the entry page,
the measured depth and the requirements behind it.
#### Scenario: Three hops to a requirement
- **WHEN** a requirement is reached only through three pages from the entry page
- **THEN** the recommendation names the chain and a one-level index as the change

### Requirement: A relation written as prose is advised to become an id list
A field of a field table whose text holds ids among other words SHALL give a `typed-field` recommendation, and a requirement with
no `tests` edge an `acceptance-link` recommendation; both are unmeasured until their ablation is recorded.
#### Scenario: A field mixing ids and prose
- **WHEN** a decision's `Applied in` field reads `mostly R3, and parts of section 4`
- **THEN** the recommendation names the field and the list `R3, §4`, under the unmeasured heading

### Requirement: A recommendation becomes measured only by a recorded ablation
A recommendation kind SHALL name a measurement only when a `nav` ablation applying it to a corpus is recorded with its paired
change and its standard error.
#### Scenario: An ablation is recorded
- **WHEN** the ablation of `split-node` is recorded with a paired gain in precision above its standard error
- **THEN** `split-node` is printed among the measured kinds, naming that measurement
