# hodos-13: a manifest declares the prefixes and ranges each file owns

## Why

A format that assigns id ranges to files breaks silently when an id is declared in another file.

## What Changes

- A namespace's `prefixes-from` and a scope's `alias-from` name a file id and a JSON Pointer into that YAML file, read through
  `StrictYaml` (`Manifest`); the example profile's JSONPath becomes `/prefixes`.
- A manifest entry is a prefix, or a prefix with `from`, `to` and the owning `file`, relative to the manifest's folder.
- A prefix no node rule of its namespace declares, and a pointer naming nothing, fail loading the manifest.
- An id declared outside the file owning its range is one `range-owner` diagnostic naming the id and both files
  (`RangeOwners`).

## Impact

`profile` spec: one requirement modified. No command reads a manifest yet.
