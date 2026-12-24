# hodos-89-proof: a cached run is proven equal to an uncached run, and no build task reads the cache

## Why

A kept result may never differ from a fresh one ([caching research](../../../../docs/research/caching.md)). A run of the
Gradle plugin wrote `.hodos/cache/` into its own inputs, so an unchanged tree was never up to date.

## What Changes

- `CacheAssemblyTest` compares a cached, a cold and an uncached run over every stand tree, every profile fixture,
  hodos's own pages, a random edit and a damaged cache.
- The own runs leave `.hodos/cache/` out of their inputs; `-PnoCache` runs them uncached.
- The plugin's task leaves `.hodos/` out of its inputs and declares the cache folder its local state.

## Impact

The `cache` spec gains one requirement; decision 0021 records what is kept.
