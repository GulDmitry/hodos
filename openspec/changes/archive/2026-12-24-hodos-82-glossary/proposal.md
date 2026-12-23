# hodos-82-glossary: the OpenSpec profile reads a glossary table into term nodes

## Why

Search expands a query by a term's aliases, so a term node needs its title and aliases; OpenSpec has no glossary of its
own, and the built-in profile gave no term node at all.

## What Changes

- A file `glossary.md` of an OpenSpec tree is a glossary: each row of its `Term | Aliases | Definition` table is one term
  node in the corpus-wide namespace `term`, with the fields `title`, `aliases` and `definition`.
- No mention rule marks a term in OpenSpec text yet, so `hodos check terms` reads the glossary's meanings alone.

## Impact

`profile` spec: one requirement added. The built-in profile gives the kind `term`.
