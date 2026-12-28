## ADDED Requirements

### Requirement: Cached runs print as uncached ones
A cached run SHALL print as an uncached one (`CacheAssembly`).
A cold, a warm and an uncached run SHALL print the same and write the same index over every stand tree, every profile
fixture and hodos's own pages, after any edit and with every entry damaged. No build task SHALL take the cache as an
input: the own runs leave `.hodos/cache/` out and run uncached under `-PnoCache`; the plugin's task leaves `.hodos/` out
and keeps the cache as its local state (`HodosPlugin`).
#### Scenario: A random edit
- **WHEN** a random file of a tree with a warm cache is edited
- **THEN** the cached run prints what the uncached run prints
#### Scenario: Every entry damaged
- **WHEN** every entry of a warm cache has one byte changed
- **THEN** the run prints what the uncached run prints
