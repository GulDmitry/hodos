## MODIFIED Requirements

### Requirement: Names resolve on a scope graph
A reference SHALL resolve to the declarations visible from its scope: its own scope first, then an imported one, then each parent
(`Resolver`).
A qualified reference SHALL resolve its qualifier first, then the name inside that scope.
#### Scenario: Two folders declare the same section number
- **WHEN** folders `billing` and `shipping` each declare section 7 and a page of `billing` mentions `§7`
- **THEN** the mention binds to `billing`'s section 7 and no finding is raised
#### Scenario: A qualified section
- **WHEN** a page of `billing` mentions `Shipping §7` and `Shipping` is the alias of folder `shipping`
- **THEN** the mention binds to `shipping`'s section 7

### Requirement: An ambiguous or dangling reference is a finding, never a choice
A reference seeing more than one declaration at the same distance SHALL be one `ambiguous-reference` listing every one.
A reference seeing none SHALL be one `dangling-reference`, its edge kept unresolved. hodos SHALL NOT pick a target (`Resolution`).
#### Scenario: Two visible declarations
- **WHEN** a corpus-wide id `D4` is declared in two files
- **THEN** each mention of `D4` is one `ambiguous-reference` naming both files
#### Scenario: No declaration
- **WHEN** a page mentions `R99` and nothing declares it
- **THEN** the graph holds an unresolved edge and one `dangling-reference`
