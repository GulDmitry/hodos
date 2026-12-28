# hodos-82-structure-reachable: structure and reachable read a tree as its format and its hosts do

## Why

The second check measurement judged structure at 0.15 and reachable at 0.23: a lower-case glossary header, prose sections
OpenSpec ignores, entry files found by name and pages reached by route or by a named path were reported
([evidence](../../../../docs/research/reachability.md)).

## What Changes

- A column named by its header matches it whatever its case.
- An ignore rule gains `levels` and `except`; OpenSpec ignores a spec's other level-two sections, a delta heading excepted,
  and every table of a proposal.
- OpenSpec's default roots add the entry files a host or an agent finds by name; fixtures, resources and schema templates are
  exempt from `reachable`.
- A symbolic link to a page of the tree is read once, at its target.
- `reachable` follows a code span naming a document's path or a folder template, and a site route naming one document.

## Impact

`check` spec: one requirement modified, one added. `profile` spec: four requirements modified, one added.
