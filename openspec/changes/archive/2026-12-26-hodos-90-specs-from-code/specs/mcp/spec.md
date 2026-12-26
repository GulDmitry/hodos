## ADDED Requirements

### Requirement: The app index tools are opt-in
`hodos mcp --app-index` and `hodos serve --app-index` SHALL add `tasks`, the task lines cut at the index cap with a
continuation id, and `task`, one to five cards by id as their files hold them, after the spec index's tools
(`Catalog`, `AppIndexTasks`, `Serving`). Each description SHALL name the confirmation mark and say hodos calls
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

### Requirement: The app index tools refuse what they cannot answer
Switched on over a tree with no stored app index, the server SHALL refuse to start naming it (`Serving`). `task` SHALL
refuse an id the app index holds no card for, naming it; `tasks` SHALL refuse a continuation id of another verb or of
task lines since changed (`AppIndexTasks`).
#### Scenario: An unknown card
- **WHEN** `task` is called with an id the app index holds no card for
- **THEN** the call is refused naming the id and `tasks`
#### Scenario: Task lines changed since the continuation
- **WHEN** `tasks` is continued after the task lines were written again with other cards
- **THEN** the call is refused asking to call again without the continuation id
#### Scenario: Switched on with none
- **WHEN** `hodos mcp --app-index` runs over a tree with no stored app index
- **THEN** it exits 2 naming the missing file
