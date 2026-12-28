# hodos-84: the commit guard skips a shell redirect

## Why

The guard read a redirect such as `2>/dev/null` as a pathspec, so it scanned every tracked change and refused a clean
commit for a term in a file it never took.

## What Changes

- A redirect token, and the file a bare `>` names, is skipped when the guard reads a commit's arguments.

## Impact

`loop` spec: one requirement modified.
