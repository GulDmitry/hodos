## MODIFIED Requirements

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
