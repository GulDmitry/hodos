## MODIFIED Requirements

### Requirement: An ambiguous short reference is advised to be qualified
A reference that resolves only by its scope while another scope declares the same short id SHALL give a `qualify-reference`
recommendation naming the qualified form (`QualifyReferenceRecommender`). Its qualifier is the shortest trailing folders no
other declaring path holds, else the file's path from its folder.
#### Scenario: A section number two folders share
- **WHEN** `billing` and `shipping` both declare section 7 and a decision record mentions `§7` forty times
- **THEN** the recommendation names the record, the count and the form `billing §7`
#### Scenario: A section number two files of one folder share
- **WHEN** `billing/spec.md` and `billing/rules.md` both declare section 7 and a record mentions the first's
- **THEN** the form is `billing/spec §7`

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
One prefix or name used for two node kinds SHALL give a `rename-collision` recommendation (`RenameCollisionRecommender`); an
id shape declared in several files and never mentioned across them SHALL give a `declare-local-scope` recommendation
(`DeclareLocalScopeRecommender`).
#### Scenario: One letter, two meanings
- **WHEN** `K2` names both a term and a decision
- **THEN** the recommendation names both declarations and asks for one new prefix
#### Scenario: Step numbers local to each change
- **WHEN** thirty change files each declare `T1` to `T5` and no file mentions another's
- **THEN** the recommendation is to declare `T` private to a change file

### Requirement: A deep path to content is advised to be flattened
Every `navigability` depth finding SHALL count towards one `flatten-index` naming the entry page and the requirements the
findings name (`FlattenIndexRecommender`). The entry page is the configured `index`.
#### Scenario: Three hops to a requirement
- **WHEN** the `navigability` gate finds a requirement three links from the entry page
- **THEN** the recommendation names the entry page and the requirement, clears that finding and gives a one-level index as the change

### Requirement: A relation written as prose is advised to become an id list
A field of a field table whose text holds ids among other words SHALL give a `typed-field` recommendation
(`TypedFieldRecommender`), and a requirement with no `tests` edge, where the profile reads tests, an `acceptance-link`
recommendation (`AcceptanceLinkRecommender`); both are unmeasured until their ablation is recorded.
#### Scenario: A field mixing ids and prose
- **WHEN** a decision's `Applied in` field reads `mostly R3, and parts of R4`
- **THEN** the recommendation names the field and the list `R3, R4`, under the unmeasured heading
#### Scenario: A requirement no test accepts
- **WHEN** a page holds two requirements and a test accepts only the first
- **THEN** an `acceptance-link` recommendation names the page and the second, under the unmeasured heading

### Requirement: A recommendation becomes measured only by a recorded ablation
A recommendation kind SHALL name a measurement only when a `nav` ablation applying it to a corpus is recorded under
`docs/measurements/advise/<kind>.yml` with its paired change and its standard error (`Advice`, `Measured`). A change within
its error SHALL be printed as no effect; one whose whole error interval lies below zero SHALL be printed `harmful`, not
measured. The ablation applies `flatten-index` alone, in memory (`RecommendationAblation`).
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

## ADDED Requirements

### Requirement: A measurement record names what it ran on
A record under `docs/measurements/advise/` SHALL name its kind, change, error, each corpus at a commit or `private`, the
hodos commit, the models, the seeds and the date; a record missing one SHALL be refused naming the key
(`MeasurementRecords`).
#### Scenario: A record without its hodos commit
- **WHEN** a record names no `hodos` commit
- **THEN** reading it fails naming `hodos`
