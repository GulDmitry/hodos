# change Specification

## Purpose
Holds how two revisions of a tree are compared by canonical id: `hodos diff`, drift, review stamps and `hodos impact`; read it before a check over a change.

## Requirements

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

### Requirement: A check compares with the revision it is given
`hodos check --since <revision>` SHALL read that revision as its own tree and give it to every gate needing two
revisions (`ChangeGates`); without it each such gate SHALL give one notice and no finding.
#### Scenario: No earlier revision
- **WHEN** `hodos check drift` runs without `--since`
- **THEN** it gives one notice and no finding

### Requirement: A requirement and its code move together
For a requirement both revisions hold, a changed fingerprint while no code symbol it names changed, or the reverse,
SHALL be one finding at the requirement; both or neither SHALL be none, as SHALL a requirement naming no code
(`DriftGate`). The finding SHALL be advisory unless `gating` names `drift` (`Gating`).
#### Scenario: A reworded requirement
- **WHEN** a requirement is reworded and the declaration of the code it names is unchanged
- **THEN** one advisory finding names the requirement
#### Scenario: Changed code
- **WHEN** the code a requirement names changes and the requirement's text does not
- **THEN** one advisory finding names the requirement and the code

### Requirement: Code is compared as the language prints it
A code symbol SHALL be compared by its text as the language prints it, comments and formatting left out: a member
anchor by its declarations, a type anchor by its signature and its members, sorted (`JavaMembers`).
#### Scenario: Another member changed
- **WHEN** a requirement names `Ledger#post` and only `Ledger#refund` changes
- **THEN** no finding names the requirement
#### Scenario: A type reformatted
- **WHEN** the type a requirement names only gains comments, is wrapped anew or reorders its members
- **THEN** no finding names the requirement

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

### Requirement: A link of an exempt file gets no stamp
A link whose source file the `exempt` key holds out of `stamps` SHALL get no stamp and no finding (`Stamps`,
`StampsGate`); hodos exempts its archived changes.
#### Scenario: A link of an archived change
- **WHEN** the source file of a link is exempt from `stamps`
- **THEN** `--stamp` writes no stamp for it and the gate reports none

### Requirement: Impact names what a change reaches
`hodos impact <path or symbol>...` or `--since <revision>` SHALL list each requirement naming a
symbol a touched file declares, each capability whose `governs` glob matches a touched file and each node linking a
touched page, with its reason; `--format json` SHALL print one document (`Impact`, `ImpactCommand`).
#### Scenario: A touched file
- **WHEN** a file declaring a symbol a requirement names is touched
- **THEN** the requirement is listed with that symbol as its reason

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
