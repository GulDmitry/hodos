## MODIFIED Requirements

### Requirement: No requirement is stated twice
`hodos check duplicates` SHALL report two requirements stating the same clauses under one title or over the same
scenarios' clauses, none being the same, and two of one capability sharing a title (`DuplicatesGate`).
A clause SHALL be a sentence of a requirement's own lines outside heading and code, normalised for case, spacing and
punctuation (`Clauses`); a table cell holding its id or a field SHALL be no clause.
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
#### Scenario: One lead under two titles
- **WHEN** two requirements hold only `The CLI SHALL support --json`, titled `Fork outputs JSON` and `Init outputs JSON`,
  each with its own scenarios
- **THEN** nothing is reported
