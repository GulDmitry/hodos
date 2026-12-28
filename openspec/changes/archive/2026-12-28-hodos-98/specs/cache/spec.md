## ADDED Requirements

### Requirement: An index page's segment is kept by its hash
The index SHALL keep one segment a page in `.hodos/cache/index/segments/`, named by tool key, profile hash and path
(`SegmentsFolder`). A run SHALL compile only the pages whose text or context changed, then merge every segment into the
tables in one streamed pass, so the folder equals a full rebuild (`PagedIndex`). A tree adding facts to its pages stays
paged (`PagedRewritingTree`). A gone page's segment SHALL be dropped.
#### Scenario: One page edited
- **WHEN** one page's prose changes
- **THEN** one segment is compiled and the folder equals a full rebuild
#### Scenario: A renamed mention
- **WHEN** one page renames what another page mentions
- **THEN** both are compiled and the folder equals a full rebuild
#### Scenario: A page deleted
- **WHEN** a page is deleted
- **THEN** its segment goes and the folder equals a full rebuild
#### Scenario: A tree with layers
- **WHEN** layers are configured and one spec page is edited
- **THEN** one segment is compiled and the folder equals a rebuild

### Requirement: Freshness reads sizes and times before text
The index SHALL keep each source's size, modification time and hash in `.hodos/cache/index/stamps.json`
(`SourceStamps`). A source SHALL be opened and hashed only when its size or time changed, or its time is not older than
the stamps file's (git's racy rule); `--no-cache` SHALL hash every source.
#### Scenario: No source changed
- **WHEN** no source changed since the stamps were written
- **THEN** freshness opens no source file
#### Scenario: A change inside one clock tick
- **WHEN** a source changes keeping its size and a time not older than the stamps file's
- **THEN** it is hashed and the index is rebuilt
#### Scenario: No cache
- **WHEN** the cache is off
- **THEN** every source is hashed
