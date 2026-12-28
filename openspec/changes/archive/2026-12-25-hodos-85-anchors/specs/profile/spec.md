## ADDED Requirements

### Requirement: A profile names the ids written in code
A profile MAY declare `code-mentions`, each a `pattern` and an optional `namespace`. Each match in the source roots
SHALL become a `realizes` edge from the code symbol of the type holding it to the one node declaring the id, resolved
only when exactly one does (`CodeFacts`, `JavaMentions`). The `openspec` profile SHALL declare none.
#### Scenario: An id in a comment
- **WHEN** the profile declares `code-mentions: [{pattern: 'ABC-[0-9]+'}]` and a comment of `Cart` names `ABC-42`
- **THEN** the graph holds a `realizes` edge from `Cart` to the node declaring `ABC-42`
