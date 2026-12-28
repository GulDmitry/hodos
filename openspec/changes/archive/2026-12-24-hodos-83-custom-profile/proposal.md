# hodos-83-custom-profile: a custom format is read, checked and advised end to end

## Why

A custom format was proven only by a profile that loaded; no fixture showed its graph, its findings or its advice.

## What Changes

- `examples/profiles/custom/` holds the custom profile and a fixture planting four defects; `profileTestCustom` runs it in
  the gate.
- `qualify-reference` reads a namespaced id (`section:2` against the written `2`), names the file declaring the target as
  its owner, and leaves a mention already qualified alone.
- `declare-local-scope` leaves out an id shape the profile already declares private to each file.

## Impact

`advise` spec: two requirements modified. A manifest prefix applying per folder, already required by `profile`, is now
built so (`ManifestFacts`); a mention outside a prefix's folder still takes its namespace when its own folder gives none.
