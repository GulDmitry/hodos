# hodos-22: hodos check index reports a capability the index misses, repeats or describes differently

## Why

The index is the first page an agent reads; a capability missing from it does not exist for that agent.

## What Changes

- `IndexGate` compares the capability nodes with the table rows of the index page the key `index` of `hodos.yml` names:
  a capability no row links, one two rows link, a row linking none, and a row's Purpose differing from its spec's.
- No index configured gives one notice; hodos's own `hodos.yml` names `openspec/specs/README.md`.

## Impact

`check` spec: one requirement modified. `Configuration` gains `index`.
