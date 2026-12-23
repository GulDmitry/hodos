# 0003 — OpenSpec first, every format an adapter

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-kinds)

## Status

Accepted 2026-12-23. The adapter-per-format part is superseded by [0008](0008-one-typed-graph-built-by-format-profiles.md).

## Context

- The gates are about a specification agents read: links, reachability, an index, requirements with scenarios.
- OpenSpec is the format hodos's own specs use and the one with archived changes to draft cases from.
- Other formats hold the same things under other headings.

## Decision

- The model in `core` speaks of documents, links, anchors, capabilities, requirements and scenarios, never of a format.
- A format is a package in `adapter` that reads files into that model; OpenSpec is the first.
- Plain Markdown is a format too: the link and anchor gates need nothing more.
- The format is chosen by configuration, never guessed from a folder name.
- A gate that needs a fact a format cannot give reports nothing for that format, and says so once.

## Rejected

- OpenSpec's shape as the model: every later format would be translated into another format's words.
- A plugin system loaded at run time: no second format exists yet to prove its contract.

## Reopen when

- A second format needs a fact the model cannot hold without naming that format.
