# profile Specification

## Purpose
Holds the configuration naming a profile, how a specification format is described as data and read into the graph, and the profile commands; read it before changing a profile.

## Requirements

### Requirement: A format is a profile chosen by configuration
A format SHALL be a YAML profile naming its `schema`, its own `version`, files, node rules, scopes, namespaces and mentions
([0008](/docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
The profile SHALL be named by the key `profile`, `openspec` the default (`Profiles`), and SHALL NOT be guessed from a folder or
a file name. A name SHALL find `profiles/<name>/profile.yml` beside `hodos.yml` first, then the built-in profile of that name.
#### Scenario: A profile hodos does not have
- **WHEN** the configuration names the profile `acme` and no built-in or file of that name exists
- **THEN** the run exits 2 naming `acme` and the profiles it has
#### Scenario: A profile beside the configuration
- **WHEN** the tree holds `profiles/acme/profile.yml` and the configuration names `acme`
- **THEN** the tree is read through that profile, and `acme` is listed among the profiles hodos has

### Requirement: The configuration is one file at the root of the tree
`hodos.yml` at the root of the tree a run reads SHALL be its one configuration, unless `--config` names another file (`ConfigurationReader`); no parent directory
SHALL be searched. A missing or empty file SHALL mean every default.
A key hodos does not know, a repeated key, a key without a value and a value of the wrong shape SHALL exit 2 naming the key
and the file.
#### Scenario: No configuration file
- **WHEN** the tree holds no `hodos.yml`
- **THEN** every gate runs on its defaults and the profile is `openspec`
#### Scenario: An unknown key
- **WHEN** `hodos.yml` holds the key `rots`
- **THEN** the run exits 2 naming `rots` and `hodos.yml`
#### Scenario: A file that is no mapping
- **WHEN** `hodos.yml` holds the list `- profile`
- **THEN** the run exits 2 naming `hodos.yml`

### Requirement: A profile is validated when it loads
Loading SHALL fail (`ProfileLoader`), naming what it refused and the file, on a key outside the schema `hodos-profile/1`, a
kind outside the graph's kinds, or a named group the pattern's place does not read. It SHALL also fail on a mention pattern
without its id group (`prefix` and `n` for `by-prefix`) and on a file id a rule names and no selector declares. It SHALL fail
on a namespace a rule names and none declares, and on a declared namespace no rule names.
#### Scenario: An unknown key
- **WHEN** a node rule holds the key `when`
- **THEN** loading fails naming `when` and the rule
#### Scenario: A kind the graph does not have
- **WHEN** a node rule holds `kind: story`
- **THEN** loading fails naming `story`
#### Scenario: A group no rule reads
- **WHEN** a mention pattern holds the named group `owner`
- **THEN** loading fails naming `owner`
#### Scenario: A mention without its id
- **WHEN** a mention pattern holds no group `id`
- **THEN** loading fails naming the pattern and `id`
#### Scenario: A file id nothing declares
- **WHEN** a node rule holds `in: parts` and the profile declares only the file id `part`
- **THEN** loading fails naming `parts`
#### Scenario: A namespace nothing declares
- **WHEN** a node rule holds `namespace: requirment` and the profile declares only `requirement`
- **THEN** loading fails naming `requirment`

### Requirement: Every user pattern runs in linear time
Every pattern of a profile SHALL be compiled by RE2/J (`ProfileLoader`); one it rejects SHALL fail loading, naming the pattern.
#### Scenario: A backreference
- **WHEN** a mention pattern holds a backreference
- **THEN** loading fails naming the pattern and what RE2/J refused

### Requirement: File selectors give each file its role
A file SHALL get the role of the first selector whose glob and header pattern match it (`FileSelectors`); a file matching
none SHALL give no node. A glob SHALL match the path from the root of the tree, `/` between its parts; a leading `**/` SHALL also match at the root.
A path or block an ignore rule matches SHALL give no node and no mention.
#### Scenario: A glob and a header
- **WHEN** a selector `part` has the glob `*/*.md` and a header pattern, and `billing/02-orders.md` starts with a matching comment
- **THEN** the file has the role `part` and the header's named groups as attributes
#### Scenario: A glob and another header
- **WHEN** `billing/02-orders.md` matches the glob of `part` and its header does not match the header pattern
- **THEN** the file does not get the role `part`
#### Scenario: An ignored folder
- **WHEN** an ignore rule holds `**/archive/**` and `billing/archive/old.md` declares `R3`
- **THEN** no node is built for it

### Requirement: Node rules turn structure into nodes
A node rule SHALL select headings, table rows, field tables, front matter, list items or fenced blocks of one file role.
It SHALL give each match one node of its declared kind, its id from the named column, pattern or heading, its fields from the
named cells (`NodeRules`).
A column SHALL be named by its header text or its position from 1; of a list, the first the table has SHALL be read.
A pattern's group `title` SHALL be the node's title; without a group `id` the id SHALL be the title's slug.
#### Scenario: A requirement row
- **WHEN** a rule selects table rows whose `Id` column matches `^R\d+$` and a row holds `R12`
- **THEN** one requirement node `R12` is built with that row's span and fields
#### Scenario: A row that is no requirement
- **WHEN** a row's `Id` column holds `n/a`
- **THEN** no node is built for it
#### Scenario: A column named by its header
- **WHEN** a rule names the column `Id` and the table has it third
- **THEN** the id is read from the third cell
#### Scenario: A numbered heading
- **WHEN** a heading `## 2. Orders` matches a rule's pattern with groups `id` and `title`
- **THEN** the node `2` carries the title `Orders` and spans its section

### Requirement: A rule holds only the keys its select reads
A node rule key or `id` key its select does not read SHALL fail loading, naming the key and the select (`SelectKeys`).
#### Scenario: A key the select does not read
- **WHEN** a `table-row` rule holds `pattern`
- **THEN** loading fails naming `pattern` and `table-row`

### Requirement: Scopes and namespaces say where an id lives and how far it reaches
A profile SHALL declare its scopes: the corpus, a folder, a file or a file of one role.
Each scope SHALL have one parent and SHALL be private when it does not export.
Per namespace, it SHALL declare the scope an id is declared in and the scope it reaches (`Scopes`).
A namespaced node's canonical id SHALL be `<declared-in scope>#<namespace>:<id>` (`NodeRules`).
A node's field `aliases`, split at commas, SHALL declare each alias as a further name of that node in its namespace (`Declaration`).
#### Scenario: A nested file is in its capability folder
- **WHEN** the namespace `local` is declared in a file scope whose parent is `folder`
- **THEN** an id of `billing/deltas/refund.md` reaches `billing`
#### Scenario: Two namespaces in one folder
- **WHEN** a page of `billing` declares section 7 and requirement 7 in two namespaces
- **THEN** they are two nodes with two canonical ids and no `duplicate-id`
#### Scenario: Sections unique per folder
- **WHEN** the namespace `section` is declared in and reaches `folder`
- **THEN** section 7 of `billing` and section 7 of `shipping` are two nodes with two canonical ids and no `duplicate-id`
#### Scenario: One folder declares a section twice
- **WHEN** two pages of `billing` each declare section 7
- **THEN** one `duplicate-id` diagnostic names both spans
#### Scenario: A mention of an alias
- **WHEN** the term `ledger` holds the field `aliases` with `book, journal` and a page mentions `journal` in the namespace `term`
- **THEN** the mention binds to `ledger`

### Requirement: A manifest declares the prefixes and ranges a file owns
A namespace SHALL be able to take its prefixes and id ranges from a manifest file by a JSON Pointer (`Manifest`).
An id declared outside its owner SHALL be one `range-owner` finding (`RangeOwners`).
The finding SHALL name the id, the declaring file and the owning file.
A prefix SHALL apply only to the declarations under its manifest's folder.
An id SHALL compare with a range by its number, whatever its length (`Prefix`).
#### Scenario: An id in the wrong file
- **WHEN** the manifest gives `R1` to `R20` to `03-rules.md` and `R12` is declared in `07-notes.md`
- **THEN** one `range-owner` finding names `R12` and both files
#### Scenario: An id in its own file
- **WHEN** the manifest gives `R1` to `R20` to `03-rules.md` and `R12` is declared there
- **THEN** nothing is reported
#### Scenario: An id of another folder
- **WHEN** the manifest of `billing` gives `R1` to `R20` to `03-rules.md` and `R12` is declared in `shipping`
- **THEN** nothing is reported

### Requirement: A manifest prefix is declared by a node rule
A manifest prefix no node rule of its namespace declares SHALL fail loading, naming the prefix (`Manifest`).
A rule SHALL declare a prefix when its id pattern accepts the prefix followed by one to nine digits.
#### Scenario: A prefix no rule declares
- **WHEN** the manifest names the prefix `D` for the namespace `requirement` and its rules declare only `R`
- **THEN** loading fails naming `D`
#### Scenario: A fixed-width id pattern
- **WHEN** the manifest names the prefix `R` and the rule's id pattern is `^R\d{3}$`
- **THEN** loading succeeds

### Requirement: Mentions are patterns mapped to a namespace and an edge kind
A mention rule SHALL scan inline text outside code for its pattern and give one edge of its kind per id; a range SHALL expand
to every id it spans (`MentionScan`). A mention SHALL resolve or be on a mention rule's `allow` list (`ReferencesGate`).
An id inside a longer word SHALL give no mention; a pattern matching empty text SHALL fail loading; a group `date` SHALL
date the edge. A lookup SHALL be one hash access by namespace and name (`ScopeGraph`).
#### Scenario: A bare id and a range
- **WHEN** a sentence holds `R3` and `R5–R7`
- **THEN** four mentions are built: `R3`, `R5`, `R6` and `R7`, each with the span of its text
#### Scenario: An id inside code
- **WHEN** `R3` stands in a fenced block or in backticks
- **THEN** no mention is built
#### Scenario: An id inside a longer word
- **WHEN** a sentence holds `PR3` and `R3x`
- **THEN** no mention is built
#### Scenario: Ten thousand mentions
- **WHEN** two hundred files hold ten thousand mentions of their declared ids
- **THEN** every mention resolves, and the task `mentionBudget` fails past its recorded budget
#### Scenario: A dated mention
- **WHEN** the pattern `(?P<date>\d{4}-\d{2}-\d{2}) \((?P<id>D\d+)\)` matches `2026-11-02 (D3)`
- **THEN** the mention of `D3` carries `dated` `2026-11-02`

### Requirement: A field table maps a field to a typed edge
A field rule SHALL turn the ids in a named field of a field table into edges of its kind, limited to its target kinds, carrying
its declared attributes (`FieldTables`). An attribute such as precedence SHALL be data on the edge and SHALL NOT change a
resolution.
#### Scenario: A decision naming what it replaces
- **WHEN** decision `D7` holds the field `Supersedes` with `D3` and the rule declares `precedence: newer-wins`
- **THEN** one `supersedes` edge runs from `D7` to `D3` carrying that attribute
#### Scenario: An id of another kind
- **WHEN** the field `Supersedes` targets decisions and names the requirement `R12`
- **THEN** no edge is built and one `field-target` finding names `Supersedes` and `R12`
#### Scenario: Three ids in one field
- **WHEN** the field `Supersedes` holds `D3, D4 and D5`
- **THEN** three edges are built, each with the span of its id

### Requirement: What a profile cannot express is a named hook
A profile SHALL list each Java hook it needs by name under `hooks`.
A hook SHALL be found by `ServiceLoader` (`InstalledHooks`),
and a listed hook that is not installed SHALL fail loading, naming it.
A hook (`Hook`) SHALL be given a file, its role and the nodes its rules built, and SHALL return the file's nodes and the edges it
adds (`FileNodes`).
A profile SHALL hold no conditional, variable or loop, and a built-in profile SHALL list three hooks at most.
#### Scenario: A hook that is not installed
- **WHEN** a profile lists the hook `delta-headers` and no such hook is installed
- **THEN** loading fails naming `delta-headers`
#### Scenario: A hook replacing nodes
- **WHEN** a hook returns no node for a file whose heading rule built one
- **THEN** the graph holds no node of that file, and the hook's kinds are kinds of the tree
#### Scenario: The built-in profile's hooks
- **WHEN** the profile `openspec` is loaded
- **THEN** it lists three hooks at most

### Requirement: OpenSpec is a built-in profile
The profile `openspec` SHALL build one capability per spec, whatever its level-one heading says, with the text under its
`## Purpose` (`CapabilityPurpose`), one requirement per `### Requirement:` heading and one scenario per `#### Scenario:`
with its WHEN and THEN clauses (`ScenarioClauses`). It SHALL build one change per change folder holding a `proposal.md`,
whatever its headings, pointing at each requirement its deltas name (`ChangeDeltas`).
#### Scenario: A spec with two requirements
- **WHEN** `specs/check/spec.md` holds two requirements with three scenarios between them
- **THEN** the graph holds the capability `check`, two requirements and three scenarios, each with its heading path
#### Scenario: A scenario's clauses
- **WHEN** a scenario holds a WHEN, an AND and a THEN line
- **THEN** its field `when` holds the first two clauses and its field `then` the last
#### Scenario: A spec titled in words
- **WHEN** `openspec/specs/cli-init/spec.md` opens with `# CLI Init Specification`
- **THEN** its capability is `cli-init#capability:cli-init` and no `unmatched-structure` names the heading
#### Scenario: An archived change
- **WHEN** an archived change modified one requirement and added another
- **THEN** one change node points at both
#### Scenario: A proposal without a title
- **WHEN** a change's `proposal.md` opens with `## Why` and its delta modifies a requirement a spec holds
- **THEN** the change node exists and its edge is resolved
#### Scenario: A Purpose heading below level two
- **WHEN** a spec has no `## Purpose` and a requirement holds `#### Purpose`
- **THEN** its capability has no field `purpose`

### Requirement: A structure no rule claims is reported
A heading or table no rule claims SHALL be one `unmatched-structure` diagnostic (`Unmatched`).
It holds for a file with a role, in a list item or not, when no node rule and no ignore rule claims it.
The diagnostic stands on its first line.
It SHALL name the heading's text or the header's cells joined by ` | `.
A rule SHALL claim the heading its node starts at; a table-row rule SHALL claim the table its node ends in, and a field-table
rule the first table of its node's span (`Built`).
#### Scenario: A table in a new shape
- **WHEN** a part gains a table whose header matches no rule
- **THEN** one `unmatched-structure` finding names the file and the table's line
#### Scenario: A heading and a table inside a list item
- **WHEN** a list item holds the heading `Owners` and a table no rule claims
- **THEN** one `unmatched-structure` finding names each
#### Scenario: OpenSpec's own shape
- **WHEN** hodos's own specs and changes are read through the profile `openspec`
- **THEN** no `unmatched-structure` finding exists

### Requirement: A profile is tested against fixtures
`hodos profile test` SHALL build each folder under the profile's `fixtures/` and compare its graph with the fixture's
`expected.graph.yml` (`Fixtures`, `GraphYaml`, `ProfileTestCommand`). It SHALL exit 1 naming each node, edge or diagnostic that
is missing, extra or changed, and exit 0 printing nothing when every fixture equals its expected graph.
An entry of one id whose fields changed SHALL be named once, as changed.
`--coverage` SHALL list every rule no fixture fires.
#### Scenario: A rule that stopped matching
- **WHEN** a fixture expects the node `R12` and the profile no longer builds it
- **THEN** the exit code is 1 and the output names `R12` as missing
#### Scenario: A node whose title changed
- **WHEN** a fixture expects `R2` titled `Paid twice` and the profile builds `R2` titled `Paid once`
- **THEN** the output names `R2` once, as changed
#### Scenario: A rule no fixture fires
- **WHEN** `--coverage` is given and no fixture fires the mention rule `/mentions/1`
- **THEN** the output lists `/mentions/1`

### Requirement: A profile is drafted from a tree and nothing is written
`hodos profile suggest` SHALL count id shapes, table headers, heading numbering and first-line headers of a tree's
Markdown and print a draft profile with the hit count of each rule (`Counts`, `Draft`, `ProfileSuggestCommand`). It SHALL
write no file, and one tree SHALL give one draft.
#### Scenario: A tree of requirement tables
- **WHEN** forty table rows of a tree start with a cell matching `R<number>`
- **THEN** the draft holds a table-row node rule for that pattern with the count 40, and the tree is unchanged

### Requirement: A scope a rule names is declared
Loading SHALL fail on a broken scope (`ScopeLint`).
It SHALL name the scope or file id and its place, on:
- a scope a rule names and none declares;
- a `reach` that holds no `declared-in`, a scope that is its own ancestor, or one with a parent and no `from`;
- a `from` that is no directory, file or file of one role, or a source file id none declares;
- a namespace a node rule names whose `declared-in` or `reach` is outside the scope chain of the rule's role (`NamespaceChains`).
#### Scenario: A scope nothing declares
- **WHEN** a namespace is `declared-in: folde` and the profile declares only `corpus` and `folder`
- **THEN** loading fails naming `folde`
#### Scenario: A reach below its declaration
- **WHEN** a namespace is declared in `corpus` and reaches `folder`
- **THEN** loading fails naming `folder`
#### Scenario: A namespace outside the chain of its role
- **WHEN** a rule of the role `part` names the namespace `task`, declared in a scope of change files only
- **THEN** loading fails naming `task` and `part`

### Requirement: A manifest entry is a prefix or a mapping with one
A manifest entry SHALL be a prefix or a mapping holding `prefix`; any other entry SHALL fail reading, naming it (`Manifest`).
#### Scenario: An entry of another shape
- **WHEN** a manifest entry is the mapping `{from: 1}`
- **THEN** reading fails naming that entry

### Requirement: A rule is named by its JSON Pointer
A rule SHALL be named by its JSON Pointer into the profile: `/nodes/<i>`, `/nodes/<i>/fields/<name>`, `/mentions/<i>`
(`RuleCoverage`). A node rule SHALL fire when it built a node, a field rule when an edge of its kind left a node of its rule,
a mention rule when an edge's text matches its pattern.
#### Scenario: A field no fixture uses
- **WHEN** a decision rule declares the fields `Supersedes` and `Amends` and a fixture fills only `Supersedes`
- **THEN** `/nodes/0/fields/Amends` is the one field rule that did not fire
#### Scenario: Two rules of one kind and field
- **WHEN** two decision rules each declare `Supersedes` and only a node of the second fills it
- **THEN** `/nodes/1/fields/Supersedes` fires and `/nodes/0/fields/Supersedes` does not

### Requirement: A profile reads a tree in one pass of stages
A tree SHALL be read through its profile in one fixed order (`ProfileReader`). The stages are file roles, manifests, scope
chains, node rules, hooks, declarations, one scope graph of every file, mentions, field tables, range owners (`TreeNodes`,
`FileNodes`, `Links`).
The page facts of every `.md` file SHALL be kept apart from the profile's facts.
A mention on a row a field table reads SHALL give no `mentions` edge: the field's edge stands for it (`FieldRows`).
#### Scenario: A field naming a decision
- **WHEN** decision `D7` holds the field `Supersedes` with `D3`
- **THEN** the graph holds one `supersedes` edge from `D7` to `D3` and no `mentions` edge for that row
#### Scenario: A qualified mention across folders
- **WHEN** a page of `shipping` mentions `Ledger R1` and the manifest of `billing` gives it the alias `Ledger`
- **THEN** the mention binds to `billing`'s requirement `R1`

### Requirement: A heading's node carries its heading path
A node a heading rule builds SHALL carry the field `path`: the heading texts from the top down to its own, joined by ` > `
(`HeadingSelect`).
#### Scenario: A heading path
- **WHEN** `### 2.1 Refunds` stands under `## 2. Orders` under `# 1 Billing`
- **THEN** its node's path is `1 Billing > 2. Orders > 2.1 Refunds`

### Requirement: A folder scope is the first folder below its prefix
A `from: directory` scope SHALL be the first folder below the first of its `under` prefixes the file's path starts with, else
the file's first folder under the tree root (`ScopeIds`).
#### Scenario: A capability folder below a prefix
- **WHEN** a folder scope holds `under: [openspec/specs/]` and a file is `openspec/specs/check/spec.md`
- **THEN** the file is in the scope `check`

### Requirement: OpenSpec ids follow the capability folder
A capability's id SHALL be `<capability>#capability:<capability>`, a requirement's `<capability>#requirement:<title slug>`,
a scenario's `<requirement id>/<title slug>` and a change's `<folder above>#change:<change folder>` (`OpenSpecProfile`).
#### Scenario: A scenario's id
- **WHEN** the capability `check` holds the requirement `A link reaches a file` with the scenario `A broken link`
- **THEN** the scenario's id is `check#requirement:a-link-reaches-a-file/a-broken-link`

### Requirement: A hook's edge joins two nodes
An edge a hook returns whose `from` or `to` is no node of the tree SHALL be unresolved and SHALL give one
`dangling-reference` naming its reference (`TreeNodes`). An edge whose attribute `declares` is `true` names the node it
creates, as an OpenSpec ADDED delta does: unresolved, it SHALL give no diagnostic.
#### Scenario: A delta naming no requirement
- **WHEN** a change's delta modifies `A route is gone` and no spec holds that requirement
- **THEN** its edge is unresolved and one `dangling-reference` names `Requirement: A route is gone`
#### Scenario: A change folder without a proposal
- **WHEN** a change folder holds a delta and no `proposal.md`
- **THEN** each edge of the delta is unresolved and gives one `dangling-reference`
#### Scenario: A requirement a change adds
- **WHEN** an active change's delta adds `A route is new` and no spec holds it yet
- **THEN** its edge is unresolved and no `dangling-reference` names it

### Requirement: A profile test without its fixtures is a usage error
`hodos profile test` SHALL exit 2 naming the missing path when the profile has no `fixtures/` folder or a fixture has no
`expected.graph.yml` (`Fixtures`).
#### Scenario: A fixture without its expected graph
- **WHEN** the fixture `rows` holds no `expected.graph.yml`
- **THEN** the exit code is 2 and the error names `fixtures/rows/expected.graph.yml`

### Requirement: An ignore rule claims a heading or a table
An ignore rule SHALL claim each heading its `heading` pattern matches, and each table whose header cells, joined by ` | `,
its `table` pattern matches, of the role its `in` names or of every role (`Unmatched`).
Its `in` SHALL name a declared file id and its patterns SHALL compile, else loading fails naming it (`IgnoreLint`).
The profile `openspec` SHALL ignore a spec's level-two headings but delta headings, and a change's headings and tables.
#### Scenario: An ignored table header
- **WHEN** an ignore rule holds `table: '^Owner \| Team$'` and a part gains that table
- **THEN** nothing is reported
#### Scenario: An ignore rule of an undeclared role
- **WHEN** an ignore rule holds `in: parts` and the profile declares only the file id `part`
- **THEN** loading fails naming `parts`
#### Scenario: A prose section of an OpenSpec spec
- **WHEN** an OpenSpec spec holds `## Why` after its requirements
- **THEN** nothing is reported for it

### Requirement: An OpenSpec rename points the change at the new id
A `FROM:` and `TO:` pair of a `## RENAMED Requirements` section SHALL point the change at the requirement's new title.
The edge's attribute `renamed-from` SHALL hold the old id; a `FROM:` without its `TO:` SHALL give no edge (`ChangeDeltas`).
#### Scenario: A renamed requirement
- **WHEN** a change's `RENAMED` section holds `FROM:` `Old rule` and `TO:` `New rule`
- **THEN** the change points at `New rule`, its edge naming `Old rule`'s id as `renamed-from`

### Requirement: A heading's node spans its section
A heading or field-table node SHALL span its heading's section, to the next heading of its level or higher (`Placed`).
#### Scenario: Text after a field table
- **WHEN** a decision's field table is followed by a paragraph and a `###` heading before the next `##` heading
- **THEN** the decision's node spans both, up to the line before the next `##` heading

### Requirement: The OpenSpec profile reads a glossary
A file `glossary.md` read by the profile `openspec` SHALL give one term node per table row, in the corpus-wide namespace `term`.
Its id and field `title` SHALL be the column Term, its fields `aliases` and `definition` the columns Aliases and Definition,
each header in any case.
No heading of a glossary SHALL be reported as unmatched (`profiles/openspec/profile.yml`).
#### Scenario: A glossary row
- **WHEN** `openspec/glossary.md` holds the row `ledger`, `book, journal`, `The book of all postings.`
- **THEN** the graph holds the term `#term:ledger` with that title, those aliases and that definition, and no diagnostic
#### Scenario: A glossary in lower case without aliases
- **WHEN** `docs/glossary.md` holds a table `term | definition` with the row `ledger`, `The book of all postings.`
- **THEN** the graph holds the term `#term:ledger` and no diagnostic

### Requirement: A profile gives its format's default roots and exemptions
A profile's `defaults` SHALL give the roots and the exemptions a tree of its format starts from (`ProfileDefaults`).
The key `roots` or `exempt` of the configuration, when written, SHALL replace that default; with neither the roots SHALL be `README.md`
(`ConfigurationReader`). The profile `openspec` SHALL root every spec, every active change and every entry file, and SHALL
exempt archived changes from every gate: OpenSpec finds a spec by its folder, and an archive is never edited.
#### Scenario: An active change nothing links
- **WHEN** a tree has no `hodos.yml` and nothing links `openspec/changes/abc-42/proposal.md`
- **THEN** `reachable` reports nothing for it
#### Scenario: A finding in an archived change
- **WHEN** a tree has no `hodos.yml` and an archived change's delta names a requirement no spec holds
- **THEN** nothing is reported for it
#### Scenario: Roots written in the configuration
- **WHEN** `hodos.yml` names the roots `[AGENTS.md]`
- **THEN** the roots are `AGENTS.md` alone

### Requirement: An OpenSpec scenario's clauses are read from its lines
A `GIVEN`, `WHEN` or `THEN` line SHALL give its field. An `AND` line SHALL join the clause before it on a new line.
A `WHEN`, `THEN` or `AND` inside a clause's line SHALL start a clause of its own, one inside a code span never; a code
span SHALL keep its backticks (`ScenarioClauses`).
#### Scenario: A THEN on the line of its WHEN
- **WHEN** a scenario's one line is `**WHEN** a page links a folder **THEN** nothing is reported`
- **THEN** its field `when` holds `a page links a folder` and its field `then` `nothing is reported`
#### Scenario: An AND inside a code span
- **WHEN** a WHEN line holds `` `A AND B` ``
- **THEN** its field `when` holds `` `A AND B` `` in one clause
#### Scenario: A GIVEN line
- **WHEN** a scenario holds a GIVEN and an AND line, then one line holding a WHEN and a THEN
- **THEN** its field `given` holds the first two clauses, its fields `when` and `then` one each

### Requirement: The OpenSpec profile exempts a changelog from size
The profile `openspec` SHALL exempt every `CHANGELOG.md` from `size` (`ProfileDefaults`).
A changelog grows by a section per release, and a tool often writes its entries from change files.
#### Scenario: A long changelog
- **WHEN** a tree has no `hodos.yml` and its `CHANGELOG.md` holds 605 lines and a sentence of 47 words
- **THEN** `size` reports nothing for it

### Requirement: A symbolic link to a page is read once
A symbolic link inside the tree to a file inside the tree SHALL NOT be read as a page of its own: its target is the page
(`DirectoryTree`).
#### Scenario: An agent file linked to another
- **WHEN** `CLAUDE.md` is a symbolic link to `AGENTS.md` and `AGENTS.md` holds a sentence over its budget
- **THEN** one finding names `AGENTS.md` and none names `CLAUDE.md`

### Requirement: An entry file found by its name is a root
The profile `openspec` SHALL root each folder's entry file. An entry file is one a host, a site generator or an agent
finds by its name: `README.md`, `index.md`, `CHANGELOG.md`, `AGENTS.md`, `SKILL.md`, `SECURITY.md`, `CONTRIBUTING.md`,
`CODE_OF_CONDUCT.md` and `SUPPORT.md` (`profiles/openspec/profile.yml`).
#### Scenario: A folder's entry file nothing links
- **WHEN** a tree has no `hodos.yml`, nothing links `docs/README.md` or `CHANGELOG.md`, and `docs/README.md` links `docs/guide.md`
- **THEN** `reachable` reports nothing for the three

### Requirement: A file a program opens is exempt from reach
The profile `openspec` SHALL exempt from `reachable` each file a test, a program or a schema opens, not a reader. These are
the files under a `fixtures` folder, under `src/*/resources` and under a schema's `templates`
(`profiles/openspec/profile.yml`).
#### Scenario: A test fixture nothing links
- **WHEN** a tree has no `hodos.yml` and nothing links `test/fixtures/out.md` or `src/test/resources/brief.md`
- **THEN** `reachable` reports nothing for them

### Requirement: An ignore rule may name heading levels and an exception
A heading ignore rule naming `levels` SHALL claim only headings of those levels, and one naming `except` SHALL claim no
heading that pattern matches (`Unmatched`).
#### Scenario: A heading at a level the rule leaves
- **WHEN** an ignore rule holds `heading: '.*'` and `levels: [2]`, and a part gains the heading `### Why`
- **THEN** one `unmatched-structure` diagnostic names `Why`
#### Scenario: A heading the rule excepts
- **WHEN** an ignore rule holds `heading: '.*'` and `except: '^ADDED Requirements$'`, and a part gains `## ADDED Requirements`
- **THEN** one `unmatched-structure` diagnostic names `ADDED Requirements`

### Requirement: A column header matches whatever its case
A column named by its header text SHALL match a header cell holding that text in any case (`Columns`).
#### Scenario: A header in lower case
- **WHEN** a rule names the column `Term` and the table's header is `term | definition`
- **THEN** each row gives one node, its id read from the first cell

### Requirement: A profile names the ids written in code
A profile MAY declare `code-mentions`, each a `pattern` and an optional `namespace`. Each match in the source roots
SHALL become a `realizes` edge from the code symbol of the type holding it to the one node declaring the id, resolved
only when exactly one does (`CodeFacts`, `JavaMentions`). The `openspec` profile SHALL declare none.
#### Scenario: An id in a comment
- **WHEN** the profile declares `code-mentions: [{pattern: 'ABC-[0-9]+'}]` and a comment of `Cart` names `ABC-42`
- **THEN** the graph holds a `realizes` edge from `Cart` to the node declaring `ABC-42`
