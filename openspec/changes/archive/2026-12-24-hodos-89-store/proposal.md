# hodos-89-store: hodos keeps pure results in a cache folder of its tree, and a source file's declared types in it

## Why

A repeated run over a mostly unchanged tree should cost less than its first, while a gate stays deterministic
([caching research](../../../../docs/research/caching.md)).

## What Changes

- The port `Cache` reads and writes an entry by its key; `NoCache` keeps nothing.
- `CacheFolder` keeps each entry in `.hodos/cache/` with its key and its payload's hash, written by rename; an entry
  that does not match is a miss. It drops an entry neither of the last two runs used.
- `DeclaredTypes` keeps a source file's declared types under its path and text hash.

## Impact

A new `cache` spec, three requirements.
