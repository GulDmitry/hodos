## MODIFIED Requirements

### Requirement: The ceiling ranks requirements alone
`hodos nav ceiling` SHALL count a case's gold in the top k requirements of the ranking the shortlist arm uses, the lines of
the flat index, no document, section or code symbol taking a place (`NavCeilingCommand`, `Shortlist`).
#### Scenario: A document outranks the gold
- **WHEN** a document ranks above the gold requirement in lexical search and k is 1
- **THEN** the case counts as found
#### Scenario: Only a glossary synonym reaches the gold
- **WHEN** the task holds a term's name, the gold holds the term's alias alone and k is 2
- **THEN** the case counts as not found, as the shortlist at 2 would miss it
