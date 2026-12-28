# hodos-33: The flat index is one line per requirement under a token cap

## Why

One always-loaded level beat a hierarchy in the one controlled study, and it helps only while it fits.

## What Changes

- `hodos index` prints the flat index, one line of id and summary per requirement, and exits 1 past `caps.flat-index-tokens`.
- A token is counted as four characters, rounded up; `./gradlew gate` indexes hodos's own specs (`indexOwn`).

## Impact

`index` spec: one requirement modified; `hodos.yml` gains `caps.flat-index-tokens`; the gate gains `:cli:indexOwn`.
