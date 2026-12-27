## MODIFIED Requirements

### Requirement: A navigability lint reports without gating until its ablation
`hodos check navigability` SHALL report deep requirements, wide index pages and ambiguous link text (`NavigabilityGate`).
Depth SHALL count links as `reachable` follows them (`Depths`), from the key `index`, else from the roots, a notice
naming a start that matches no document.
Fan-out SHALL count the files and folders an index page links, once each, against `navigability.fan-out`, 50 by
default, unmeasured.
Its findings SHALL be advisory until `gating` names `navigability` (`Gating`).
#### Scenario: Two links with one text
- **WHEN** a page links `details` twice to two different files
- **THEN** one finding names the page and both targets, and the exit code is 0
#### Scenario: A requirement two pages from the index
- **WHEN** a requirement is reached only through two pages from the index
- **THEN** one finding names it and the depth 2
#### Scenario: The lint set gating
- **WHEN** `gating` names `navigability` and a finding exists
- **THEN** the exit code is 1
#### Scenario: An index page past its fan-out budget
- **WHEN** the fan-out budget is 2 and the index links two files, one of them twice, and a folder of three
- **THEN** the finding names the index, 3 and 2
#### Scenario: A tree with no index
- **WHEN** no index is configured and a requirement sits two links below the root
- **THEN** the finding names the depth 2 and one notice says depth is counted from the roots
