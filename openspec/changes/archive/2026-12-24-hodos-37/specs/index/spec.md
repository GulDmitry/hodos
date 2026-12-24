## MODIFIED Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges, terms, postings, routes and meta, sorted (`IndexCompiler`, `IndexFile`)
([0009](../../../../../../docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)).
Meta SHALL hold the schema version, the profile and hodos's version and each source's hash, and no time, host or outer path.
A verb SHALL answer from the stored index while meta matches, else rebuild it; `hodos index` always compiles (`FreshIndex`).
#### Scenario: Built twice
- **WHEN** `hodos index` runs twice over an unchanged tree
- **THEN** both files are equal byte for byte
#### Scenario: Another working directory
- **WHEN** the same tree is indexed under another working directory
- **THEN** the file is the same
#### Scenario: A source changed
- **WHEN** a spec file changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index

### Requirement: Route names the capabilities a task touches
`hodos route <task>` SHALL rank capabilities by the `governs` globs matching a path the task names, then by search over its words
(`Routes`, `RouteCommand`): a capability scores the best BM25 score of a node in its file. A line SHALL hold the id and `governs`
with the glob, or `search`. A route SHALL be a `governs` edge from a capability to a glob (`IndexCompiler`).
#### Scenario: A task naming a path
- **WHEN** the task names `check/src/main/java/dev/hodos/check/LinksGate.java` and `check` governs `check/**`
- **THEN** `check` is the first capability of the answer
#### Scenario: A task naming no path
- **WHEN** the task names no path
- **THEN** the capabilities are ranked by search over its words
#### Scenario: Nothing matches
- **WHEN** no glob matches and no node holds a word of the task
- **THEN** the answer is empty and the exit code is 0

## ADDED Requirements

### Requirement: The index reads the code facts hodos check reads
The index SHALL be compiled from the graph a check run reads, code-symbol nodes and `governs` edges included (`CodeTree`,
`Indexing`), so a verb reaches the code a requirement names. A `governs` key naming no capability SHALL exit 2, as in `hodos check`.
Meta SHALL hash each Java file of the source roots too (`ConfigurationAssembly`, `JavaSymbols`).
#### Scenario: An unknown governs key
- **WHEN** `code.governs` names `nav` and the specs hold no capability `nav`
- **THEN** `hodos index` exits 2 naming `code.governs.nav`
#### Scenario: A named class
- **WHEN** a requirement names `LinksGate` and a source root declares it
- **THEN** `neighbours` of the requirement lists `mentions out #code:LinksGate`
#### Scenario: A class added
- **WHEN** a class the requirement names is added after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index, the class's node included
