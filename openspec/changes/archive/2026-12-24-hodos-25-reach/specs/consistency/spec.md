## MODIFIED Requirements

### Requirement: Every marked term is defined
`hodos check terms` SHALL report a term the text marks, in the way the profile declares, that resolves to no term node (`TermsGate`).
A term is marked by a mention rule into the namespace `term`; hodos SHALL NOT infer an unmarked use.
A term SHALL match whatever the case of its first letter, and only of that letter (`TermName`).
A term defined only outside the mention's reach SHALL be reported naming the files defining it.
A profile giving no term node SHALL give one notice and no finding.
#### Scenario: A term the glossary lacks
- **WHEN** a requirement marks the term `settlement` and the glossary defines none of that name or alias
- **THEN** the finding names the requirement and `settlement`
#### Scenario: A marked alias
- **WHEN** the marked word is an alias of a defined term
- **THEN** nothing is reported
#### Scenario: A term opening a sentence
- **WHEN** a sentence opens with the marked term `Settlement` and the glossary defines `settlement`
- **THEN** the mention binds to `settlement` and nothing is reported
#### Scenario: An acronym in another case
- **WHEN** the text marks `Api` and the glossary defines only `API`
- **THEN** the finding names the requirement and `Api`
#### Scenario: A term out of its reach
- **WHEN** a requirement of `billing` marks `parcel` and only `shipping`'s glossary, reaching `shipping` alone, defines it
- **THEN** the finding names the requirement, `parcel` and `shipping`'s glossary
#### Scenario: A profile without a glossary
- **WHEN** the profile declares no term node rule
- **THEN** nothing is reported and standard error says so once

### Requirement: One term has one meaning
`hodos check terms` SHALL report a name or alias two term nodes share, the case of its first letter ignored, and a term
defined twice with different text (`TermMeanings`).
A term's text SHALL be its field `definition`; two definitions equal but for surrounding space SHALL NOT be reported.
#### Scenario: An alias of two terms
- **WHEN** `order` is the name of one term and an alias of another
- **THEN** one finding names both terms
#### Scenario: Two names differing in their first letter's case
- **WHEN** the glossary defines both `Order` and `order`
- **THEN** one finding names both terms
#### Scenario: A term defined in two files
- **WHEN** one term is defined in two files with different text
- **THEN** one finding names both definitions
#### Scenario: A term defined twice alike
- **WHEN** one term is defined twice with the same text
- **THEN** nothing is reported by this gate
