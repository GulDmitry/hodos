# hodos-12: a reference resolves on the scope graph or becomes an ambiguous or dangling finding

## Why

A tool that picks one of two targets hides exactly the defect a reader trips over.

## What Changes

- `Resolver` binds a reference to the nearest visible declarations of its namespace: its own scope, then each parent.
- A qualified reference resolves its qualifier to the scopes of that alias, then the name declared inside them.
- One nearest declaration gives a resolved edge; none gives an unresolved edge and one `dangling-reference`; more than one
  gives an unresolved edge and one `ambiguous-reference` listing every one (`Resolution`). An edge carries `resolved`.
- A folder's alias is read from its manifest by `alias-from`, the folder's name when absent.

## Impact

`graph` spec: two requirements modified. No command resolves references yet.
