## ADDED Requirements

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

## MODIFIED Requirements

### Requirement: A format is a profile chosen by configuration
A format SHALL be a YAML profile naming its `schema`, its own `version`, files, node rules, scopes, namespaces and mentions
([0008](/docs/decisions/0008-one-typed-graph-built-by-format-profiles.md)).
The profile SHALL be named by the key `profile`, `openspec` the default (`Profiles`), and SHALL NOT be guessed from a folder or
a file name.
#### Scenario: A profile hodos does not have
- **WHEN** the configuration names the profile `acme` and no built-in or file of that name exists
- **THEN** the run exits 2 naming `acme` and the profiles it has
