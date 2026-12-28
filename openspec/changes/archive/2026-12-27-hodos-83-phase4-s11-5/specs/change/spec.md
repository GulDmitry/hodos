## MODIFIED Requirements

### Requirement: A revision is read as its own tree
A revision SHALL be written once under `.hodos/revisions/<commit>/` as its commit held it, through a temporary folder
and one rename, and read with its own configuration by the assembly reading the working tree (`GitRevisions`,
`RevisionAssembly`). A submodule link of the commit SHALL be skipped, and a write that fails SHALL leave no temporary
folder. A revision no commit carries, or a tree in no repository, SHALL be refused naming why.
#### Scenario: A revision written
- **WHEN** a revision is asked for the first time
- **THEN** its files are written as its commit held them, and a second ask writes nothing
#### Scenario: A submodule link
- **WHEN** a revision holds a submodule link
- **THEN** the link is skipped and the files of the tree are written
#### Scenario: A failed write
- **WHEN** a write fails
- **THEN** no `writing-*` folder stays under `.hodos/revisions/`
#### Scenario: An unknown revision
- **WHEN** no commit carries the revision `nowhere`
- **THEN** the run exits 2 naming `nowhere`

### Requirement: A reviewed link turns suspect when its specification changes
`hodos check --stamp` SHALL write `hodos-stamps.json`, sorted, holding each `tests`, `realizes`, `specifies` and code
`mentions` link with the fingerprint of its specification end (`StampsFile`), the requirement for a `specifies` link.
A stamped link whose specification end has another fingerprint SHALL be suspect, and a stamp whose link is gone stale
(`StampsGate`); an unstamped link SHALL give no finding, and no stamps file one notice.
#### Scenario: A suspect link
- **WHEN** a requirement is reworded after its link was stamped
- **THEN** the link is reported suspect until `--stamp` runs again
#### Scenario: A requirement bound to an operation
- **WHEN** the requirement of a `specifies` link to an operation is reworded after the link was stamped
- **THEN** the link is reported suspect

### Requirement: The paths touched since a revision
The paths touched since a revision SHALL be every path of the tree differing between that revision's commit and the
working tree, committed, staged, unstaged or untracked; an ignored file and a path under `.hodos/` SHALL never be
touched (`GitRevisions`).
#### Scenario: Touched in every way
- **WHEN** since a revision one file is committed anew, one staged, one changed unstaged, one added untracked and one
  ignored file written
- **THEN** the first four are touched, sorted, and the ignored file is not
#### Scenario: The revisions folder not ignored
- **WHEN** the tree does not ignore `.hodos/` and a revision was written under it
- **THEN** no path under `.hodos/` is touched

## ADDED Requirements

### Requirement: A link of an exempt file gets no stamp
A link whose source file the `exempt` key holds out of `stamps` SHALL get no stamp and no finding (`Stamps`,
`StampsGate`); hodos exempts its archived changes.
#### Scenario: A link of an archived change
- **WHEN** the source file of a link is exempt from `stamps`
- **THEN** `--stamp` writes no stamp for it and the gate reports none
