## MODIFIED Requirements

### Requirement: A profile is validated when it loads
Loading SHALL fail (`ProfileLoader`), naming what it refused and the file, on a key outside the schema `hodos-profile/1`, a
kind outside the graph's kinds, a named group the pattern's place does not read, a mention pattern without its id group
(`prefix` and `n` for `by-prefix`), a file id a rule names and no selector declares, a namespace a rule names and none
declares, and a declared namespace no rule names.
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
