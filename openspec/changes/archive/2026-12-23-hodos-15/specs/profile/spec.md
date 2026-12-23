## MODIFIED Requirements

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

### Requirement: What a profile cannot express is a named hook
A profile SHALL list each Java hook it needs by name under `hooks`; a hook SHALL be found by `ServiceLoader` (`InstalledHooks`),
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

### Requirement: A scope a rule names is declared
Loading SHALL fail, naming the scope or file id and its place (`ScopeLint`), on:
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

## ADDED Requirements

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
A tree SHALL be read through its profile in this order (`ProfileReader`): file roles, manifests, scope chains, node rules,
hooks, declarations, one scope graph of every file, mentions, field tables, range owners (`TreeNodes`, `FileNodes`, `Links`).
The page facts of every `.md` file SHALL be kept apart from the profile's facts.
A mention on a row a field table reads SHALL give no `mentions` edge: the field's edge stands for it (`FieldRows`).
#### Scenario: A field naming a decision
- **WHEN** decision `D7` holds the field `Supersedes` with `D3`
- **THEN** the graph holds one `supersedes` edge from `D7` to `D3` and no `mentions` edge for that row
#### Scenario: A qualified mention across folders
- **WHEN** a page of `shipping` mentions `Ledger R1` and the manifest of `billing` gives it the alias `Ledger`
- **THEN** the mention binds to `billing`'s requirement `R1`
