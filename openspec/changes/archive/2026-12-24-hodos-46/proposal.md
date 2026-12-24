# hodos-46: hodos nav draft writes a case from each archived change

## Why

Writing cases by hand keeps a team from measuring, and every archived change already holds a task and the requirements it touched.

## What Changes

- A drafter over the change nodes: the task from the proposal without the gold's titles and ids, the gold from the delta.
- The case pins a commit at which every gold exists: the one before the change, or the change's own when it added a gold.
- `hodos nav draft <cases>` writes the drafts and keeps every existing case file.

## Impact

`nav` spec: one requirement modified.
