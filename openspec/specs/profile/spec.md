# profile Specification

## Purpose
Holds the configuration naming a profile, how a specification format is described as data and read into the graph, and the profile commands; read it before changing a profile.

## Requirements

### Requirement: A format is a profile chosen by configuration
A format SHALL be a YAML profile naming its `schema`, its own `version`, files, node rules, scopes, namespaces and mentions
([0008](/docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
The profile SHALL be named by the key `profile`, `openspec` the default (`Profiles`), and SHALL NOT be guessed from a folder or
a file name.
#### Scenario: A profile hodos does not have
- **WHEN** the configuration names the profile `acme` and no built-in or file of that name exists
- **THEN** the run exits 2 naming `acme` and the profiles it has

### Requirement: The configuration is one file at the root of the tree
`hodos.yml` at the root of the tree a run reads SHALL be its one configuration (`ConfigurationReader`); no parent directory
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
A profile SHALL declare its scopes (corpus, folder, file, section, each with one parent, private when it does not export) and, per
namespace, the scope an id is declared in and the scope it reaches.
#### Scenario: Sections unique per folder
- **WHEN** the namespace `section` is declared in and reaches `folder`
- **THEN** section 7 of `billing` and section 7 of `shipping` are two nodes with two canonical ids

### Requirement: A manifest declares the prefixes and ranges a file owns
A namespace SHALL be able to take its prefixes and id ranges from a manifest file; an id declared outside its owner SHALL be one
`range-owner` finding naming the id, the declaring file and the owning file.
#### Scenario: An id in the wrong file
- **WHEN** the manifest gives `R1` to `R20` to `03-rules.md` and `R12` is declared in `07-notes.md`
- **THEN** one `range-owner` finding names `R12` and both files

### Requirement: Mentions are patterns mapped to a namespace and an edge kind
A mention rule SHALL scan inline text outside code for its pattern and give one edge of its kind per id; a range SHALL expand
to every id it spans. A mention SHALL resolve or be on the profile's allow list.
#### Scenario: A bare id and a range
- **WHEN** a sentence holds `R3` and `R5–R7`
- **THEN** four mentions are built: `R3`, `R5`, `R6` and `R7`, each with the span of its text
#### Scenario: An id inside code
- **WHEN** `R3` stands in a fenced block or in backticks
- **THEN** no mention is built

### Requirement: A field table maps a field to a typed edge
A field rule SHALL turn the ids in a named field of a field table into edges of its kind, limited to its target kinds, carrying
its declared attributes. An attribute such as precedence SHALL be data on the edge and SHALL NOT change a resolution.
#### Scenario: A decision naming what it replaces
- **WHEN** decision `D7` holds the field `Supersedes` with `D3` and the rule declares `precedence: newer-wins`
- **THEN** one `supersedes` edge runs from `D7` to `D3` carrying that attribute

### Requirement: What a profile cannot express is a named hook
A profile SHALL list each Java hook it needs by name; a listed hook that is not installed SHALL fail loading, naming it.
A profile SHALL hold no conditional, variable or loop, and a built-in profile SHALL list three hooks at most.
#### Scenario: A hook that is not installed
- **WHEN** a profile lists the hook `delta-headers` and no such hook is installed
- **THEN** loading fails naming `delta-headers`

### Requirement: OpenSpec is a built-in profile
The profile `openspec` SHALL build one capability per spec with its Purpose, one requirement per `### Requirement:` heading, one
scenario per `#### Scenario:` with its WHEN and THEN clauses, and one change per archived change with the requirements it touched.
#### Scenario: A spec with two requirements
- **WHEN** `specs/check/spec.md` holds two requirements with three scenarios between them
- **THEN** the graph holds the capability `check`, two requirements and three scenarios, each with its heading path

### Requirement: A structure no rule claims is reported
A table or a heading of a selected file that no node rule and no ignore rule claims SHALL be one `unmatched-structure` finding.
#### Scenario: A table in a new shape
- **WHEN** a part gains a table whose header matches no rule
- **THEN** one `unmatched-structure` finding names the file and the table's line

### Requirement: A profile is tested against fixtures
`hodos profile test` SHALL build each fixture beside the profile and compare its graph with the fixture's `expected.graph.yml`.
It SHALL exit 1 naming each node or edge that differs; `--coverage` SHALL list every rule no fixture fires.
#### Scenario: A rule that stopped matching
- **WHEN** a fixture expects the node `R12` and the profile no longer builds it
- **THEN** the exit code is 1 and the output names `R12` as missing
#### Scenario: A rule no fixture fires
- **WHEN** `--coverage` is given and no fixture fires the mention rule `ranges`
- **THEN** the output lists `ranges`

### Requirement: A profile is drafted from a tree and nothing is written
`hodos profile suggest` SHALL count id shapes, table headers, heading numbering and first-line headers of a tree and print a draft
profile with the hit count of each rule. It SHALL write no file.
#### Scenario: A tree of requirement tables
- **WHEN** forty table rows of a tree start with a cell matching `R<number>`
- **THEN** the draft holds a table-row node rule for that pattern with the count 40, and the tree is unchanged
