## MODIFIED Requirements

### Requirement: A gate is deterministic
A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
A gate SHALL NOT call a model, the network or the clock. Cached gates SHALL run at once and their results SHALL be
collected in gate order (`CachedGates`), so the findings do not depend on which gate ends first.
A gate that throws SHALL fail the run with its own exception. File order SHALL NOT change any SARIF (`CheckCommandTest`).
#### Scenario: The same tree twice
- **WHEN** a gate runs twice over an unchanged tree
- **THEN** both runs give the same findings in the same order
#### Scenario: Gates at once
- **WHEN** the cached gates run at once over one tree
- **THEN** the findings equal those of a serial run, in gate order
#### Scenario: One gate fails
- **WHEN** one of two cached gates throws `gate failing broke`
- **THEN** the run fails with that exception and its message, with no cause
#### Scenario: Files written in another order
- **WHEN** a planted tree is copied file by file in a shuffled order
- **THEN** `hodos check --format sarif` prints the same bytes over the copy as over the original

### Requirement: A gate reads each page once
`patterns` SHALL read each page's text once for all its requirements, and SHALL ask the tree for each page's part of the
graph, never the whole graph (`PatternsGate`, `Requirements`).
#### Scenario: Two requirements on one page
- **WHEN** a page holds two requirements or more
- **THEN** its text is read once and the whole graph is never asked

### Requirement: A file that is not text is skipped
An entry file that is not valid UTF-8 SHALL be skipped, never a crash, and the other entry files read (`EntryFiles`).
A file that goes while the tree is walked SHALL be read as absent (`EntryFiles`).
A folder holding a `.git` file is another checkout: neither its pages nor its entry files SHALL be read (`GitPaths`,
`PageWalker`, `EntryFiles`).
#### Scenario: A binary entry file
- **WHEN** an entry file holds bytes that are not UTF-8 beside one that is text
- **THEN** only the text one is read
#### Scenario: A file gone mid-walk
- **WHEN** an entry file is a link to a file that does not exist
- **THEN** it is read as absent and the other entry files are read
#### Scenario: A nested checkout
- **WHEN** a folder of the tree holds a `.git` file, a `README.md` and a `.claude/notes.md`
- **THEN** neither of them is read, and the tree's own pages and entry files are

## RENAMED Requirements

- FROM: `### Requirement: A gate reads the graph and each page once`
- TO: `### Requirement: A gate reads each page once`

## ADDED Requirements

### Requirement: A reader of untrusted input refuses, never crashes
A profile page, `hodos.yml` and a stored file of any bytes SHALL give a value or a `ConfigurationException`; a stored file
that is not UTF-8 SHALL be refused naming the file (`ProfileReader`, `ConfigurationReader`, `StoredText`). A cached run
or advice of any text SHALL be a value or a miss (`GateResultsJson`, `AdviceJson`). Each is a property of fixed seed in
the gate, over mutated valid inputs beside random ones.
#### Scenario: A stored file of any bytes
- **WHEN** `hodos-baseline.json` holds any bytes
- **THEN** reading it gives a baseline or a `ConfigurationException`, never another exception
#### Scenario: A cached run of any text
- **WHEN** a cached run's text is a stored JSON text with any span replaced by any noise
- **THEN** reading it gives the run or a miss

### Requirement: The MCP endpoint's guard holds for any body
The MCP endpoint SHALL answer a request of any body with a wrong token 401 and one from a foreign origin 403, and serve
the next right request (`HttpEndpoints`, `HttpEndpointsTest`).
#### Scenario: Any request body
- **WHEN** three requests carry the same body of any bytes: a wrong token, a foreign origin, then the right token
- **THEN** they are answered 401, 403 and 200
