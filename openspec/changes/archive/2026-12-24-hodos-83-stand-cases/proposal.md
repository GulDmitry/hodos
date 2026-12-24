# hodos-83-stand-cases: a case may name the read-first row it stands for

## Why

The stand holds one case per row of the read-first table of the agent instructions, and a rule test checks that no row
lacks its case or has two; the row must be written in the case for the test to read it.

## What Changes

- A case MAY name `row`, the first cell of the read-first row it stands for; the run reads it and ignores it.

## Impact

`nav` spec: one requirement modified.
