# change Specification

## Purpose
Holds how two revisions of a tree are compared by canonical id and what `hodos diff` lists; read it before a check over a change.

## Requirements

### Requirement: A revision is read as its own tree
A revision SHALL be written once under `.hodos/revisions/<commit>/` as its commit held it, through a temporary folder
and one rename, and read with its own configuration by the assembly reading the working tree (`GitRevisions`,
`RevisionAssembly`). A revision no commit carries, or a tree in no repository, SHALL be refused naming why.
#### Scenario: A revision written
- **WHEN** a revision is asked for the first time
- **THEN** its files are written as its commit held them, and a second ask writes nothing
#### Scenario: An unknown revision
- **WHEN** no commit carries the revision `nowhere`
- **THEN** the run exits 2 naming `nowhere`

### Requirement: A node's fingerprint is its text
A node's fingerprint SHALL be the SHA-256 of its span's text, each run of white space read as one space; a
requirement's span holds its scenarios (`Fingerprints`).
#### Scenario: A requirement wrapped anew
- **WHEN** a requirement's lines are wrapped anew or moved in its file
- **THEN** its fingerprint is unchanged
#### Scenario: A scenario changed
- **WHEN** a scenario of a requirement changes
- **THEN** the requirement's fingerprint changes

### Requirement: Two revisions are compared by canonical id
Two revisions SHALL be compared by canonical id only: a node only the later holds is added, one only the earlier
holds removed, one both hold with another fingerprint changed (`GraphDiff`). A rename SHALL count only where the
later revision records it; no match SHALL be guessed.
#### Scenario: A recorded rename
- **WHEN** a change records that requirement `pay` is renamed `settle`
- **THEN** `settle` is listed renamed from `pay`
#### Scenario: A retitled requirement
- **WHEN** a requirement is retitled and no rename is recorded
- **THEN** the old id is listed removed and the new one added

### Requirement: hodos diff lists what changed
`hodos diff <earlier> [<later>]` SHALL print one line `<kind> <canonical id>` per requirement added, removed, changed
or renamed, sorted, the working tree when the later revision is left out; `--format json` SHALL print one document
(`DiffCommand`, `ChangesJson`).
#### Scenario: Two revisions
- **WHEN** a commit rewords one requirement and retitles another
- **THEN** the reworded one is listed changed, the old title removed and the new one added
