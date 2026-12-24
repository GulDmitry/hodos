# hodos-82-verb-caps: neighbours lists both directions of an edge kind, and a verb cap is a positive integer

## Why

An edge kind read one way hides what points at a node; a cap of zero would cut every answer to its continuation line.

## What Changes

- `neighbours --edge` lists both directions of that kind, each line marked `in` or `out`.
- `caps.route-tokens` joins the verb caps; a cap of zero or less exits 2 naming its key.

## Impact

`index` spec: two requirements modified.
