# hodos-82: an OpenSpec rename points the change at the renamed requirement

## Why

A `RENAMED` delta changes a requirement's id; a change that does not record it leaves the old id dangling in every reader.

## What Changes

- `ChangeDeltas` reads each `FROM:` and `TO:` pair of a `## RENAMED Requirements` section: the change specifies the
  requirement under its new title, the edge's attribute `renamed-from` holding the old id.
- A `FROM:` without its `TO:` gives no edge, as `openspec` refuses such a delta.

## Impact

`profile` spec: the OpenSpec requirement gains the rename. The built-in profile's fixtures gain a renamed requirement.
