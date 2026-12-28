## MODIFIED Requirements

### Requirement: A structure no rule claims is reported
A heading or a table of a file with a role, in a list item or not, that no node rule and no ignore rule claims SHALL be
one `unmatched-structure` diagnostic on its first line (`Unmatched`).
It SHALL name the heading's text or the header's cells joined by ` | `.
A rule SHALL claim the heading its node starts at; a table-row or field-table rule SHALL claim the table its node ends in.
#### Scenario: A table in a new shape
- **WHEN** a part gains a table whose header matches no rule
- **THEN** one `unmatched-structure` finding names the file and the table's line
#### Scenario: A heading and a table inside a list item
- **WHEN** a list item holds the heading `Owners` and a table no rule claims
- **THEN** one `unmatched-structure` finding names each
#### Scenario: OpenSpec's own shape
- **WHEN** hodos's own specs and changes are read through the profile `openspec`
- **THEN** no `unmatched-structure` finding exists

## ADDED Requirements

### Requirement: An ignore rule claims a heading or a table
An ignore rule SHALL claim each heading its `heading` pattern matches, and each table whose header cells, joined by ` | `,
its `table` pattern matches, of the role its `in` names or of every role (`Unmatched`).
Its `in` SHALL name a declared file id and its pattern SHALL compile, else loading fails naming it (`IgnoreLint`).
The profile `openspec` SHALL ignore `Purpose` and `Requirements` in a spec and every heading its rules leave in a change.
#### Scenario: An ignored table header
- **WHEN** an ignore rule holds `table: '^Owner \| Team$'` and a part gains that table
- **THEN** nothing is reported
#### Scenario: An ignore rule of an undeclared role
- **WHEN** an ignore rule holds `in: parts` and the profile declares only the file id `part`
- **THEN** loading fails naming `parts`
