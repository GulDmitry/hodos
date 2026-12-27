## MODIFIED Requirements

### Requirement: A gate is deterministic
A gate SHALL read only the tree it is given and SHALL give the same findings for the same tree (`Gate`).
A gate SHALL NOT call a model, the network or the clock. Cached gates SHALL run at once and their results SHALL be
collected in gate order (`CachedGates`), so the findings do not depend on which gate ends first.
#### Scenario: The same tree twice
- **WHEN** a gate runs twice over an unchanged tree
- **THEN** both runs give the same findings in the same order
#### Scenario: Gates at once
- **WHEN** the cached gates run at once over one tree
- **THEN** the findings equal those of a serial run, in gate order

## ADDED Requirements

### Requirement: A gate reads the graph and each page once
`patterns` SHALL read the graph once and each page once for all requirements of a run (`Requirements`).
#### Scenario: Two requirements on one page
- **WHEN** a page holds two requirements
- **THEN** the graph is built once and the page is read once

### Requirement: A file that is not text is skipped
An entry file that is not valid UTF-8 SHALL be skipped with a notice, never a crash (`EntryFiles`). A nested worktree
SHALL NOT be walked (`GitPaths`).
#### Scenario: A binary entry file
- **WHEN** an entry file holds bytes that are not UTF-8
- **THEN** the notice names the file and the other entry files are read
