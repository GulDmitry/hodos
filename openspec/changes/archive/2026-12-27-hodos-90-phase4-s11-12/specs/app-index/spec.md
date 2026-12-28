## MODIFIED Requirements

### Requirement: A rebuild writes only the cards the tree gives
A rebuild SHALL leave no card file of an earlier one and SHALL refuse two cards whose ids share a file name, naming both
and changing nothing (`AppIndexFolder`). A tree whose layers give no operation and no UI state SHALL get one notice and
no file (`AppIndexCommand`).
#### Scenario: A card gone
- **WHEN** the app index is written again without a card it held
- **THEN** that card's file is gone
#### Scenario: No operation
- **WHEN** the tree's layers give no operation and no UI state
- **THEN** nothing is written and one notice says so
#### Scenario: Two ids, one file name
- **WHEN** two cards' ids differ only in characters a file name replaces
- **THEN** the write is refused naming both ids and no file is changed
