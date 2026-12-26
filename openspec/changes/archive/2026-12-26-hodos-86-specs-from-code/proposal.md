# hodos-86-specs-from-code: what the hidden and agents gates do, read off their code

## Why

HODOS-86's code and tests pin behaviours no requirement states: how a run of invisible characters is told, that a
joiner between two Latin letters is reported, how many words make a comment a sentence, and when the linter counts as
not installed. A spec an agent works from says what the code does.

## What Changes

- `hidden`: a run names its count and each code point once; a joiner is left alone only between two emoji or two
  letters of one script other than Latin; a comment instructs from three words, a `:` or `=` joining two into one.
- `agents`: the linter is the first executable file of that name on the PATH, and a run past 60 seconds is stopped
  and gives the same notice as no linter.

## Impact

`check` spec: three requirements modified. No code changes.
