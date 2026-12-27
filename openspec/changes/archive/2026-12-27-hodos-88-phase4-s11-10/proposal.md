# hodos-88-phase4-s11-10: refresh defects

## Why

`checkFixTrailers` judged only a commit carrying `Case`: 23 of 28 commits with a postmortem trailer went unjudged, and
`Class` was free text.

## What Changes

- `spec-changes`: a commit carrying any of the four trailers is judged for all four; `Class` names a word of
  `fix-classes.txt`.

## Impact

`spec-changes` spec: one requirement modified. Commits whose `Class` is free prose turn red until the squash rewrites it.
