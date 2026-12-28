## ADDED Requirements

### Requirement: The ceiling ranks requirements alone
`hodos nav ceiling` SHALL count a case's gold in the top k requirements of lexical search, the lines of the flat index, no
document, section or code symbol taking a place (`NavCeilingCommand`).
#### Scenario: A document outranks the gold
- **WHEN** a document ranks above the gold requirement in lexical search and k is 1
- **THEN** the case counts as found
