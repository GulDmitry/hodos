# hodos-8: file selectors and ignore rules give each file its role

## Why

A rule applies to one role of file, and a tree holds folders the format never meant as specification.

## What Changes

- `FileSelectors` gives a file the role of the first selector whose glob and header pattern match it, with the header's
  named groups as attributes; a path an ignore rule matches gets no role.
- The profile record carries its ignore rules.
- Loading fails on a mention pattern without its id group (`prefix` and `n` for `by-prefix`) and on a node rule or a
  scope naming a file id no selector declares.

## Impact

`profile` spec: two requirements modified. `adapter/profile` gains `FileSelectors` and `FileRole`; no command reads a
role yet.
