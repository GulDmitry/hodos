# hodos-88-phase4-s11-11: every command, second-level command and gate has its place in the usage page

## Why

`docs/usage.md` named two of the four `hodos org` subcommands and gave no row to seven gates; the rule test read only
top-level commands, accepted two usage headings and reached `Hodos.commandLine()` by reflection.

## What Changes

- `cli`: the usage requirement also asks for exactly one heading a top-level command, a usage line a second-level
  command and a table row a gate.
- `CommandPagesTest` calls `Hodos.commandLine` and `Gates.descriptions` directly, from the package of both.

## Impact

`cli` spec: 1 requirement modified. No code behaviour changes.
