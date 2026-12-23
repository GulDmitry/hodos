# hodos-17: a table or heading no rule claims is an unmatched-structure finding

## Why

A format drifts by one new table at a time; a structure no rule reads is content no gate sees.

## What Changes

- After the node rules run, every heading and table of a file with a role that no rule claims is one
  `unmatched-structure` diagnostic, which `hodos check structure` reports.
- An ignore rule claims a heading by `heading: <pattern>` or a table by `table: <header pattern>`, of one role by `in`.
- The profile `openspec` ignores its section headings; hodos's own specs and changes hold no unmatched structure.

## Impact

`profile` spec: one requirement modified, one added; the schema gains two ignore keys.
