## MODIFIED Requirements

### Requirement: One term has one meaning
`hodos check terms` SHALL report a name or alias two term nodes share, and a term defined twice with different text (`TermMeanings`).
A term's text SHALL be its field `definition`; two definitions equal but for surrounding space SHALL NOT be reported.
#### Scenario: An alias of two terms
- **WHEN** `order` is the name of one term and an alias of another
- **THEN** one finding names both terms
#### Scenario: A term defined in two files
- **WHEN** one term is defined in two files with different text
- **THEN** one finding names both definitions
#### Scenario: A term defined twice alike
- **WHEN** one term is defined twice with the same text
- **THEN** nothing is reported by this gate
