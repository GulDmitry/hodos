# A done task leaves no worktree and no branch behind

## Why

The loop removed a merged branch's worktree but kept the branch, closed tasks left theirs, and a stop only pruned
folders: worktrees and branches piled up.

## What Changes

- `--merge` removes the branch with its worktree.
- Closing a task removes its landed worktrees and branches; a dirty or unlanded one refuses the close.
- The loop's stop sweeps the same way over task and agent branches and names what stays.

## Impact

`loop` spec: three requirements modified, five scenarios added.
