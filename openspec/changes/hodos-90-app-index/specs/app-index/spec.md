## ADDED Requirements

### Requirement: A card is compiled from each requirement that specifies an operation or a UI state
The app index SHALL hold one card per requirement holding a resolved `specifies` edge to an operation or a UI state, and
no card for any other requirement (`AppIndexCompiler`). A card's steps SHALL be those edges in source order, one per
node. A card SHALL list its scenarios' GIVEN as preconditions and the states its clauses name in backticks.
#### Scenario: Two operations
- **WHEN** a requirement names `POST /carts` and then `POST /orders`
- **THEN** its one card holds two steps in that order
#### Scenario: No operation
- **WHEN** a requirement names no operation and no UI state
- **THEN** it gives no card

### Requirement: A step binds an operation first, a UI route only where none covers it
An edge in a scenario naming an operation SHALL give an API step, a UI state the same scenario names kept as its
fallback route; a scenario naming only a UI state SHALL give a UI step, its route plus the expected state
(`AppIndexCompiler`). A step SHALL carry its scenario's WHEN and THEN as written, never generated.
#### Scenario: An operation and a screen
- **WHEN** a scenario names `POST /orders` and the UI state `order-placed`
- **THEN** its step binds the operation and keeps the route of `order-placed` as fallback
#### Scenario: Only a screen
- **WHEN** a scenario names only the UI state `cart-empty`
- **THEN** its step is a UI step naming the route and the state

### Requirement: Each step carries an effect class
A step SHALL be read, write, outward or irreversible (`Effects`). `GET`, `HEAD` and `OPTIONS` SHALL be read; `POST`,
`PUT` and `PATCH` write; `DELETE` irreversible; a UI step write. An operation or route a glob of `app-index.outward` or
`app-index.irreversible` matches SHALL take that class, irreversible first. An outward or irreversible step SHALL be
marked for human confirmation. Both keys SHALL hold globs, none by default, one that is no glob failing naming its key
(`ConfigurationReader`).
#### Scenario: A sending operation
- **WHEN** `app-index.outward` holds `POST /orders/*/send` and a step binds `POST /orders/{id}/send`
- **THEN** the step is outward and marked for confirmation
#### Scenario: A delete
- **WHEN** a step binds `DELETE /carts/{id}`
- **THEN** the step is irreversible and marked for confirmation

### Requirement: The app index is written as plain files, byte-identical on rebuild
`hodos app-index [--out <dir>]` SHALL write to `app-index.path`, `app-index` by default, the task lines `app-index.md`,
one `cards/<file>.md` per card and `app-index.json` holding each card's steps with their node ids and a fingerprint of
its card (`AppIndexCommand`, `AppIndexFolder`). A tree whose layers give no operation and no UI state SHALL get one
notice and no file.
#### Scenario: Written twice
- **WHEN** `hodos app-index` runs twice over an unchanged tree
- **THEN** both folders are equal byte for byte
#### Scenario: A tree with an API description
- **WHEN** `hodos app-index` runs over a tree whose requirements name its operations
- **THEN** it writes the task lines and a card per requirement, each step naming a node the graph holds
#### Scenario: No operation
- **WHEN** the tree's layers give no operation and no UI state
- **THEN** nothing is written and one notice says so

### Requirement: The task lines and a card put the fields before the prose
The task lines SHALL be one line a card sorted by id: the id, the title, its strongest effect (`TaskLines`). A card
file SHALL print each step's fields line, its operation or route, effect and confirmation mark, before the step's WHEN
and THEN (`CardText`). A card past its cap SHALL be cut with a continuation id.
#### Scenario: The task lines
- **WHEN** the app index holds two cards
- **THEN** the task lines hold one line each, sorted by id
#### Scenario: A step
- **WHEN** a card is printed
- **THEN** each step's operation, effect and confirmation mark come before its WHEN and THEN

### Requirement: The app index fails when the application drifts from it
`hodos check app-index` SHALL report `app-index-dangling` for a stored step or state naming a node the tree no longer
holds, and `app-index-stale` for a stored card whose fingerprint differs from this tree's compile, or a card added or gone
(`AppIndexGate`, `AppIndexFolder`). A tree with no stored app index SHALL get one notice and no finding.
#### Scenario: An operation removed
- **WHEN** the API description no longer holds an operation a stored step binds
- **THEN** the finding names the card and the operation
#### Scenario: A requirement changed
- **WHEN** the requirement of a stored card changes its steps
- **THEN** the card is reported stale
#### Scenario: No stored app index
- **WHEN** the tree holds no `app-index.json`
- **THEN** nothing is reported and one notice says so

### Requirement: Task success with the app index is scored against without it
`hodos app-index score <results> --ceiling <tokens>` SHALL print each arm's pass rate, mean tokens and steps, and the
paired difference to the first arm with its error. A run past the ceiling SHALL count as failed; fewer than three seeds
SHALL exit 2 naming the minimum; `--private` SHALL print totals only, no case id.
#### Scenario: Two arms over three seeds
- **WHEN** a results table holds two arms over three seeds
- **THEN** the score holds one paired difference with its error
#### Scenario: Past the ceiling
- **WHEN** a passed run spent more tokens than the ceiling
- **THEN** it counts as failed
