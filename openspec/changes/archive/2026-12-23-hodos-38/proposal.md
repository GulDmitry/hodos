# hodos-38: Every verb's answer stays under its token cap and continues by id

## Why

One oversized answer spends the context a small model needed for the next three hops.

## What Changes

- Each verb cuts its answer at `caps.<verb>-tokens` on a line border and ends it with a continuation id; `--continue` asks the rest.
- The id encodes the verb, its arguments, the offset and the index's hash, so nothing is kept between calls.

## Impact

`index` spec: one requirement modified; `hodos.yml` may set `caps.search-tokens`, `caps.open-tokens`, `caps.neighbours-tokens`.
