# hodos-52-generated-summaries: a generated summary is served while its source's hash holds

## Why

An extracted sentence may route worse than a written one, and a stale written one is worse than either.

## What Changes

- A generated summary is stored with the hash of its requirement's text; the flat index serves it while that hash holds,
  the extracted summary otherwise.

## Impact

`index` spec: one requirement modified.
