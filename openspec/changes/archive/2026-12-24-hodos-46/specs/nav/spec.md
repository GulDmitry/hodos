## MODIFIED Requirements

### Requirement: Cases are drafted from archived changes
`hodos nav draft` SHALL write one case per archived change that added, modified or renamed a requirement (`Drafter`).
Its task SHALL be the proposal's sentence without a title or identifier the change touched; its gold, those requirements.
The case SHALL name the commit before the change, or the change's own when it added or renamed a gold requirement.
It SHALL be marked a draft until a human accepts it, and an existing case file SHALL be kept.
#### Scenario: An archived change touching two requirements
- **WHEN** an archived change modified one requirement and added another
- **THEN** the drafted case names both as gold and is marked a draft
#### Scenario: A proposal quoting a requirement's title
- **WHEN** the proposal's first sentence holds the title of a requirement the change touched
- **THEN** the drafted task holds the sentence without that title
#### Scenario: A change touching no requirement
- **WHEN** an archived change touched no requirement
- **THEN** no case is drafted for it
#### Scenario: A change not yet archived
- **WHEN** a change under work modified a requirement
- **THEN** no case is drafted for it
#### Scenario: A removed requirement
- **WHEN** an archived change modified one requirement and removed another
- **THEN** the drafted case names only the modified one as gold
#### Scenario: A change only modifying its gold
- **WHEN** an archived change modified a requirement and added none
- **THEN** the drafted case names the commit before the change
#### Scenario: A change renaming its gold
- **WHEN** an archived change renamed a requirement and added none
- **THEN** the drafted case names the change's own commit
#### Scenario: A proposal quoting a renamed requirement's old title
- **WHEN** the proposal's first sentence holds the old title of a requirement the change renamed
- **THEN** the drafted task holds the sentence without that old title
