# hodos-10: scopes and namespaces place every declaration on the scope graph

## Why

One short id means different things in different folders; without scopes every such id is a false duplicate.

## What Changes

- A scope rule is the corpus, a folder (`from: directory`), a file (`from: file`) or a file of one role
  (`from: file(<id>)`), each with one parent; `export: false` makes it private (`Scopes`).
- A namespaced node's canonical id is scoped by its namespace's `declared-in` scope; a node without a namespace keeps its
  file (`NodeRules`).
- A declaration is visible from inside its `reach`, never past a scope that does not export (`ScopeGraph`).
- Loading fails on a scope, parent or `declared-in`/`reach` none declares, a reach that holds no `declared-in`, a parent
  cycle, an unknown `from`, and a source file id none declares (`ScopeLint`).
- A section scope is not built: no corpus needs it yet.

## Impact

`profile` spec: one requirement modified, one added; `graph` spec: one modified. No command reads scopes yet.
