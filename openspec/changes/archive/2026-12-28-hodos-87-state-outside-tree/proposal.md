# hodos-87-state-outside-tree: a tree may be read-only

## Why

hodos wrote `.hodos/` into the tree it read and read `hodos.yml` from its root, so a read-only tree, or one that must
stay free of tool files, could not be indexed or searched.

## What Changes

- The global option `--state <folder>` keeps the index, the cache and the vectors in that folder, not in `.hodos/`.
- The global option `--config <file>` reads the settings from that file, not from `hodos.yml` at the root.
- Both are read by `index`, `route`, `search`, `open`, `neighbours`, `export llms-txt`, `mcp` and `serve`; with neither
  option every output and every path stays as before.

## Impact

`index` spec: one requirement added.
