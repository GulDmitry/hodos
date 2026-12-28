# hodos-89-run: a run reads and writes the cache of its tree, and a whole run's findings and advice are kept

## Why

A repeated `hodos check` or `hodos advise` over an unchanged tree should print what it printed, without running every
gate again ([caching research](../../../../docs/research/caching.md)). A rules file or a descriptor set changed while
the index stayed fresh: they were no index source.

## What Changes

- `--no-cache` on every command reading a tree; `CacheAssembly` opens the cache folder and ends the run.
- `RunKey` hashes the tool key, `hodos.yml` and the index meta; the index sources gain the rules and proto files and
  the source roots that exist.
- A whole run's gate results are kept with the `holds` answers they asked (`AskedTree`); `leaks` runs on every run.
- Advice is kept while `leaks` reports nothing.

## Impact

The `cache` spec gains two requirements.
