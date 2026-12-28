## MODIFIED Requirements

### Requirement: No requirement is stated twice
`hodos check duplicates` SHALL report two requirements whose normalised clause sets are equal, and two of one capability sharing a title (`DuplicatesGate`).
A clause SHALL be a sentence of the requirement's own lines outside its heading and code, normalised for case, spacing
and punctuation (`Clauses`); a table cell holding the requirement's id or a field SHALL be no clause.
A requirement without a clause SHALL be compared by its title alone.
#### Scenario: The same rule in two capabilities
- **WHEN** two requirements differ only in case, spacing and punctuation
- **THEN** one finding names both
#### Scenario: One title twice in a capability
- **WHEN** two requirements of one capability share a title
- **THEN** one finding names both
#### Scenario: One title in two capabilities
- **WHEN** two requirements share a title in two capabilities and differ in text
- **THEN** nothing is reported
