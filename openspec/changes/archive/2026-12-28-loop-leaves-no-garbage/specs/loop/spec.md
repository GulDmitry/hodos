## ADDED Requirements

### Requirement: The end leaves no worktree and no branch
`StopAll` SHALL remove each landed task and `worktree-agent-*` worktree and branch and name what stays; `--done` SHALL do
the same, then refuse naming what is left and each dead loop's `lib.<pid>` copy (`Landed`, `Leftovers`).
#### Scenario: A stop sweeps what landed
- **WHEN** the loop stops, `abc-1-slug` and `worktree-agent-1` are landed and `abc-2-slug` holds an unlanded commit
- **THEN** the first two worktrees and branches are gone and one blocker line names `abc-2-slug`

### Requirement: A closed task leaves no worktree and no branch
Closing a task SHALL remove its landed worktrees and branches and refuse while one is dirty or unlanded (`Landed`).
#### Scenario: A closed task leaves no tree
- **WHEN** `ABC-3` is Done and `abc-3-slug` is landed
- **THEN** its worktree and branch are gone and those of `abc-30-other` stay

## MODIFIED Requirements

### Requirement: --merge lands build branches in order
`--merge` SHALL remove the merged branch with its worktree (`Merge`).
#### Scenario: A merged branch is gone
- **WHEN** branch `one` merges cleanly
- **THEN** its worktree and its branch are gone
