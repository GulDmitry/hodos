## MODIFIED Requirements

### Requirement: Pages, requirements and sentences stay within their budgets
`hodos check size` SHALL report a page over its line budget, a node over its character budget and a sentence over its word budget (`SizeGate`).
The budgets SHALL be the keys `page-lines`, 500 by default, `node-chars`, 1200, and `sentence-words`, 40; a finding SHALL name
the measured value and the budget. A sentence SHALL be read from prose outside code blocks.
A node's characters SHALL be those of its own lines: a line of a node nested in it counts for the nested node alone.
#### Scenario: A page past its budget
- **WHEN** the page budget is 200 lines and a spec holds 231
- **THEN** the finding names the spec, 231 and 200
#### Scenario: A table row past the node budget
- **WHEN** the node budget is 1200 characters and a requirement row holds 3400
- **THEN** the finding names the requirement, 3400 and 1200
#### Scenario: A requirement holding long scenarios
- **WHEN** a requirement's own lines hold 400 characters and its scenarios 2000
- **THEN** nothing is reported for the requirement
#### Scenario: A long sentence in a fenced block
- **WHEN** a sentence past the word budget stands inside a fenced block
- **THEN** nothing is reported
