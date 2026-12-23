## MODIFIED Requirements

### Requirement: The flat index is exported as llms.txt
`hodos export llms-txt` SHALL print the flat index in the llms.txt shape: a title, a summary line and one section holding a
link line per requirement (`LlmsTxt`), from an index as fresh as a verb's.
#### Scenario: An export
- **WHEN** the tree holds three requirements
- **THEN** the output holds three link lines, each a requirement's title, its path with its anchor and its summary
#### Scenario: Exported twice
- **WHEN** the export runs twice
- **THEN** both outputs are equal
