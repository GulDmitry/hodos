## ADDED Requirements

### Requirement: The app index tools are opt-in
`hodos mcp --app-index` and `hodos serve --app-index` SHALL add `tasks`, the task lines cut at their cap with a
continuation id, and `task`, one to five cards by id as their files hold them, after the spec index's tools
(`Catalog`, `AppIndexTasks`, `Serving`). Each description SHALL name the confirmation mark and say hodos calls
nothing. Switched on over a tree with no stored app index, the server SHALL refuse to start naming it.
#### Scenario: Switched on
- **WHEN** a client lists the tools of `hodos mcp --app-index`
- **THEN** `tasks` and `task` follow the five verbs
#### Scenario: A card
- **WHEN** `task` is called with a card's id
- **THEN** the answer is the card's file as written
#### Scenario: Switched on with none
- **WHEN** `hodos mcp --app-index` runs over a tree with no stored app index
- **THEN** it exits 2 naming the missing file
