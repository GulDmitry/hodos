# cache Specification

## Purpose
Holds what hodos keeps between runs of one tree, where it keeps it and when it drops it; read it before keeping a result.

## Requirements

### Requirement: An entry is served whole
An entry SHALL be served only whole (`CacheFolder`).
Each entry SHALL be one file in `.hodos/cache/`, or in `cache/` of the `--state` folder, holding its key, its payload's SHA-256 and its payload, written to a
temporary file and renamed. An entry whose key, hash or shape differs, or that cannot be read, SHALL be a miss, never
an error. The folder SHALL carry a `.gitignore` holding `*` and a `CACHEDIR.TAG`; a read alone SHALL create nothing.
`NoCache` SHALL read and write nothing.
#### Scenario: An entry cut short
- **WHEN** an entry lost its last bytes
- **THEN** reading its key is a miss
#### Scenario: An entry copied under another key
- **WHEN** an entry's file is copied to the name of another key
- **THEN** reading that key is a miss
#### Scenario: Two runs write one key
- **WHEN** two runs both missed a key and both write it
- **THEN** each reads the whole entry

### Requirement: An unused entry is dropped
An entry of the cache folder the last two runs did not use SHALL be deleted (`CacheFolder`).
A run SHALL record the keys it read or wrote and those of the run before, written by rename. A run naming the keys of
the last one SHALL not shift them; a missing or unreadable record SHALL delete nothing. No entry SHALL be dropped by
its age.
#### Scenario: Three runs
- **WHEN** three runs each use one other entry
- **THEN** the first run's entry is deleted and the second's is kept
#### Scenario: The same run twice
- **WHEN** a run uses the same keys as the run before it
- **THEN** the entries of the run before that are kept

### Requirement: Declared types are kept per file
Types SHALL be kept per file (`DeclaredTypes`).
Each type SHALL be a name with its first and last line, in declared order, kept under the tool key, the file's path and
its text's hash. The file SHALL be parsed only on a miss or a payload that is no type list.
#### Scenario: An unchanged file
- **WHEN** a file's path and text are those of a kept entry
- **THEN** its types are served with no parse
#### Scenario: The same text under another path
- **WHEN** a file of a kept text is moved
- **THEN** its types are parsed again

### Requirement: A run is keyed by its reads
A run's cache key SHALL cover all it reads (`RunKey`).
The key SHALL hash the tool key, the text of `hodos.yml` or of the file `--config` names, the commit `--since` names
and the index meta. The meta's sources SHALL hold
`hodos-stamps.json`, each `layers.rules` and `layers.proto` file and each configured source root that exists. Every
command reading a tree SHALL take `--no-cache`, which reads and writes no entry (`CacheAssembly`); a build with no tool
key SHALL run uncached. A run SHALL end its cache once its command printed.
#### Scenario: No cache
- **WHEN** `hodos check --no-cache` runs over a tree with a source file
- **THEN** no file is written under `.hodos/cache/`
#### Scenario: A changed descriptor set
- **WHEN** a configured descriptor set changes
- **THEN** the index is stale
#### Scenario: Another earlier revision
- **WHEN** `hodos check --since` names another commit over an unchanged tree
- **THEN** the kept run is not served

### Requirement: A run's key covers the SCIP and app index files
The index meta's sources SHALL also hold each `layers.scip` file and the stored `app-index.json`, read from the tree whatever `--state` says (`ConfigurationAssembly`).
#### Scenario: A changed SCIP index
- **WHEN** only a `layers.scip` file or the stored `app-index.json` changes
- **THEN** the kept run is not served

### Requirement: Whole runs are kept
Results SHALL be kept by run key (`CachedGates`).
A run of every gate SHALL keep each gate's result with each path it asked the tree about and the answer (`AskedTree`),
served only while each answers the same. No entry SHALL be read for advice or written while `leaks` reports. A run of
selected gates SHALL read the entry and never write it. Advice SHALL be keyed by the run key and the kept findings.
#### Scenario: A file created where a broken link pointed
- **WHEN** a warm run's broken link points outside the tree and that file is created
- **THEN** the link's finding is gone
#### Scenario: A leak term added
- **WHEN** a leak term a page names is added after a warm run
- **THEN** its leak is reported
#### Scenario: A leak reported
- **WHEN** `leaks` reports a page
- **THEN** advice is computed again and not kept

### Requirement: Cached runs print as uncached ones
A cached run SHALL print as an uncached one, in whatever folder it keeps its entries (`CacheAssembly`).
A cold, a warm and an uncached run SHALL print the same and write the same index over every stand tree, every profile
fixture and hodos's own pages, after any edit and with every entry damaged. No build task SHALL take the cache as an
input: the own runs leave `.hodos/cache/` out and run uncached under `-PnoCache`; the plugin's task leaves `.hodos/` out
and keeps the cache as its local state (`HodosPlugin`).
#### Scenario: A random edit
- **WHEN** a random file of a tree with a warm cache is edited
- **THEN** the cached run prints what the uncached run prints
#### Scenario: Every entry damaged
- **WHEN** every entry of a warm cache has one byte changed
- **THEN** the run prints what the uncached run prints

### Requirement: A gate reading files outside the sources runs live
`leaks`, `hidden` and `agents` SHALL run on every run and never be kept, as each reads a file outside the tree's
sources: the terms file, an entry file, the linter's result (`CachedGates`).
#### Scenario: An entry file or a linter report changed
- **WHEN** an entry file gains an invisible character, or the recorded linter report gains an error, after a warm run
- **THEN** its finding is reported

### Requirement: A mount's files key the run
The index meta's sources SHALL hold each file of each mount under its mount id, so an edit of mounted code drops the
kept run, whatever folder keeps it (`ConfigurationAssembly`).
#### Scenario: A file of a mount
- **WHEN** the mount `api` holds `A.java`
- **THEN** the run's sources hold `api/A.java`

### Requirement: A model verdict is kept per model and question
`hodos check meaning` SHALL keep each model answer under a key made of the model's name and the whole conversation. So a pair
whose two bodies, model and prompt are unchanged is not asked again, and a changed body or another model is (`KeptVerdicts`).
#### Scenario: A second run over unchanged text
- **WHEN** the same conversation is asked twice of the same model
- **THEN** the model is called once
#### Scenario: A changed body
- **WHEN** one body of the pair changes
- **THEN** the pair is asked again

### Requirement: An index page's segment is kept by its hash
The index SHALL keep one segment a page in `.hodos/cache/index/segments/` of the state folder, named by tool key, profile hash and path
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
The index SHALL keep each source's size, modification time and hash in `.hodos/cache/index/stamps.json`,
or under the `--state` folder (`SourceStamps`). A source SHALL be opened and hashed only when its size or time changed, or its time is not older than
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
