# hodos-5: the tree leaves out what gitignore leaves out

## Why

A run over a repository reads build output and vendored packages, so their broken links drown the repository's own.

## What Changes

- `GitIgnore` finds the repository at or above the tree's root and reads every `.gitignore` from its root down with
  JGit's ignore rules; `.git/info/exclude` and `core.excludesFile` are not read, so the same tree gives the same findings.
- `DirectoryTree` does not read a path those rules match and does not enter a matched directory; the directory given is
  read whatever rule matches it, only that rule set aside; a directory in no repository is read whole.
- The new requirement `The tree leaves out what the repository's gitignore leaves out` holds the rules and six scenarios,
  beside `The tree is every Markdown file under one directory`: one requirement restating both is past the length
  `openspec validate --strict` accepts; that requirement's line on hidden files names the new one, so the two agree.

## Impact

`check` spec: one requirement added, one line of another changed; no finding text, command or exit code changes.
`adapter` gains the runtime dependency JGit (BSD-3-Clause); `cli` gains the SLF4J no-op binding (MIT).
