## MODIFIED Requirements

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
