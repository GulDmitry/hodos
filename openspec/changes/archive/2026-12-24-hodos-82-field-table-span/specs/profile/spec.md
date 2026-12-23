## MODIFIED Requirements

### Requirement: A structure no rule claims is reported
A heading or a table of a file with a role, in a list item or not, that no node rule and no ignore rule claims SHALL be
one `unmatched-structure` diagnostic on its first line (`Unmatched`).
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

## ADDED Requirements

### Requirement: A heading's node spans its section
A heading or field-table node SHALL span its heading's section, to the next heading of its level or higher (`Placed`).
#### Scenario: Text after a field table
- **WHEN** a decision's field table is followed by a paragraph and a `###` heading before the next `##` heading
- **THEN** the decision's node spans both, up to the line before the next `##` heading
