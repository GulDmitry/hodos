## MODIFIED Requirements

### Requirement: Route names the capabilities a task touches
`hodos route <task>` SHALL rank capabilities by the `governs` globs matching a path the task names, then by search over its words
(`Routes`, `RouteCommand`): a capability scores the best BM25 score of a node in its file. A line SHALL hold the id and `governs`
with the glob, or `search`. The answer SHALL hold at most `caps.route-capabilities` capabilities, 5 by default (unmeasured;
a nav experiment settles it). A route SHALL be a `governs` edge from a capability to a glob (`IndexCompiler`).
#### Scenario: A task naming a path
- **WHEN** the task names `check/src/main/java/dev/hodos/check/LinksGate.java` and `check` governs `check/**`
- **THEN** `check` is the first capability of the answer
#### Scenario: A task naming no path
- **WHEN** the task names no path
- **THEN** the capabilities are ranked by search over its words
#### Scenario: Nothing matches
- **WHEN** no glob matches and no node holds a word of the task
- **THEN** the answer is empty and the exit code is 0
#### Scenario: Seven capabilities match
- **WHEN** seven capabilities score for a task and `caps.route-capabilities` is 5
- **THEN** the answer lists the five ranked first

### Requirement: The index reads the code facts hodos check reads
The index SHALL be compiled from the graph a check run reads, code-symbol nodes and `governs` edges included (`CodeTree`,
`Indexing`), so a verb reaches the code a requirement names. A `governs` key naming no capability SHALL exit 2, as in `hodos check`.
Meta SHALL hash each Java file of the source roots too (`ConfigurationAssembly`, `JavaSymbols`), and the sorted list of files
each `governs` glob resolves to (`TreeFiles`).
#### Scenario: An unknown governs key
- **WHEN** `code.governs` names `nav` and the specs hold no capability `nav`
- **THEN** `hodos index` exits 2 naming `code.governs.nav`
#### Scenario: A named class
- **WHEN** a requirement names `LinksGate` and a source root declares it
- **THEN** `neighbours` of the requirement lists `mentions out #code:LinksGate`
#### Scenario: A class added
- **WHEN** a class the requirement names is added after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index, the class's node included
#### Scenario: A file added under a governs glob
- **WHEN** a file is added under a `governs` glob after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index
