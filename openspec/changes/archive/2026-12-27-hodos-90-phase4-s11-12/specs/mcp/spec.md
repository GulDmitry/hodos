## MODIFIED Requirements

### Requirement: The app index tools refuse what they cannot answer
Switched on over a tree with no stored app index, the server SHALL refuse to start naming it (`Serving`). `task` SHALL
refuse an id the stored app index holds no card for, by its exact id and not by the file name it sanitizes to, naming it;
`tasks` SHALL refuse a continuation id of another verb or of task lines since changed (`AppIndexTasks`). `task` SHALL
refuse more than five ids, naming the limit (`Catalog`).
#### Scenario: An unknown card
- **WHEN** `task` is called with an id the app index holds no card for
- **THEN** the call is refused naming the id and `tasks`
#### Scenario: An id that only sanitizes to a card's file
- **WHEN** `task` is called with an id the stored index does not hold but that sanitizes to a card's file name
- **THEN** the call is refused naming the id and `tasks`
#### Scenario: Six card ids
- **WHEN** `task` is called with six ids
- **THEN** the call is refused naming the limit of five
#### Scenario: Task lines changed since the continuation
- **WHEN** `tasks` is continued after the task lines were written again with other cards
- **THEN** the call is refused asking to call again without the continuation id
#### Scenario: Switched on with none
- **WHEN** `hodos mcp --app-index` runs over a tree with no stored app index
- **THEN** it exits 2 naming the missing file

## ADDED Requirements

### Requirement: The app index answers follow the steering lines
A cut `tasks` or `task` answer SHALL end naming its continuation and a narrower call; an empty one SHALL say so and name
the next tool (`Catalog`, `Steering`).
#### Scenario: A cut answer
- **WHEN** a `tasks` or `task` answer is cut at the cap
- **THEN** it ends naming its continuation and a narrower call
#### Scenario: An empty answer
- **WHEN** `tasks` finds no task lines
- **THEN** the answer says so and names the next tool
