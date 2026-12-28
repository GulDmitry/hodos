## MODIFIED Requirements

### Requirement: The index lists every capability once
`hodos check index` SHALL report a capability the spec index does not list, one it lists twice, and a row naming no capability (`IndexGate`).
A row's Purpose SHALL equal the Purpose of the spec it links, character for character.
The index SHALL be the page the key `index` names; a row SHALL be a row of its tables holding the column `Purpose`, a line
break of the spec's Purpose read as a space.
No index configured SHALL give one notice.
#### Scenario: A capability missing from the index
- **WHEN** `specs/nav/spec.md` exists and the index has no row linking it
- **THEN** the finding names `nav`
#### Scenario: A capability listed twice
- **WHEN** two rows of the index link `specs/nav/spec.md`
- **THEN** one finding names `nav` and both rows
#### Scenario: A Purpose that drifted
- **WHEN** a spec's Purpose and its index row differ
- **THEN** the finding names the capability
