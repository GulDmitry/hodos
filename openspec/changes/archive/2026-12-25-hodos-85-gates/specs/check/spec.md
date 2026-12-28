## ADDED Requirements

### Requirement: No page holds an unresolved marker
`hodos check markers` SHALL report each marker of the configured list found as a whole token of prose outside code,
one finding naming the file, the line and the id of the node holding it (`MarkersGate`). The key `markers` SHALL
replace the profile's list; an empty list SHALL give one notice.
#### Scenario: A marker in a requirement
- **WHEN** a requirement's text holds `TBD`
- **THEN** one finding names its file, its line and the requirement's id
#### Scenario: A marker written as code
- **WHEN** a page writes `TBD` inside a code span
- **THEN** nothing is reported

### Requirement: No edge kind forms a cycle
`hodos check cycles` SHALL report each cycle of resolved edges of one kind, every kind but `links` and `mentions`, as
one finding naming the kind and every id sorted, at the first id's span (`CyclesGate`).
#### Scenario: Two decisions superseding each other
- **WHEN** `D3` supersedes `D7` and `D7` supersedes `D3`
- **THEN** one finding names `supersedes`, `D3` and `D7`
#### Scenario: Pages linking each other
- **WHEN** two pages link each other
- **THEN** nothing is reported

### Requirement: A requirement smell is a lint
`hodos check smells` SHALL report a vague word, an escape clause or an open-ended list on a requirement's own lines
outside code as an advisory finding, never gating (`SmellsGate`). The key `smells` SHALL replace the profile's lists.
#### Scenario: A vague word
- **WHEN** a requirement says the answer comes `quickly`
- **THEN** one advisory finding names the word and the exit code is 0
#### Scenario: A smell word in a scenario
- **WHEN** only a scenario of the requirement holds the word
- **THEN** nothing is reported
