# hodos-26: hodos check terms reports a name with two meanings and a term defined twice

## Why

One word for two things is the contradiction a reader cannot see from either place.

## What Changes

- `TermMeanings` reports a word two terms share as a name or an alias, and a term whose `definition` fields differ.
- Equal definitions, compared without surrounding space, are no finding of this gate.

## Impact

`consistency` spec: one requirement modified.
