# hodos-39: hodos export llms-txt writes the flat index in the llms.txt shape

## Why

A tool that reads llms.txt gets the same index with no hodos installed.

## What Changes

- `hodos export llms-txt` prints a title, a summary line and one link line per requirement: its title, its path with its
  anchor and its summary.

## Impact

`index` spec: one requirement modified; new commands `export` and `export llms-txt`.
