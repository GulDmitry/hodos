# app-index Specification

## Purpose

Holds the app index: task cards bound to an application's operations and UI routes, their effects, the gate over its drift and the score of task success; read it before changing one.

## Requirements

### Requirement: A card is compiled from each requirement that specifies an operation or a UI state
The app index SHALL hold one card per requirement holding a resolved `specifies` edge to an operation or a UI state, and
no card for any other requirement (`AppIndexCompiler`). A card's steps SHALL be those edges in source order, one per
node. A card SHALL list its scenarios' GIVEN as preconditions and the states whose title a clause names in backticks.
#### Scenario: Two operations
- **WHEN** a requirement names `POST /carts` and then `POST /orders`
- **THEN** its one card holds two steps in that order
#### Scenario: No operation
- **WHEN** a requirement names no operation and no UI state
- **THEN** it gives no card
#### Scenario: An unresolved operation
- **WHEN** a requirement names an operation no API description holds
- **THEN** that name gives no step and no card

### Requirement: A step binds an operation first, a UI route only where none covers it
An edge in a scenario naming an operation SHALL give an API step, a UI state the same scenario names kept as its
fallback route (`AppIndexCompiler`). A scenario naming only a UI state SHALL give a UI step, its route plus the expected
state. A step SHALL carry its scenario's WHEN and THEN as written, never generated; an operation and a
UI state named outside any scenario SHALL not be bound together.
#### Scenario: An operation and a screen
- **WHEN** a scenario names `POST /orders` and the UI state `order-placed`
- **THEN** its step binds the operation and keeps the route of `order-placed` as fallback
#### Scenario: Only a screen
- **WHEN** a scenario names only the UI state `cart-empty`
- **THEN** its step is a UI step naming the route and the state
#### Scenario: A screen of another scenario
- **WHEN** one scenario names `POST /orders` and another names only the UI state `cart-empty`
- **THEN** the operation's step holds its own scenario's clauses and no fallback route

### Requirement: Each step carries an effect class
A step SHALL be read, write, outward or irreversible (`Effects`). `GET`, `HEAD` and `OPTIONS` SHALL be read; `POST`,
`PUT` and `PATCH` write; `DELETE` irreversible; a UI step write. An operation or route a glob of `app-index.outward` or
`app-index.irreversible` matches SHALL take that class, irreversible first. An outward or irreversible step SHALL be
marked for human confirmation, a read or write step not.
#### Scenario: A sending operation
- **WHEN** `app-index.outward` holds `POST /orders/*/send` and a step binds `POST /orders/{id}/send`
- **THEN** the step is outward and marked for confirmation
#### Scenario: A delete
- **WHEN** a step binds `DELETE /carts/{id}`
- **THEN** the step is irreversible and marked for confirmation
#### Scenario: Under the irreversible glob
- **WHEN** `app-index.irreversible` holds `POST /orders/*/purge` and a step binds `POST /orders/{id}/purge`
- **THEN** the step is irreversible, and one binding `POST /orders` stays write

### Requirement: The app index keys are checked when read
`app-index.path` SHALL name the folder, `app-index` by default, a blank one failing naming the key, in either place of the configuration;
`app-index.outward` and `app-index.irreversible` SHALL hold globs, none by default, one that is no glob failing naming
its key (`ConfigurationReader`).
#### Scenario: No glob
- **WHEN** `app-index.outward` holds `a[b`
- **THEN** reading the configuration fails naming `app-index.outward` and `a[b`
#### Scenario: No folder
- **WHEN** `app-index.path` is blank
- **THEN** reading the configuration fails naming `app-index.path`

### Requirement: The app index is written as plain files, byte-identical on rebuild
`hodos app-index [--out <dir>]` SHALL write to `--out`, else to `app-index.path`, and print the task lines
(`AppIndexCommand`). It SHALL write the task lines `app-index.md`, one `cards/<file>.md` per card and `app-index.json`
holding each card's steps with their node ids and a fingerprint of its id, title, preconditions, steps and states
(`AppIndexFolder`, `Card`).
#### Scenario: Written twice
- **WHEN** `hodos app-index` runs twice over an unchanged tree
- **THEN** both folders are equal byte for byte
#### Scenario: A tree with an API description
- **WHEN** `hodos app-index` runs over a tree whose requirements name its operations
- **THEN** it writes the task lines and a card per requirement, each step naming a node the graph holds
#### Scenario: Another folder
- **WHEN** `hodos app-index --out build/tasks` runs
- **THEN** the files are written under `build/tasks` and none under `app-index`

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

### Requirement: The task lines and a card put the fields before the prose
The task lines SHALL be one line a card sorted by id: the id, the title, its strongest effect, at most 100 tokens, the
title cut to fit (`TaskLines`). A card file SHALL print each step's fields line, its operation or route, effect and
confirmation mark, before the step's WHEN and THEN, then `Expected:` with the last non-blank THEN of its steps
(`CardText`). A card served past the index cap SHALL be cut with a continuation id (`AppIndexTasks`).
#### Scenario: The task lines
- **WHEN** the app index holds two cards
- **THEN** the task lines hold one line each, sorted by id
#### Scenario: A long title
- **WHEN** a card's title is longer than the line's 100 tokens
- **THEN** its line holds 100 tokens and still ends with the effect
#### Scenario: A step
- **WHEN** a card is printed
- **THEN** each step's operation, effect and confirmation mark come before its WHEN and THEN
#### Scenario: The expected result
- **WHEN** a card's steps end with a step whose THEN is blank
- **THEN** `Expected:` holds the THEN of the last step before it that has one
#### Scenario: A card past the cap
- **WHEN** a card is served and passes the index cap
- **THEN** what is served is cut and ends with a continuation id

### Requirement: The app index fails when the application drifts from it
`hodos check app-index` SHALL report, at the stored `app-index.json`, a stored step, fallback screen or state naming a
node the tree no longer holds (`AppIndexGate`, `AppIndexFolder`). It SHALL report a stored card whose fingerprint
differs from this tree's compile, a card added or gone, and a stored file that is no app index. A tree with no stored
app index SHALL get one notice and no finding.
#### Scenario: An operation removed
- **WHEN** the API description no longer holds an operation a stored step binds
- **THEN** the finding names the card and the operation
#### Scenario: A requirement changed
- **WHEN** the requirement of a stored card changes its steps
- **THEN** the card is reported stale
#### Scenario: A card gone and one added
- **WHEN** a stored card's requirement is gone and a requirement gives a card the stored app index lacks
- **THEN** one finding says the first is gone from the tree and one the second is missing from the stored app index
#### Scenario: No stored app index
- **WHEN** the tree holds no `app-index.json`
- **THEN** nothing is reported and one notice says so
#### Scenario: A stored file that is no app index
- **WHEN** the stored `app-index.json` is no app index
- **THEN** one finding names it, the check exits 1 and no notice says none is stored

### Requirement: Task success with the app index is scored against without it
`hodos app-index score <results> --ceiling <tokens>` SHALL print each arm's pass rate, mean tokens and steps, the
paired difference to the first arm with its error, then one line a task with each arm's passed runs
(`AppIndexScoreCommand`, `AppIndexScore`). A run past the ceiling SHALL count as failed; fewer than three seeds of a
task in an arm SHALL exit 2 naming the minimum; `--private` SHALL print totals only, no case id.
#### Scenario: Two arms over three seeds
- **WHEN** a results table holds two arms over three seeds
- **THEN** the score holds one paired difference with its error
#### Scenario: Past the ceiling
- **WHEN** a passed run spent more tokens than the ceiling
- **THEN** it counts as failed
#### Scenario: Two seeds
- **WHEN** a task holds two seeds in an arm
- **THEN** the command exits 2 naming the minimum of three
#### Scenario: Private
- **WHEN** the score runs with `--private`
- **THEN** no task id is printed

### Requirement: A results table is read strictly
The results SHALL be a TSV whose first line is the header `case`, `arm`, `seed`, `passed`, `tokens`, `steps`, each
other non-blank line six cells, `passed` `true` or `false` and the counts whole numbers at or above 0
(`AppIndexResults`). One task, arm and seed twice SHALL be refused (`AppIndexScore`). A table breaking either SHALL
exit 2 naming its line and column, or the header.
#### Scenario: Another header
- **WHEN** the first line of the results is not the header
- **THEN** the command exits 2 naming the header
#### Scenario: A row of the wrong shape
- **WHEN** a row holds five cells or a `tokens` below 0
- **THEN** reading fails naming the line and the column
#### Scenario: A run twice
- **WHEN** the results hold one task, arm and seed twice
- **THEN** the score is refused saying so
