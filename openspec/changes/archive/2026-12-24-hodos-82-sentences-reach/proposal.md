# hodos-82-sentences-reach: sentences end where a reader ends them, and a tree's own URLs and folders reach its pages

## Why

The [measurements](../../../../docs/measurements.md) of `size` and `reachable` left four misreadings open: a full stop
closing a code span ended a sentence, a wrapped line opening with a word and a colon was read as a key line, an HTML
`<br>` joined the lines it ends, and a page linked by the repository's own absolute URL or through a folder with no
`README.md` was reported unreached.

## What Changes

- A full stop inside a code span ends no sentence.
- A line opening with a word and a colon starts a sentence only in a paragraph opening with one.
- A date and a colon opening a paragraph is no key: the paragraph is one entry, named from its first line.
- The full stops of `e.g.`, `i.e.`, `etc.`, `cf.` and `vs.` end no sentence.
- An HTML `<br>` ends its line, and so its sentence.
- A link to a folder with no `README.md` reaches every document below it.
- The optional key `site-urls` names the site's own base URLs; a link starting with one reaches the page its tail names.

## Impact

`check` spec: two requirements modified, two added.
