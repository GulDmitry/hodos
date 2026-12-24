## MODIFIED Requirements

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

### Requirement: A profile gives its format's default roots and exemptions
A profile's `defaults` SHALL give the roots and the exemptions a tree of its format starts from (`ProfileDefaults`); the key
`roots` or `exempt` of `hodos.yml`, when written, SHALL replace that default, and with neither the roots SHALL be `README.md`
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

## ADDED Requirements

### Requirement: A symbolic link to a page is read once
A symbolic link inside the tree to a file inside the tree SHALL NOT be read as a page of its own: its target is the page
(`DirectoryTree`).
#### Scenario: An agent file linked to another
- **WHEN** `CLAUDE.md` is a symbolic link to `AGENTS.md` and `AGENTS.md` holds a sentence over its budget
- **THEN** one finding names `AGENTS.md` and none names `CLAUDE.md`

### Requirement: An entry file found by its name is a root
The profile `openspec` SHALL root each file a host, a site generator or an agent finds by its name, each the entry of its
folder: `README.md`, `index.md`, `CHANGELOG.md`, `AGENTS.md`, `SKILL.md`, `SECURITY.md`, `CONTRIBUTING.md`,
`CODE_OF_CONDUCT.md` and `SUPPORT.md` (`profiles/openspec/profile.yml`).
#### Scenario: A folder's entry file nothing links
- **WHEN** a tree has no `hodos.yml`, nothing links `docs/README.md` or `CHANGELOG.md`, and `docs/README.md` links `docs/guide.md`
- **THEN** `reachable` reports nothing for the three

### Requirement: A file a program opens is exempt from reach
The profile `openspec` SHALL exempt from `reachable` every file under a `fixtures` folder, under `src/*/resources` and under a
schema's `templates`: a test, a program or a schema opens it, not a reader (`profiles/openspec/profile.yml`).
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
