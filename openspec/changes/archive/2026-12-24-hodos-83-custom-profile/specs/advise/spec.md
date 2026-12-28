## MODIFIED Requirements

### Requirement: An ambiguous short reference is advised to be qualified
A reference that resolves only by its scope while another scope declares the same short id SHALL give a `qualify-reference`
recommendation naming the qualified form (`QualifyReferenceRecommender`). Its qualifier is the shortest trailing folders no
other declaring path holds, else the file's path from its folder. The id MAY be namespaced; the owner SHALL be the file
declaring the target, and a mention written with a qualifier SHALL give none.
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
