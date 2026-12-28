# hodos-83-kept-tree: a run reads each file once and builds its graph once

## Why

`SpecTree.graph()` walked, read, parsed and resolved the whole tree on every call, 18 times per `check` on hodos: 83 % of
the gates' time ([caching](../../../../docs/research/caching.md)). Two gates of one run could also read two states of a page
edited meanwhile.

## What Changes

- A run reads each page and source file once, builds its graph once and each page's neutral tree once for its gates
  (`KeptTree`); every gate of the run reads that one snapshot. The findings stay byte for byte the same.
- The requirement drops its gitignore clause, which the next requirement already states.

## Impact

`check` spec: one requirement modified.
