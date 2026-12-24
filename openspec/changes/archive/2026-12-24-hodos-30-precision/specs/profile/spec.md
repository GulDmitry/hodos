## ADDED Requirements

### Requirement: The OpenSpec profile exempts a changelog from size
The profile `openspec` SHALL exempt every `CHANGELOG.md` from `size` by default (`ProfileDefaults`): a changelog grows by a
section per release, and its entries are often written by a tool from change files.
#### Scenario: A long changelog
- **WHEN** a tree has no `hodos.yml` and its `CHANGELOG.md` holds 605 lines and a sentence of 47 words
- **THEN** `size` reports nothing for it
