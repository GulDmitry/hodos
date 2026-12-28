# hodos-97: the gates run at once, the readers are fuzzed and the refresh records what it measured

## Why

`hodos check` read the graph once per requirement (319 s over hodos's own tree) and ran its cached gates one after
another. A reader of untrusted input crashed on a stored file in invalid UTF-8 and on a JSON null. The refresh named no
record of its mutation score, hot spots or the tests a change reaches.

## What Changes

- The cached gates run at once and their results are collected in gate order.
- `patterns` reads the graph and each page once; the tree walk leaves out nested worktrees; an entry file that is not UTF-8
  is skipped with a notice.
- Four readers of untrusted input are fuzzed; a stored file in invalid UTF-8 and a JSON body of null give a refusal.
- The model driver marks its prompt cacheable and the bench report names cached tokens apart.
- `advise` names a requirement whose SHALL clauses sit on different subjects.

## Impact

`check` spec: one requirement modified, two added. `advise` spec: one requirement added. `nav` spec: one added.
