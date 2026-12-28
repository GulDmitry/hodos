# hodos-4: an explicit HTML anchor counts as an anchor of its page

## Why

A page may name an anchor with an element's `id` or an `a` element's `name`; a link to it is reported as broken today.

## What Changes

- `MarkdownReader` reads the HTML of a page outside code and comments with jsoup and adds one section node per `id` on any
  element and per `name` on an `a` element, compared as written, on the line the HTML stands on.
- An explicit anchor never enters the numbering of repeated headings.
- The requirement `Every anchor reaches a heading` reports an anchor its document does not hold, names `HtmlAnchors`
  and gains three scenarios.

## Impact

`check` spec: one requirement gains a line and three scenarios; no finding text, command or exit code changes.
`adapter` gains the runtime dependency jsoup (MIT).
