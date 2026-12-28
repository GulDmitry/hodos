# hodos-34: hodos search ranks nodes by BM25 over title, summary, own text and code anchors

## Why

A model that knows a word of what it needs should not read the whole index to find it.

## What Changes

- Postings in the compiled index, a weight per field; `hodos search` with `--kind`, ties broken by id; BM25 is hodos's own code.
- The index meta hashes the profile's text, so a changed profile makes the index stale.
- The built-in profile ignores a profile's fixtures, so `indexOwn` indexes hodos's whole tree.
- A profile's `summary` field is a node's summary; a cut summary never ends inside a code span or a link.

## Impact

`index` spec: four requirements modified; `cli` gains `hodos search`.
