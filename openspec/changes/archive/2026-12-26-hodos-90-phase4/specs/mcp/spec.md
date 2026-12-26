## MODIFIED Requirements

### Requirement: The app index tools are opt-in
`hodos mcp --app-index` and `hodos serve --app-index` SHALL add `tasks`, the task lines, and `task`, one to five cards
by id as their files hold them, after the spec index's tools (`Catalog`, `AppIndexTasks`, `Serving`). Each SHALL cut
its answer at the index cap with a continuation id. Each description SHALL name the confirmation mark and say hodos calls
nothing. Without the switch neither SHALL be listed.
#### Scenario: Switched on
- **WHEN** a client lists the tools of `hodos mcp --app-index`
- **THEN** `tasks` and `task` follow the five verbs
#### Scenario: Switched off
- **WHEN** a client lists the tools of `hodos mcp`
- **THEN** neither `tasks` nor `task` is listed
#### Scenario: A card
- **WHEN** `task` is called with a card's id
- **THEN** the answer is the card's file as written
