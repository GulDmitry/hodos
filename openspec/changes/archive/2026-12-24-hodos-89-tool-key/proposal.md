# hodos-89-tool-key: the index meta holds the tool key, and the index is written by rename

## Why

A stored index stayed fresh across hodos builds whose version string was equal, so a changed compiler answered from an
index the old one wrote; a write cut short left half an index for the next reader.

## What Changes

- The build writes the tool key, a digest of every ring's classes and resources and the runtime jars' names, as a
  resource of `cli`; with the Java feature version it is the meta's `tool`, schema 4. A build with no key says `development`.
- An index written by another build is rebuilt, as one under a changed profile is: no new line of output.
- `.hodos/index.json` is written to a temporary file beside it and renamed over it.

## Impact

`index` spec: one requirement gains the tool key, the rename and a scenario. `build-tools`: `ClassesDigest`; `cli`:
`ToolKey`, the `toolKey` task; `core`: `IndexMeta`; `adapter`: `FreshIndex`, `IndexFile`.
