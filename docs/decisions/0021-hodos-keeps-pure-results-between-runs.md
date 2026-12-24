# 0021 — hodos keeps pure results between runs

[← decisions](README.md) · rule: [`cache`](../../openspec/specs/cache/spec.md) · evidence: [caching](../research/caching.md) · map: [`ARCHITECTURE.md`](../../ARCHITECTURE.md) · on [0009](0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md), [0012](0012-the-configuration-is-one-file-at-the-root-of-the-tree.md), [0016](0016-the-gradle-plugin-runs-the-distribution-in-its-own-jvm.md)

## Status

Accepted 2026-12-24.

## Context

- A repeated run over a mostly unchanged tree repeats the parse, the graph and every gate; a gate must stay
  deterministic, so a kept result may never differ from a fresh one.
- One process already builds one graph from one read of each file per run.

## Decision

- Kept, in a git-ignored `.hodos/cache/` per tree: each source file's declared types, by path and text; a whole run's
  findings with the paths each gate asked about; advice. Each entry is keyed by what it reads, under the tool key.
- The tool key is a digest of hodos's classes and its jars' names, a resource of `cli`: a build that changes a class
  changes every key, so no schema number is kept. A build with none runs uncached.
- Never kept: what derives from the clock, a model turn, the leak terms, a modification time or an absolute path.
- An entry is served whole or is a miss; an entry neither of the last two runs used is dropped. `--no-cache` reads
  and writes none, and the release run passes it.
- A cached, a cold and an uncached run print the same over every stand tree, every profile fixture, hodos's own
  pages and a random edit (`CacheAssemblyTest`); a difference is a key input missed, never baselined.
- The cache folder is no input of a build task: the own runs leave it out, and the plugin's task declares it local
  state.

## Rejected

- Each page's fragment kept with early cutoff for resolved edges: unmeasured, and its risk high for today's trees.
- Entries dropped by age: a tree read once a month would lose them all.

## Reopen when

- A run serves an answer a fresh run does not give, measured; or a tree large enough that the fragments pay.
