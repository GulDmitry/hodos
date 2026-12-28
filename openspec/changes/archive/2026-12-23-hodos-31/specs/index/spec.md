## MODIFIED Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges and meta, sorted (`IndexCompiler`, `IndexFile`)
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
