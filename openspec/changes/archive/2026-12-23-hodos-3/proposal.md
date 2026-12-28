# hodos-3: the links gate reads the graph

## Why

The links gate read a document model of its own beside the graph: a second source of truth for documents, anchors and links.

## What Changes

- `MarkdownReader` emits a fragment: one document node per page, one section node per heading, one links edge per link with
  its span, the destination as written and its link text; a destination that does not parse is a diagnostic.
- `SpecTree` gives the graph; `LinksGate` reads its nodes, edges and diagnostics. `Document` and `Link` leave `core`.
- The requirement `A gate reads the graph` names `LinksGate` and gains a scenario; every finding is printed as before.

## Impact

`check` spec: one requirement gains its anchor and a scenario; no finding, command or exit code changes.
