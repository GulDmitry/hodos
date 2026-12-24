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
A requirement more than one link from the entry page SHALL count towards one `flatten-index` naming the entry page, the
depth and requirements behind it (`FlattenIndexRecommender`). The entry page is the configured `index`; the
depth is the shortest chain of links to the requirement's page.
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
