## MODIFIED Requirements

### Requirement: Every marked term is defined
`hodos check terms` SHALL report a term the text marks, in the way the profile declares, that resolves to no term node (`TermsGate`).
A term is marked by a mention rule into the namespace `term`; hodos SHALL NOT infer an unmarked use.
A profile giving no term node SHALL give one notice and no finding.
#### Scenario: A term the glossary lacks
- **WHEN** a requirement marks the term `settlement` and the glossary defines none of that name or alias
- **THEN** the finding names the requirement and `settlement`
#### Scenario: A marked alias
- **WHEN** the marked word is an alias of a defined term
- **THEN** nothing is reported
#### Scenario: A profile without a glossary
- **WHEN** the profile declares no term node rule
- **THEN** nothing is reported and standard error says so once
