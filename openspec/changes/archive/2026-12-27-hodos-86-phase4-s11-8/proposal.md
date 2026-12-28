# hodos-86-phase4-s11-8: a linter that fails with no report is one notice, the PATH is passed in

## Why

agnix 0.67.0 exits 1 with empty output and one line of standard error on a missing root; hodos read that as "errors found" and
failed on the empty report. The agents gate also read the PATH from the process, so a command-line test ran whatever agnix the
machine held.

## What Changes

- A linter exiting 1 with no report and a line of standard error gives one notice carrying that line and no finding (`AgnixLint`, `AgentsGate`).
- The PATH folders come from the environment `Hodos.commandLine` is given (`AgentsAssembly`, `HodosCommand`).

## Impact

`agent-files` spec: one requirement changed, one scenario added.
