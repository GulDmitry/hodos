# hodos-83-hard-break: a Markdown hard line break ends its line and so its sentence

## Why

A Markdown hard line break, two trailing spaces or a backslash, renders as an HTML `<br>`, but `size` read the lines it
ends as one sentence and reported a list written as lines over the word budget.

## What Changes

- A hard line break ends its line, U+2028 in the document tree, as an HTML `<br>` does, and so its sentence.

## Impact

`check` spec: one requirement modified.
