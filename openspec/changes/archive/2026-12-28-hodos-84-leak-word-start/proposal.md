# hodos-84: a leak term matches at a word's start

## Why

A term matched anywhere inside a word, so a library name holding a term's letters failed the gate.

## What Changes

- A term starting with a letter or digit matches only where no letter or digit precedes it.

## Impact

`check` spec: one requirement modified.
