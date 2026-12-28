# hodos-2: the neutral document tree

## Why

A profile selects headings, rows and cells; they must exist as a tree naming no format before any rule runs.

## What Changes

- `core/tree/` holds `DocumentTree`: an optional header, then headings, tables of rows and cells, list items, fenced blocks and
  passages, each with its `Span`; inline text, code and links inside them.
- `adapter/markdown/DocumentTreeBuilder` builds it over commonmark-java with the GFM tables extension.
- The requirement names its code anchors and gains three scenarios: inline nodes in a cell, a table in a fence, a list item.

## Impact

`graph` spec: one requirement gains anchors and scenarios; no gate or command changes.
