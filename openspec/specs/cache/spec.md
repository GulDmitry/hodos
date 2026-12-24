# cache Specification

## Purpose
Holds what hodos keeps between runs of one tree, where it keeps it and when it drops it; read it before keeping a result.

## Requirements

### Requirement: An entry is served whole
An entry SHALL be served only whole and under its own key (`CacheFolder`).
Each entry SHALL be one file in `.hodos/cache/` holding its key, its payload's SHA-256 and its payload, written to a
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
A run's end SHALL delete each entry neither it nor the run before used (`CacheFolder`).
It SHALL record the keys it read or wrote and those of the run before, written by rename; a run naming the keys of the
last one SHALL not shift them, and a missing or unreadable record SHALL delete nothing. No entry SHALL be dropped by
its age.
#### Scenario: Three runs
- **WHEN** three runs each use one other entry
- **THEN** the first run's entry is deleted and the second's is kept
#### Scenario: The same run twice
- **WHEN** a run uses the same keys as the run before it
- **THEN** the entries of the run before that are kept

### Requirement: Declared types are kept per file
A source file's declared types SHALL be kept by its path and text (`DeclaredTypes`).
Each type SHALL be a name with its first and last line, in declared order, kept under the tool key, the file's path and
its text's hash. The file SHALL be parsed only on a miss or a payload that is no type list.
#### Scenario: An unchanged file
- **WHEN** a file's path and text are those of a kept entry
- **THEN** its types are served with no parse
#### Scenario: The same text under another path
- **WHEN** a file of a kept text is moved
- **THEN** its types are parsed again
