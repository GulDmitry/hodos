# hodos-94-specs-from-code: the index shapes, kept model text and billed tokens, read off their code

## Why

HODOS-94 built what its index-cost experiments ran on: index shapes, a shortlist, a two-level index, concern filters,
model-written lines and queries kept beside the tree, billed tokens and the ceiling at each k, each pinned by a test,
and no requirement states it. Its archived change `hodos-94-ceiling-requirements` already holds the ceiling's ranking.

## What Changes

- `index`: `hodos index --shape`, `hodos index --write`, kept queries in the postings; the kept file is the one the key
  `index-summaries` names.
- `nav`: the variants shaping the `flat` arm's index, the shortlist, the two-level and the concern arms, billed tokens,
  and the ceiling's recall at each k.

## Impact

`index` spec: 3 requirements added, 1 modified. `nav` spec: 5 requirements added. Tests added: a blank
`index-summaries` key, and a concern arm with no `nav.concern-ids` key.
