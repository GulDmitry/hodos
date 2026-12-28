# hodos-98: hodos serves a specification larger than any context and any memory

## Why

Every verb read the whole `.hodos/index.json`, any change rebuilt all of it, and `hodos index` failed past
`caps.flat-index-tokens`: a large specification was refused by a token limit and held whole in memory.

## What Changes

- The index is the folder `.hodos/index/` of key-sorted tables read by lookup (decision 0032).
- A changed page recompiles its own segment alone; freshness reads sizes and times, not every source.
- The flat index past its cap is its ids alone, never a refusal; a caller sets the page size of an answer.
- Search skips the postings blocks that cannot reach the page; route ranks from a window of the best nodes.
- A gate reads the tree a page at a time, or names why it needs the whole tree.

## Impact

`index` spec: five requirements modified, four added. `mcp`: one added. `check`: one added. `cache`: two added.
