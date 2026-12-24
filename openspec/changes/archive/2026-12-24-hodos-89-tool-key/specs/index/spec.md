## MODIFIED Requirements

### Requirement: The index is compiled from the graph and is byte-identical on rebuild
`hodos index` SHALL write `.hodos/index.json`: nodes, edges, terms, postings, routes and meta, sorted (`IndexCompiler`, `IndexFile`)
([0009](../../../../../../docs/decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)), by rename.
Meta SHALL hold the schema, the tool key, the profile and hodos's version and each source's hash, and no time, host or outer path.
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

### Requirement: A changed profile makes the index stale
The index meta SHALL hold the hash of the profile's text, the tree's own profile before the built-in one of its name
(`IndexMeta`, `Profiles`), so a verb rebuilds the index after the profile changed.
Its tool key SHALL be the digest of hodos's classes, resources and runtime jars' names the build writes (`ClassesDigest`) and
the Java feature version (`ToolKey`), `development` with no digest, so another hodos build's index is rebuilt too.
#### Scenario: The profile changed
- **WHEN** the profile's text changes after the index was written and a verb runs
- **THEN** the verb answers from a rebuilt index
#### Scenario: Written by another build
- **WHEN** another hodos build wrote the index and a verb runs
- **THEN** the verb answers from a rebuilt index
