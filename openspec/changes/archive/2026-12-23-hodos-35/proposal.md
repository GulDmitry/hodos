# hodos-35: A glossary alias expands a search query to its canonical term

## Why

A task is written in the user's words and the specification in its own.

## What Changes

- The compiled index holds each term with its aliases and defining node; search reads an alias as the term's name.
- `open` refuses an alias, naming the term it aliases.

## Impact

`index` spec: one requirement modified.
