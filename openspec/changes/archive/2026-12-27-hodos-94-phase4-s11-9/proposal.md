# hodos-94-phase4-s11-9: kept text reaches the `nav` arms, never the shipped index

## Why

Decision 0029 keeps the extracted flat index as the shipped one: the arm `flat+generated` gave no gain and
`flat+shortlist-expanded` failed on recall. `Indexing` still served the kept lines and searched the kept queries once a
kept file existed, and two index requirements said so.

## What Changes

- `index`: the two requirements on kept lines and kept queries apply to the `nav` arms `generated` and
  `shortlist-expanded`; `hodos index`, the verbs and MCP serve the extracted index with or without a kept file.
- `nav`: the ceiling ranks as the shortlist does (`Shortlist.rankedIds`), glossary synonyms taking no place.
- `Indexing` serves the extracted index; the kept file feeds the `nav` arms alone.

## Impact

`index` spec: 2 requirements modified. `nav` spec: 1 modified. A kept file no longer changes what `hodos index` prints.
