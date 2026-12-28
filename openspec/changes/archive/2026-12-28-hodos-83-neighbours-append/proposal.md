# hodos-83-neighbours-append: neighbours appends to search's list, and an answer may name a title

## Why

Ranking a link right after its hit put it above search hits and lowered the mean reciprocal rank on every corpus. An answer
naming a requirement by its title scored zero although the model found the right requirement.

## What Changes

- `neighbours` keeps search's list unchanged and appends the requirements it reaches after it: direct links first, then
  requirements two hops away through a shared code symbol or change, each once.
- An answer entry that is no id resolves to the requirement whose title it names.

## Impact

`stand` spec: one requirement modified. `nav` spec: one requirement added.
