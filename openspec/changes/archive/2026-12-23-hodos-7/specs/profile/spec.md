## MODIFIED Requirements

### Requirement: A profile is validated when it loads
Loading SHALL fail (`ProfileLoader`), naming what it refused and the file, on a key outside the schema `hodos-profile/1`, a
kind outside the graph's kinds, a named group the pattern's place does not read, a namespace a rule names and none declares,
and a declared namespace no rule names.
#### Scenario: An unknown key
- **WHEN** a node rule holds the key `when`
- **THEN** loading fails naming `when` and the rule
#### Scenario: A kind the graph does not have
- **WHEN** a node rule holds `kind: story`
- **THEN** loading fails naming `story`
#### Scenario: A group no rule reads
- **WHEN** a mention pattern holds the named group `owner`
- **THEN** loading fails naming `owner`
#### Scenario: A namespace nothing declares
- **WHEN** a node rule holds `namespace: requirment` and the profile declares only `requirement`
- **THEN** loading fails naming `requirment`

### Requirement: Every user pattern runs in linear time
Every pattern of a profile SHALL be compiled by RE2/J (`ProfileLoader`); one it rejects SHALL fail loading, naming the pattern.
#### Scenario: A backreference
- **WHEN** a mention pattern holds a backreference
- **THEN** loading fails naming the pattern and what RE2/J refused
